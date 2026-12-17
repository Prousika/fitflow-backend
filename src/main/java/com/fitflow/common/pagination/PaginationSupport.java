package com.fitflow.common.pagination;

import com.fitflow.exception.BadRequestException;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PaginationSupport {

    private static final int MAX_PAGE_SIZE = 100;

    private PaginationSupport() {
    }

    public static Pageable pageable(
            int page,
            int size,
            String sortBy,
            String direction,
            Set<String> allowedSortFields
    ) {
        if (page < 0) {
            throw new BadRequestException("page must be zero or greater");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BadRequestException("size must be between 1 and " + MAX_PAGE_SIZE);
        }
        if (sortBy == null || !allowedSortFields.contains(sortBy)) {
            throw new BadRequestException("Unsupported sortBy field: " + sortBy);
        }

        Sort.Direction sortDirection;
        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new BadRequestException("direction must be 'asc' or 'desc'");
        }
        return PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
    }

    public static String normalizeSearch(String search) {
        return search == null || search.isBlank() ? null : search.trim();
    }
}
