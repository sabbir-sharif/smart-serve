package com.smartserve.payment.entity;

/**
 * Processing states for an individual payment attempt.
 */
public enum PaymentStatus {
    PENDING,
    SUCCEEDED,
    FAILED,
    REFUNDED
}
