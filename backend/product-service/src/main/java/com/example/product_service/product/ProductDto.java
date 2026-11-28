package com.example.product_service.product;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

record ProductDto(
        String name,
        float price,
        int qtyInStock
) {
}

record UpdateQuantityDto(
        UUID prodId,
        int quantity
) {
}

record PaginationResponse<T>(
        List<T> data,
        Meta meta
) {
    public static <T> PaginationResponse<T> from(Page<T> page) {
        return new PaginationResponse<>(
                page.getContent(),
                new Meta(
                        page.getTotalElements(),
                        page.getNumber()+1,
                        page.getSize(),
                        page.getTotalPages()
                )
        );
    }
}

record Meta(long total, int page, int size, int totalPages) {
}