package com.lamp.common.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Page request parameters for paginated endpoints.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageRequest {

    @Min(0)
    @Builder.Default
    private int page = 0;

    @Min(1)
    @Max(100)
    @Builder.Default
    private int size = 20;

    private String sortBy;

    @Builder.Default
    private SortDirection sortDirection = SortDirection.DESC;

    public enum SortDirection {
        ASC, DESC
    }

    /**
     * Get offset for database queries.
     */
    public int getOffset() {
        return page * size;
    }

    /**
     * Convert to Spring Data PageRequest.
     */
    public org.springframework.data.domain.PageRequest toSpringPageRequest() {
        if (sortBy != null && !sortBy.isEmpty()) {
            org.springframework.data.domain.Sort.Direction direction =
                    sortDirection == SortDirection.ASC
                            ? org.springframework.data.domain.Sort.Direction.ASC
                            : org.springframework.data.domain.Sort.Direction.DESC;
            return org.springframework.data.domain.PageRequest.of(
                    page, size, org.springframework.data.domain.Sort.by(direction, sortBy));
        }
        return org.springframework.data.domain.PageRequest.of(page, size);
    }
}
