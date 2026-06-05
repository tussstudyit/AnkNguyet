package com.aipo.bookstoremanager;

import com.aipo.bookstoremanager.model.Book;
import com.aipo.bookstoremanager.model.CartItem;
import com.aipo.bookstoremanager.model.OrderStatus;
import com.aipo.bookstoremanager.model.PaymentMethod;
import com.aipo.bookstoremanager.model.PaymentStatus;
import com.aipo.bookstoremanager.model.ReservationStatus;
import com.aipo.bookstoremanager.model.Role;
import com.aipo.bookstoremanager.model.UserAccount;
import com.aipo.bookstoremanager.repository.BookOrderRepository;
import com.aipo.bookstoremanager.repository.BookRepository;
import com.aipo.bookstoremanager.repository.CartItemRepository;
import com.aipo.bookstoremanager.repository.InvoiceRepository;
import com.aipo.bookstoremanager.repository.PaymentRepository;
import com.aipo.bookstoremanager.repository.StockReservationRepository;
import com.aipo.bookstoremanager.repository.UserAccountRepository;
import com.aipo.bookstoremanager.service.OrderService;
import com.aipo.bookstoremanager.viewmodel.OrderViewModel;
import com.aipo.bookstoremanager.viewmodel.PaymentForm;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OrderReservationFlowIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserAccountRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private BookOrderRepository orderRepository;

    @Autowired
    private StockReservationRepository reservationRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void customerReservesBookAndAdminCompletesCounterPayment() {
        UserAccount customer = createUser("customer-flow@test.local", Role.USER);
        UserAccount admin = createUser("admin-flow@test.local", Role.ADMIN);
        Book book = createBook();

        CartItem cartItem = new CartItem();
        cartItem.setUser(customer);
        cartItem.setBook(book);
        cartItem.setQuantity(2);
        cartItemRepository.save(cartItem);

        authenticate(customer);
        OrderViewModel reservation = orderService.confirmCurrentCart();

        Book reservedBook = bookRepository.findById(book.getId()).orElseThrow();
        assertThat(reservation.status()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(reservation.paymentStatus()).isEqualTo(PaymentStatus.UNPAID);
        assertThat(reservation.totalAmount()).isEqualByComparingTo("240000.00");
        assertThat(reservedBook.getStockOnHand()).isEqualTo(10);
        assertThat(reservedBook.getStockReserved()).isEqualTo(2);
        assertThat(cartItemRepository.countByUserId(customer.getId())).isZero();
        assertThat(reservationRepository.findByOrderId(reservation.id()).orElseThrow().getStatus())
                .isEqualTo(ReservationStatus.ACTIVE);

        authenticate(admin);
        orderService.markReady(reservation.id());

        PaymentForm paymentForm = new PaymentForm();
        paymentForm.setMethod(PaymentMethod.CASH);
        orderService.completeReservation(reservation.id(), paymentForm);

        var completedOrder = orderRepository.findById(reservation.id()).orElseThrow();
        Book completedBook = bookRepository.findById(book.getId()).orElseThrow();
        assertThat(completedOrder.getStatus()).isEqualTo(OrderStatus.COMPLETED);
        assertThat(completedOrder.getPaymentStatus()).isEqualTo(PaymentStatus.PAID);
        assertThat(completedBook.getStockOnHand()).isEqualTo(8);
        assertThat(completedBook.getStockReserved()).isZero();
        assertThat(reservationRepository.findByOrderId(reservation.id()).orElseThrow().getStatus())
                .isEqualTo(ReservationStatus.CONSUMED);
        assertThat(paymentRepository.count()).isEqualTo(1);
        assertThat(invoiceRepository.count()).isEqualTo(1);
    }

    private UserAccount createUser(String email, Role role) {
        UserAccount user = new UserAccount();
        user.setEmail(email);
        user.setPasswordHash("{noop}test-password");
        user.setFullName(role == Role.ADMIN ? "Flow Admin" : "Flow Customer");
        user.setPhone("0900000000");
        user.setRole(role);
        user.setEnabled(true);
        return userRepository.save(user);
    }

    private Book createBook() {
        Book book = new Book();
        book.setIsbn("9780000000001");
        book.setTitle("Integration Test Book");
        book.setAuthor("Test Author");
        book.setCategory("Testing");
        book.setPublisher("Test Publisher");
        book.setPrice(new BigDecimal("120000.00"));
        book.setStockOnHand(10);
        book.setStockReserved(0);
        book.setActive(true);
        return bookRepository.save(book);
    }

    private void authenticate(UserAccount user) {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(
                        user.getEmail(),
                        user.getPasswordHash(),
                        java.util.List.of(() -> "ROLE_" + user.getRole().name())
                )
        );
    }
}
