package com.aipo.bookstoremanager.viewmodel;

import java.math.BigDecimal;

public record CartLineViewModel(
        Long id,
        Long bookId,
        String title,
        String author,
        String isbn,
        BigDecimal unitPrice,
        int quantity,
        int availableQuantity,
        BigDecimal lineTotal
) {
}
