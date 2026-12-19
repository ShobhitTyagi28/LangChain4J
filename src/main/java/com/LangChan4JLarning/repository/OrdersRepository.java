package com.LangChan4JLarning.repository;

import com.LangChan4JLarning.dao.Orders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrdersRepository extends JpaRepository<Orders,Long> {
    Orders findByOrderId(String orderId);

}
