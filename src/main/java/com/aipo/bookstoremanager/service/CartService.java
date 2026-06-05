package com.aipo.bookstoremanager.service;

import com.aipo.bookstoremanager.model.Book;
import com.aipo.bookstoremanager.model.CartItem;
import com.aipo.bookstoremanager.model.UserAccount;
import com.aipo.bookstoremanager.repository.BookRepository;
import com.aipo.bookstoremanager.repository.CartItemRepository;
import com.aipo.bookstoremanager.viewmodel.CartLineViewModel;
import com.aipo.bookstoremanager.viewmodel.CartViewModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;
    private final CurrentUserService currentUserService;

    public CartService(CartItemRepository cartItemRepository,
                       BookRepository bookRepository,
                       CurrentUserService currentUserService) {
        this.cartItemRepository = cartItemRepository;
        this.bookRepository = bookRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public void add(Long bookId, int quantity) {
        UserAccount user = currentUserService.requireCurrentUser();
        Book book = bookRepository.findByIdAndActiveTrue(bookId)
                .orElseThrow(() -> new BusinessException("Khong tim thay sach."));
        if (quantity < 1) {
            throw new BusinessException("So luong phai lon hon 0.");
        }

        CartItem item = cartItemRepository.findByUserIdAndBookId(user.getId(), bookId)
                .orElseGet(() -> {
                    CartItem newItem = new CartItem();
                    newItem.setUser(user);
                    newItem.setBook(book);
                    newItem.setQuantity(0);
                    return newItem;
                });
        int newQuantity = item.getQuantity() + quantity;
        if (newQuantity > book.getAvailableQuantity()) {
            throw new BusinessException("So luong trong gio vuot qua ton kha dung.");
        }
        item.setQuantity(newQuantity);
        cartItemRepository.save(item);
    }

    @Transactional
    public void update(Long itemId, int quantity) {
        UserAccount user = currentUserService.requireCurrentUser();
        CartItem item = cartItemRepository.findByIdAndUserId(itemId, user.getId())
                .orElseThrow(() -> new BusinessException("Khong tim thay san pham trong gio."));
        if (quantity <= 0) {
            cartItemRepository.delete(item);
            return;
        }
        if (quantity > item.getBook().getAvailableQuantity()) {
            throw new BusinessException("So luong trong gio vuot qua ton kha dung.");
        }
        item.setQuantity(quantity);
    }

    @Transactional
    public void remove(Long itemId) {
        UserAccount user = currentUserService.requireCurrentUser();
        cartItemRepository.findByIdAndUserId(itemId, user.getId())
                .ifPresent(cartItemRepository::delete);
    }

    @Transactional(readOnly = true)
    public CartViewModel getCurrentCart() {
        UserAccount user = currentUserService.requireCurrentUser();
        List<CartLineViewModel> items = cartItemRepository.findByUserIdOrderByCreatedAtAsc(user.getId())
                .stream()
                .map(item -> new CartLineViewModel(
                        item.getId(),
                        item.getBook().getId(),
                        item.getBook().getTitle(),
                        item.getBook().getAuthor(),
                        item.getBook().getIsbn(),
                        item.getBook().getPrice(),
                        item.getQuantity(),
                        item.getBook().getAvailableQuantity(),
                        item.getBook().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
                ))
                .toList();
        int totalQuantity = items.stream().mapToInt(CartLineViewModel::quantity).sum();
        BigDecimal totalAmount = items.stream()
                .map(CartLineViewModel::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartViewModel(items, totalQuantity, totalAmount);
    }

    @Transactional(readOnly = true)
    public long countCurrentItems() {
        return cartItemRepository.countByUserId(currentUserService.requireCurrentUser().getId());
    }
}
