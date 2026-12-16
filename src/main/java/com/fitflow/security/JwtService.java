package com.fitflow.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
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
        String secret = environment.getProperty("jwt.secret");
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("The jwt.secret property must be configured");
        }

        byte[] secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (secretBytes.length < 32) {
            throw new IllegalStateException("The jwt.secret property must contain at least 32 bytes");
        }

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
            mac.init(new SecretKeySpec(secretBytes, HMAC_ALGORITHM));
            String signature = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(unsignedToken.getBytes(StandardCharsets.UTF_8)));
            return unsignedToken + "." + signature;
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Unable to sign JWT", exception);
        }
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
}
