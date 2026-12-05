package com.smartserve.order.entity;

/**
 * Lifecycle states of an order from placement through kitchen processing and completion.
 */
public enum OrderStatus {
    PLACED,
    WAITING,
    PREPARING,
    READY,
    COMPLETED,
    CANCELLED,
    REJECTED
}
