package com.fitflow.security;

import com.fitflow.exception.UnauthorizedException;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Locale;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.core.env.Environment;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final long DEFAULT_EXPIRATION_MILLIS = 86_400_000L;

    private final Environment environment;

    public JwtService(Environment environment) {
        this.environment = environment;
    }

    public String generateToken(UserDetails userDetails) {
        long expirationMillis = environment.getProperty(
                "jwt.expiration-ms",
                Long.class,
                DEFAULT_EXPIRATION_MILLIS
        );
        if (expirationMillis <= 0) {
            throw new IllegalStateException("The jwt.expiration-ms property must be positive");
        }

        Instant issuedAt = Instant.now();
        String header = encodeJson("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
        String payload = encodeJson(
                "{\"sub\":\"" + escapeJson(userDetails.getUsername())
                        + "\",\"iat\":" + issuedAt.getEpochSecond()
                        + ",\"exp\":" + issuedAt.plusMillis(expirationMillis).getEpochSecond() + "}"
        );
        String unsignedToken = header + "." + payload;

        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(getSecretBytes(), HMAC_ALGORITHM));
            String signature = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(unsignedToken.getBytes(StandardCharsets.UTF_8)));
            return unsignedToken + "." + signature;
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Unable to sign JWT", exception);
        }
    }

    public String extractUsername(String token) {
        return parseAndValidate(token).username();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            return parseAndValidate(token).username().equals(userDetails.getUsername())
                    && userDetails.isEnabled()
                    && userDetails.isAccountNonLocked()
                    && userDetails.isAccountNonExpired()
                    && userDetails.isCredentialsNonExpired();
        } catch (UnauthorizedException exception) {
            return false;
        }
    }

    private TokenClaims parseAndValidate(String token) {
        if (token == null || token.isBlank()) {
            throw new UnauthorizedException("JWT must not be empty");
        }

        String[] parts = token.split("\\.", -1);
        if (parts.length != 3 || parts[0].isBlank() || parts[1].isBlank() || parts[2].isBlank()) {
            throw new UnauthorizedException("JWT is malformed");
        }

        try {
            byte[] providedSignature = Base64.getUrlDecoder().decode(parts[2]);
            byte[] expectedSignature = sign(parts[0] + "." + parts[1]);
            if (!MessageDigest.isEqual(expectedSignature, providedSignature)) {
                throw new UnauthorizedException("JWT signature is invalid");
            }

            String header = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            if (!"HS256".equals(extractJsonStringClaim(header, "alg"))) {
                throw new UnauthorizedException("JWT algorithm is invalid");
            }

            String username = extractJsonStringClaim(payload, "sub");
            long expiration = extractJsonLongClaim(payload, "exp");
            if (username.isBlank() || expiration <= Instant.now().getEpochSecond()) {
                throw new UnauthorizedException("JWT is expired or missing required claims");
            }
            return new TokenClaims(username);
        } catch (IllegalArgumentException exception) {
            throw new UnauthorizedException("JWT is malformed or invalid", exception);
        }
    }

    private String extractJsonStringClaim(String json, String claimName) {
        int valueStart = findJsonClaimValue(json, claimName);
        if (valueStart >= json.length() || json.charAt(valueStart) != '"') {
            throw new UnauthorizedException("JWT string claim is invalid");
        }

        StringBuilder value = new StringBuilder();
        for (int index = valueStart + 1; index < json.length(); index++) {
            char character = json.charAt(index);
            if (character == '"') {
                return value.toString();
            }
            if (character < 0x20) {
                throw new UnauthorizedException("JWT string claim is invalid");
            }
            if (character != '\\') {
                value.append(character);
                continue;
            }

            if (++index >= json.length()) {
                throw new UnauthorizedException("JWT string claim is invalid");
            }
            char escaped = json.charAt(index);
            switch (escaped) {
                case '"', '\\', '/' -> value.append(escaped);
                case 'b' -> value.append('\b');
                case 'f' -> value.append('\f');
                case 'n' -> value.append('\n');
                case 'r' -> value.append('\r');
                case 't' -> value.append('\t');
                case 'u' -> {
                    if (index + 4 >= json.length()) {
                        throw new UnauthorizedException("JWT string claim is invalid");
                    }
                    try {
                        value.append((char) Integer.parseInt(json.substring(index + 1, index + 5), 16));
                    } catch (NumberFormatException exception) {
                        throw new UnauthorizedException("JWT string claim is invalid", exception);
                    }
                    index += 4;
                }
                default -> throw new UnauthorizedException("JWT string claim is invalid");
            }
        }
        throw new UnauthorizedException("JWT string claim is unterminated");
    }

    private long extractJsonLongClaim(String json, String claimName) {
        int valueStart = findJsonClaimValue(json, claimName);
        int valueEnd = valueStart;
        if (valueEnd < json.length() && json.charAt(valueEnd) == '-') {
            valueEnd++;
        }
        while (valueEnd < json.length() && Character.isDigit(json.charAt(valueEnd))) {
            valueEnd++;
        }
        if (valueEnd == valueStart || (valueEnd == valueStart + 1 && json.charAt(valueStart) == '-')) {
            throw new UnauthorizedException("JWT numeric claim is invalid");
        }
        try {
            return Long.parseLong(json.substring(valueStart, valueEnd));
        } catch (NumberFormatException exception) {
            throw new UnauthorizedException("JWT numeric claim is invalid", exception);
        }
    }

    private int findJsonClaimValue(String json, String claimName) {
        if (json == null || json.length() < 2 || json.charAt(0) != '{'
                || json.charAt(json.length() - 1) != '}') {
            throw new UnauthorizedException("JWT JSON claim set is invalid");
        }
        String claim = "\"" + claimName + "\"";
        int claimIndex = json.indexOf(claim);
        if (claimIndex < 0) {
            throw new UnauthorizedException("JWT claim is missing");
        }
        int valueStart = claimIndex + claim.length();
        while (valueStart < json.length() && Character.isWhitespace(json.charAt(valueStart))) {
            valueStart++;
        }
        if (valueStart >= json.length() || json.charAt(valueStart++) != ':') {
            throw new UnauthorizedException("JWT claim is invalid");
        }
        while (valueStart < json.length() && Character.isWhitespace(json.charAt(valueStart))) {
            valueStart++;
        }
        return valueStart;
    }

    private byte[] sign(String value) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(getSecretBytes(), HMAC_ALGORITHM));
            return mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Unable to validate JWT signature", exception);
        }
    }

    private byte[] getSecretBytes() {
        String secret = environment.getProperty("jwt.secret");
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("The jwt.secret property must be configured");
        }
        byte[] secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (secretBytes.length < 32) {
            throw new IllegalStateException("The jwt.secret property must contain at least 32 bytes");
        }
        return secretBytes;
    }

    private String encodeJson(String json) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }

    private String escapeJson(String value) {
        StringBuilder escaped = new StringBuilder(value.length());
        for (char character : value.toCharArray()) {
            switch (character) {
                case '"' -> escaped.append("\\\"");
                case '\\' -> escaped.append("\\\\");
                case '\b' -> escaped.append("\\b");
                case '\f' -> escaped.append("\\f");
                case '\n' -> escaped.append("\\n");
                case '\r' -> escaped.append("\\r");
                case '\t' -> escaped.append("\\t");
                default -> {
                    if (character < 0x20) {
                        escaped.append(String.format(Locale.ROOT, "\\u%04x", (int) character));
                    } else {
                        escaped.append(character);
                    }
                }
            }
        }
        return escaped.toString();
    }

    private record TokenClaims(String username) {
    }
}
