package com.LangChan4JLarning.dto;

import lombok.Data;

@Data
public class RefundPolicyDTO {
    private Integer id;

    private String orderStatus;

    private Boolean eligible;

    private String message;
}
