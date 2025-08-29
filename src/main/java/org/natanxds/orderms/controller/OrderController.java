package org.natanxds.orderms.controller;

import org.natanxds.orderms.controller.dto.APIResponse;
import org.natanxds.orderms.controller.dto.OrderResponse;
import org.natanxds.orderms.controller.dto.PaginationResponse;
import org.natanxds.orderms.listener.dto.OrderItemEvent;
import org.natanxds.orderms.service.OrderService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<APIResponse<OrderResponse>> getAllCustomerOrders(@RequestParam(name = "page", defaultValue = "0") Integer page,
                                                        @RequestParam(name = "size", defaultValue = "10") Integer size,
                                                        @PathVariable(name = "customerId") Long customerId) {

        var pageResponse = orderService.findAllByCustomerId(customerId, PageRequest.of(page, size));

        var totalOnOrders = orderService.calculateOrdersTotalbyCustomerId(customerId);

        return ResponseEntity.ok(new APIResponse<>(
                Map.of("totalOnOrders", totalOnOrders),
                pageResponse.getContent(), PaginationResponse.fromPage(pageResponse)));
    }
}
