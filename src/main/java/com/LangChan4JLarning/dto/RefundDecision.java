package com.LangChan4JLarning.dto;

public record RefundDecision (
    boolean eligibleForRefund,
    String reason
) {
}
