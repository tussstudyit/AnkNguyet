package com.aipo.bookstoremanager.viewmodel;

import java.math.BigDecimal;

public record OrderLineViewModel(
        Long bookId,
        String isbn,
        String title,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal lineTotal
) {
}
