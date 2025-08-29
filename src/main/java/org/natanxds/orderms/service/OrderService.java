package org.natanxds.orderms.service;

import org.bson.Document;
import org.natanxds.orderms.controller.dto.OrderResponse;
import org.natanxds.orderms.entity.OrderEntity;
import org.natanxds.orderms.entity.OrderItem;
import org.natanxds.orderms.listener.dto.OrderCreatedEvent;
import org.natanxds.orderms.listener.dto.OrderItemEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;
import org.natanxds.orderms.repository.OrderRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    private final MongoTemplate mongoTemplate;

    public OrderService(OrderRepository orderRepository, MongoTemplate mongoTemplate) {
        this.orderRepository = orderRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public void save(OrderCreatedEvent orderCreatedEvent) {

        var entity = new OrderEntity();

        entity.setOrderId(orderCreatedEvent.orderId());
        entity.setCustomerId(orderCreatedEvent.customerId());
        entity.setTotal(getOrderTotal(orderCreatedEvent));
        entity.setItems(getOrderItems(orderCreatedEvent));

        orderRepository.save(entity);
    }

    private BigDecimal getOrderTotal(OrderCreatedEvent orderCreatedEvent) {
        return orderCreatedEvent.items().stream()
                .map(i -> i.price().multiply(BigDecimal.valueOf(i.quantity())))
                .reduce(BigDecimal::add)
                .orElse(BigDecimal.ZERO);
    }

    private List<OrderItem> getOrderItems(OrderCreatedEvent orderCreatedEvent) {
        return orderCreatedEvent.items().stream()
                .map(i -> new OrderItem(i.product(), i.quantity(), i.price()))
                .toList();
    }

    public Page<OrderResponse> findAllByCustomerId(Long customerId, PageRequest pageRequest) {
        var orders = orderRepository.findAllByCustomerId(customerId, pageRequest);
        return orders.map(OrderResponse::fromEntity);
    }

    public BigDecimal calculateOrdersTotalbyCustomerId(Long customerId) {

        var aggregations = newAggregation(
                match(Criteria.where("customerId").is(customerId)),
                group().sum("total").as("total")
        );

        var response = mongoTemplate.aggregate(aggregations, "tb_orders", Document.class);

        return new BigDecimal(response.getUniqueMappedResult().get("total").toString());
    }

}
