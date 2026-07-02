package com.aipo.bookstoremanager.viewmodel;

import com.aipo.bookstoremanager.model.Role;

public record NavUserViewModel(
        String fullName,
        String email,
        Role role
) {
    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
