package org.natanxds.orderms.controller.dto;

import java.util.List;
import java.util.Map;

public record APIResponse<T>(Map<String,
                             Object> summary,
                             List<T> data,
                             PaginationResponse pagination) {
}
