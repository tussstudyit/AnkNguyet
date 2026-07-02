package com.aipo.bookstoremanager.viewmodel;

import java.math.BigDecimal;
import java.util.List;

public record CartViewModel(
        List<CartLineViewModel> items,
        int totalQuantity,
        BigDecimal totalAmount
) {
    public boolean isEmpty() {
        return items.isEmpty();
    }
}
