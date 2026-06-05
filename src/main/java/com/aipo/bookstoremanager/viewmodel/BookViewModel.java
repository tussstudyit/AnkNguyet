package com.aipo.bookstoremanager.viewmodel;

import java.math.BigDecimal;

public record BookViewModel(
        Long id,
        String isbn,
        String title,
        String author,
        String category,
        String publisher,
        String description,
        String imageUrl,
        BigDecimal price,
        int stockOnHand,
        int stockReserved,
        int availableQuantity,
        boolean active
) {
}
