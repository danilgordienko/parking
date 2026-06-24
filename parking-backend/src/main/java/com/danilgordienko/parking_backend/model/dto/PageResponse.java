package com.danilgordienko.parking_backend.model.dto;

import java.util.List;

public record PageResponse<T>(
        List<T> content,
        long totalElements,
        int page,
        int size
) {
    public int totalPages() {
        return (int) Math.ceil((double) totalElements / size);
    }
}
