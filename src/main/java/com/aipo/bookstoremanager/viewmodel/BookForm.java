package com.aipo.bookstoremanager.viewmodel;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class BookForm {

    @NotBlank(message = "Vui long nhap ISBN.")
    @Size(max = 20)
    private String isbn;

    @NotBlank(message = "Vui long nhap ten sach.")
    @Size(max = 255)
    private String title;

    @NotBlank(message = "Vui long nhap tac gia.")
    @Size(max = 160)
    private String author;

    @NotBlank(message = "Vui long nhap the loai.")
    @Size(max = 100)
    private String category;

    @Size(max = 160)
    private String publisher;

    private String description;

    @Size(max = 500)
    private String imageUrl;

    @NotNull(message = "Vui long nhap gia.")
    @DecimalMin(value = "0.0", inclusive = true, message = "Gia khong duoc am.")
    private BigDecimal price;

    @Min(value = 0, message = "Ton kho khong duoc am.")
    private int stockOnHand;

    private boolean active = true;

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getStockOnHand() {
        return stockOnHand;
    }

    public void setStockOnHand(int stockOnHand) {
        this.stockOnHand = stockOnHand;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
