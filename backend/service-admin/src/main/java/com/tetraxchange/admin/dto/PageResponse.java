
package com.tetraxchange.admin.dto;

import java.util.List;

public record PageResponse<T>(
        List<T> items,
        long page,
        long size,
        long totalElements
) {

    public long totalPages() {
        return size > 0
                ? (long) Math.ceil((double) totalElements / size)
                : 0;
    }
}