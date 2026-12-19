package com.LangChan4JLarning.dao;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "refund_policy")
@Data
public class RefundPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "orderStatus", nullable = false, length = 50)
    private String orderStatus;

    @Column(name = "eligible", nullable = false)
    private Boolean eligible;

    @Column(name = "message", nullable = false, length = 255)
    private String message;
}
