package com.suvika.order_service;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {
    List<CustomerOrder> findByCustomerEmailOrderByIdDesc(String customerEmail);
    Optional<CustomerOrder> findByIdAndCustomerEmail(Long id, String customerEmail);
}
