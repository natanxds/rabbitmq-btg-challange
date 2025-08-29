package org.natanxds.orderms.controller.dto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

public record PaginationResponse(Integer page,
                                 Integer pageSize,
                                 Long totalElements,
                                 Integer totalPages) {

    public static PaginationResponse fromPage(Page<?> page) {
        return new PaginationResponse(page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
