package com.aipo.bookstoremanager.viewmodel;

import com.aipo.bookstoremanager.model.OrderSource;
import com.aipo.bookstoremanager.model.OrderStatus;
import com.aipo.bookstoremanager.model.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public record OrderViewModel(
        Long id,
        String orderCode,
        String qrToken,
        String customerName,
        String customerEmail,
        String customerPhone,
        OrderSource orderSource,
        OrderStatus status,
        PaymentStatus paymentStatus,
        LocalDateTime reservedUntil,
        BigDecimal totalAmount,
        LocalDateTime createdAt,
        LocalDateTime completedAt,
        String note,
        List<OrderLineViewModel> items
) {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter SHORT_DATE_TIME = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    public boolean canUserCancel() {
        return status == OrderStatus.CONFIRMED;
    }

    public boolean canAdminMarkReady() {
        return status == OrderStatus.CONFIRMED;
    }

    public boolean canAdminComplete() {
        return status == OrderStatus.READY_FOR_PICKUP;
    }

    public String getCreatedAtDisplay() {
        return createdAt == null ? "-" : createdAt.format(DATE_TIME);
    }

    public String getCreatedAtShortDisplay() {
        return createdAt == null ? "-" : createdAt.format(SHORT_DATE_TIME);
    }

    public String getReservedUntilDisplay() {
        return reservedUntil == null ? "-" : reservedUntil.format(DATE_TIME);
    }
}
