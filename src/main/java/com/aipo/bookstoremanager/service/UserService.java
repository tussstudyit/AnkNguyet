package com.aipo.bookstoremanager.service;

import com.aipo.bookstoremanager.model.Role;
import com.aipo.bookstoremanager.model.UserAccount;
import com.aipo.bookstoremanager.repository.UserAccountRepository;
import com.aipo.bookstoremanager.viewmodel.RegistrationForm;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class UserService {

    private final UserAccountRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserAccountRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void register(RegistrationForm form) {
        String email = normalizeEmail(form.getEmail());
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new BusinessException("Mat khau xac nhan khong khop.");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessException("Email da duoc su dung.");
        }

        UserAccount user = new UserAccount();
        user.setEmail(email);
        user.setFullName(form.getFullName().trim());
        user.setPhone(blankToNull(form.getPhone()));
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setRole(Role.USER);
        user.setEnabled(true);
        userRepository.save(user);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
