package com.aipo.bookstoremanager.config;

import com.aipo.bookstoremanager.model.Role;
import com.aipo.bookstoremanager.repository.CartItemRepository;
import com.aipo.bookstoremanager.repository.UserAccountRepository;
import com.aipo.bookstoremanager.viewmodel.NavUserViewModel;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalViewModelAdvice {

    private final UserAccountRepository userRepository;
    private final CartItemRepository cartItemRepository;

    public GlobalViewModelAdvice(UserAccountRepository userRepository,
                                 CartItemRepository cartItemRepository) {
        this.userRepository = userRepository;
        this.cartItemRepository = cartItemRepository;
    }

    @ModelAttribute("navUser")
    public NavUserViewModel navUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }
        return userRepository.findByEmailIgnoreCase(authentication.getName())
                .map(user -> new NavUserViewModel(user.getFullName(), user.getEmail(), user.getRole()))
                .orElse(null);
    }

    @ModelAttribute("cartCount")
    public long cartCount(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return 0;
        }
        return userRepository.findByEmailIgnoreCase(authentication.getName())
                .filter(user -> user.getRole() == Role.USER)
                .map(user -> cartItemRepository.countByUserId(user.getId()))
                .orElse(0L);
    }
}
