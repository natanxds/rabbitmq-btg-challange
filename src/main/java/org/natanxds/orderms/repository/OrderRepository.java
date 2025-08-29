package org.natanxds.orderms.repository;

import org.natanxds.orderms.controller.dto.OrderResponse;
import org.natanxds.orderms.entity.OrderEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends MongoRepository<OrderEntity, String> {
    Page<OrderEntity> findAllByCustomerId(Long customerId, PageRequest pageRequest);
}
