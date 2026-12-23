package com.freshbasket.repository;

import com.freshbasket.model.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {
    List<CustomerOrder> findByEmailOrderByIdDesc(String email);
}
