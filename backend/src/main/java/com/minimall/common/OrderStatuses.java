package com.minimall.common;

import java.util.Set;

public final class OrderStatuses {

    public static final String PENDING = "PENDING";
    public static final String PAID = "PAID";
    public static final String SHIPPED = "SHIPPED";
    public static final String DELIVERED = "DELIVERED";
    public static final String CANCELLED = "CANCELLED";

    private static final Set<String> ALL = Set.of(PENDING, PAID, SHIPPED, DELIVERED, CANCELLED);

    private OrderStatuses() {
    }

    public static boolean isValid(String status) {
        return ALL.contains(status);
    }

    public static boolean isCancelled(String status) {
        return CANCELLED.equals(status);
    }
}
