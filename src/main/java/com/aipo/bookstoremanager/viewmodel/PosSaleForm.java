package com.aipo.bookstoremanager.viewmodel;

import com.aipo.bookstoremanager.model.PaymentMethod;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class PosSaleForm {

    @NotNull(message = "Vui long chon sach.")
    private Long bookId;

    @Min(value = 1, message = "So luong phai lon hon 0.")
    private int quantity = 1;

    @NotNull(message = "Vui long chon phuong thuc thanh toan.")
    private PaymentMethod method = PaymentMethod.CASH;

    @Size(max = 100)
    private String referenceCode;

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public void setMethod(PaymentMethod method) {
        this.method = method;
    }

    public String getReferenceCode() {
        return referenceCode;
    }

    public void setReferenceCode(String referenceCode) {
        this.referenceCode = referenceCode;
    }
}
