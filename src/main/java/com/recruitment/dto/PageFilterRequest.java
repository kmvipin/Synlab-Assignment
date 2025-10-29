package com.recruitment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * DTO for page filter request.
 * This class is used to transfer data related to pagination and filtering of results.
 * It includes fields for search term, page number, page size, sort by field, and sort direction.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class PageFilterRequest {
    // Search term for filtering results
    private String search;

    // Pagination and sorting parameters with default values
    @Builder.Default
    private int page = 1;
    @Builder.Default
    private int size = 10;
    @Builder.Default
    private String sortBy = "postedDate";
    @Builder.Default
    private String sortDirection = "DESC";
}
