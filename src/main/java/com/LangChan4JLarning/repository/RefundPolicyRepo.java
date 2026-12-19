package com.LangChan4JLarning.repository;

import com.LangChan4JLarning.dao.RefundPolicy;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefundPolicyRepo extends JpaRepository<RefundPolicy, Integer> {

    RefundPolicy findRefundStatusByOrderStatus(String orderStatus);
}
