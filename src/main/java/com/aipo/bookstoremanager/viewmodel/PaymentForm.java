package com.aipo.bookstoremanager.viewmodel;

import com.aipo.bookstoremanager.model.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class PaymentForm {

    @NotNull(message = "Vui long chon phuong thuc thanh toan.")
    private PaymentMethod method = PaymentMethod.CASH;

    @Size(max = 100)
    private String referenceCode;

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
