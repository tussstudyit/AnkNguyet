package com.aipo.bookstoremanager.viewmodel;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegistrationForm {

    @NotBlank(message = "Vui long nhap ho ten.")
    @Size(max = 120, message = "Ho ten khong duoc vuot qua 120 ky tu.")
    private String fullName;

    @NotBlank(message = "Vui long nhap email.")
    @Email(message = "Email khong hop le.")
    @Size(max = 190)
    private String email;

    @Pattern(regexp = "^$|^[0-9+\\- ]{8,20}$", message = "So dien thoai khong hop le.")
    private String phone;

    @NotBlank(message = "Vui long nhap mat khau.")
    @Size(min = 8, max = 72, message = "Mat khau phai tu 8 den 72 ky tu.")
    private String password;

    @NotBlank(message = "Vui long xac nhan mat khau.")
    private String confirmPassword;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
