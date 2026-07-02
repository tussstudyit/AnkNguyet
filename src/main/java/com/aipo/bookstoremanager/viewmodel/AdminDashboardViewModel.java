package com.aipo.bookstoremanager.viewmodel;

import java.math.BigDecimal;

public record AdminDashboardViewModel(
        long confirmedOrders,
        long readyOrders,
        long lowStockBooks,
        BigDecimal todayRevenue
) {
}
