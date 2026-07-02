package com.aipo.bookstoremanager.service;

import com.aipo.bookstoremanager.model.Book;
import com.aipo.bookstoremanager.model.BookOrder;
import com.aipo.bookstoremanager.model.CartItem;
import com.aipo.bookstoremanager.model.InventoryTransaction;
import com.aipo.bookstoremanager.model.InventoryTransactionType;
import com.aipo.bookstoremanager.model.Invoice;
import com.aipo.bookstoremanager.model.OrderItem;
import com.aipo.bookstoremanager.model.OrderSource;
import com.aipo.bookstoremanager.model.OrderStatus;
import com.aipo.bookstoremanager.model.Payment;
import com.aipo.bookstoremanager.model.PaymentMethod;
import com.aipo.bookstoremanager.model.PaymentRecordStatus;
import com.aipo.bookstoremanager.model.PaymentStatus;
import com.aipo.bookstoremanager.model.ReservationStatus;
import com.aipo.bookstoremanager.model.Role;
import com.aipo.bookstoremanager.model.StockReservation;
import com.aipo.bookstoremanager.model.UserAccount;
import com.aipo.bookstoremanager.repository.BookOrderRepository;
import com.aipo.bookstoremanager.repository.BookRepository;
import com.aipo.bookstoremanager.repository.CartItemRepository;
import com.aipo.bookstoremanager.repository.InventoryTransactionRepository;
import com.aipo.bookstoremanager.repository.InvoiceRepository;
import com.aipo.bookstoremanager.repository.PaymentRepository;
import com.aipo.bookstoremanager.repository.StockReservationRepository;
import com.aipo.bookstoremanager.viewmodel.AdminDashboardViewModel;
import com.aipo.bookstoremanager.viewmodel.OrderLineViewModel;
import com.aipo.bookstoremanager.viewmodel.OrderViewModel;
import com.aipo.bookstoremanager.viewmodel.PaymentForm;
import com.aipo.bookstoremanager.viewmodel.PosSaleForm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class OrderService {

    private static final DateTimeFormatter CODE_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final BookOrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;
    private final StockReservationRepository reservationRepository;
    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final InventoryTransactionRepository inventoryTransactionRepository;
    private final CurrentUserService currentUserService;
    private final AuditService auditService;
    private final long reservationDurationHours;

    public OrderService(BookOrderRepository orderRepository,
                        CartItemRepository cartItemRepository,
                        BookRepository bookRepository,
                        StockReservationRepository reservationRepository,
                        PaymentRepository paymentRepository,
                        InvoiceRepository invoiceRepository,
                        InventoryTransactionRepository inventoryTransactionRepository,
                        CurrentUserService currentUserService,
                        AuditService auditService,
                        @Value("${bookstore.reservation.duration-hours:48}") long reservationDurationHours) {
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.bookRepository = bookRepository;
        this.reservationRepository = reservationRepository;
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
        this.currentUserService = currentUserService;
        this.auditService = auditService;
        this.reservationDurationHours = reservationDurationHours;
    }

    @Transactional
    public OrderViewModel confirmCurrentCart() {
        UserAccount user = currentUserService.requireCurrentUser();
        List<CartItem> cartItems = cartItemRepository.findByUserIdOrderByCreatedAtAsc(user.getId());
        if (cartItems.isEmpty()) {
            throw new BusinessException("Gio hang dang trong.");
        }

        BookOrder order = new BookOrder();
        order.setOrderCode(nextOrderCode());
        order.setQrToken(nextQrToken());
        order.setUser(user);
        order.setOrderSource(OrderSource.RESERVATION);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setPaymentStatus(PaymentStatus.UNPAID);
        order.setReservedUntil(LocalDateTime.now().plusHours(reservationDurationHours));

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cartItems) {
            Book book = bookRepository.findByIdForUpdate(cartItem.getBook().getId())
                    .orElseThrow(() -> new BusinessException("Sach trong gio khong con ton tai."));
            book.reserve(cartItem.getQuantity());

            OrderItem orderItem = new OrderItem();
            orderItem.setBook(book);
            orderItem.setIsbn(book.getIsbn());
            orderItem.setTitle(book.getTitle());
            orderItem.setUnitPrice(book.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setLineTotal(book.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            order.addItem(orderItem);
            total = total.add(orderItem.getLineTotal());
        }
        order.setTotalAmount(total);
        orderRepository.save(order);

        StockReservation reservation = new StockReservation();
        reservation.setOrder(order);
        reservation.setStatus(ReservationStatus.ACTIVE);
        reservation.setExpiresAt(order.getReservedUntil());
        reservationRepository.save(reservation);

        for (OrderItem item : order.getItems()) {
            saveInventoryTransaction(item.getBook(), order, InventoryTransactionType.RESERVE,
                    0, item.getQuantity(), "Giu sach cho don " + order.getOrderCode(), user);
        }
        cartItemRepository.deleteByUserId(user.getId()); //
        return toViewModel(order);
    }

    @Transactional(readOnly = true)
    public List<OrderViewModel> getCurrentUserOrders() {
        UserAccount user = currentUserService.requireCurrentUser();
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(this::toViewModel)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderViewModel getCurrentUserOrder(Long id) {
        UserAccount user = currentUserService.requireCurrentUser();
        BookOrder order = orderRepository.findWithItemsById(id)
                .orElseThrow(() -> new BusinessException("Khong tim thay don hang."));
        if (order.getUser() == null || !order.getUser().getId().equals(user.getId())) {
            throw new BusinessException("Ban khong co quyen xem don hang nay.");
        }
        return toViewModel(order);
    }

    @Transactional
    public void cancelByCurrentUser(Long id) {
        UserAccount user = currentUserService.requireCurrentUser();
        BookOrder order = orderRepository.findWithItemsById(id)
                .orElseThrow(() -> new BusinessException("Khong tim thay don hang."));
        if (order.getUser() == null || !order.getUser().getId().equals(user.getId())) {
            throw new BusinessException("Ban khong co quyen huy don hang nay.");
        }
        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new BusinessException("Don hang khong con duoc phep huy.");
        }
        releaseReservation(order, OrderStatus.CANCELLED, user, "User huy don");
    }

    @Transactional(readOnly = true)
    public List<OrderViewModel> getAdminOrders() {
        return orderRepository.findTop100ByOrderByCreatedAtDesc().stream()
                .map(this::toViewModel)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderViewModel getAdminOrder(Long id) {
        return orderRepository.findWithItemsById(id)
                .map(this::toViewModel)
                .orElseThrow(() -> new BusinessException("Khong tim thay don hang."));
    }

    @Transactional(readOnly = true)
    public OrderViewModel findAdminOrder(String codeOrToken) {
        String value = codeOrToken == null ? "" : codeOrToken.trim();
        if (value.isEmpty()) {
            throw new BusinessException("Vui long nhap ma don hoac ma QR.");
        }
        return orderRepository.findByOrderCode(value.toUpperCase(Locale.ROOT))
                .or(() -> orderRepository.findByQrToken(value))
                .map(this::toViewModel)
                .orElseThrow(() -> new BusinessException("Khong tim thay don hang."));
    }

    @Transactional
    public void markReady(Long id) {
        UserAccount admin = requireAdmin();
        BookOrder order = orderRepository.findWithItemsById(id)
                .orElseThrow(() -> new BusinessException("Khong tim thay don hang."));
        ensureNotExpired(order);
        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new BusinessException("Chi don CONFIRMED moi co the chuyen sang san sang nhan.");
        }
        order.setStatus(OrderStatus.READY_FOR_PICKUP);
        auditService.record(admin, "MARK_ORDER_READY", "Order", order.getId(), order.getOrderCode());
    }

    @Transactional
    public void cancelByAdmin(Long id, String reason) {
        UserAccount admin = requireAdmin();
        BookOrder order = orderRepository.findWithItemsById(id)
                .orElseThrow(() -> new BusinessException("Khong tim thay don hang."));
        if (order.getStatus() != OrderStatus.CONFIRMED
                && order.getStatus() != OrderStatus.READY_FOR_PICKUP) {
            throw new BusinessException("Don hang khong the huy o trang thai hien tai.");
        }
        releaseReservation(order, OrderStatus.CANCELLED, admin,
                reason == null || reason.isBlank() ? "Admin huy don" : reason.trim());
    }

    @Transactional
    public void completeReservation(Long id, PaymentForm form) {
        UserAccount admin = requireAdmin();
        BookOrder order = orderRepository.findWithItemsById(id)
                .orElseThrow(() -> new BusinessException("Khong tim thay don hang."));
        ensureNotExpired(order);
        if (order.getStatus() != OrderStatus.READY_FOR_PICKUP) {
            throw new BusinessException("Don chua san sang de ban giao.");
        }

        for (OrderItem item : order.getItems()) {
            Book book = bookRepository.findByIdForUpdate(item.getBook().getId())
                    .orElseThrow(() -> new BusinessException("Khong tim thay sach."));
            book.completeReservedSale(item.getQuantity());
            saveInventoryTransaction(book, order, InventoryTransactionType.SALE,
                    -item.getQuantity(), -item.getQuantity(),
                    "Ban giao don giu " + order.getOrderCode(), admin);
        }

        savePaidPayment(order, form.getMethod(), form.getReferenceCode());
        createInvoice(order);
        order.setPaymentStatus(PaymentStatus.PAID);
        order.setStatus(OrderStatus.COMPLETED);
        order.setCompletedAt(LocalDateTime.now());

        StockReservation reservation = reservationRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new BusinessException("Khong tim thay thong tin giu ton."));
        reservation.setStatus(ReservationStatus.CONSUMED);
        reservation.setReleasedAt(LocalDateTime.now());
        auditService.record(admin, "COMPLETE_ORDER", "Order", order.getId(), order.getOrderCode());
    }

    @Transactional
    public OrderViewModel createPosSale(PosSaleForm form) {
        UserAccount admin = requireAdmin();
        Book book = bookRepository.findByIdForUpdate(form.getBookId())
                .orElseThrow(() -> new BusinessException("Khong tim thay sach."));
        book.completeDirectSale(form.getQuantity());

        BookOrder order = new BookOrder();
        order.setOrderCode(nextOrderCode());
        order.setOrderSource(OrderSource.POS);
        order.setStatus(OrderStatus.COMPLETED);
        order.setPaymentStatus(PaymentStatus.PAID);
        order.setCompletedAt(LocalDateTime.now());

        OrderItem item = new OrderItem();
        item.setBook(book);
        item.setIsbn(book.getIsbn());
        item.setTitle(book.getTitle());
        item.setUnitPrice(book.getPrice());
        item.setQuantity(form.getQuantity());
        item.setLineTotal(book.getPrice().multiply(BigDecimal.valueOf(form.getQuantity())));
        order.addItem(item);
        order.setTotalAmount(item.getLineTotal());
        orderRepository.save(order);

        savePaidPayment(order, form.getMethod(), form.getReferenceCode());
        createInvoice(order);
        saveInventoryTransaction(book, order, InventoryTransactionType.SALE,
                -form.getQuantity(), 0, "Ban truc tiep tai POS", admin);
        auditService.record(admin, "POS_SALE", "Order", order.getId(), order.getOrderCode());
        return toViewModel(order);
    }

    @Transactional(readOnly = true)
    public AdminDashboardViewModel getDashboard() {
        LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        return new AdminDashboardViewModel(
                orderRepository.countByStatus(OrderStatus.CONFIRMED),
                orderRepository.countByStatus(OrderStatus.READY_FOR_PICKUP),
                bookRepository.countLowStock(5),
                orderRepository.sumRevenueSince(OrderStatus.COMPLETED, startOfDay)
        );
    }

    @Scheduled(fixedDelayString = "${bookstore.reservation.expiry-check-ms:60000}")
    @Transactional
    public void expireReservations() {
        List<BookOrder> expiredOrders = orderRepository.findByStatusInAndReservedUntilBefore(
                List.of(OrderStatus.CONFIRMED, OrderStatus.READY_FOR_PICKUP),
                LocalDateTime.now());
        for (BookOrder order : expiredOrders) {
            releaseReservation(order, OrderStatus.EXPIRED, null, "Don giu het han");
        }
    }

    private void ensureNotExpired(BookOrder order) {
        if (order.getReservedUntil() != null && order.getReservedUntil().isBefore(LocalDateTime.now())) {
            releaseReservation(order, OrderStatus.EXPIRED, null, "Don giu het han");
            throw new BusinessException("Don giu da het han.");
        }
    }

    private void releaseReservation(BookOrder order, OrderStatus targetStatus,
                                    UserAccount actor, String reason) {
        for (OrderItem item : order.getItems()) {
            Book book = bookRepository.findByIdForUpdate(item.getBook().getId())
                    .orElseThrow(() -> new BusinessException("Khong tim thay sach."));
            book.release(item.getQuantity());
            saveInventoryTransaction(book, order, InventoryTransactionType.RELEASE,
                    0, -item.getQuantity(), reason, actor);
        }
        reservationRepository.findByOrderId(order.getId()).ifPresent(reservation -> {
            reservation.setStatus(ReservationStatus.RELEASED);
            reservation.setReleasedAt(LocalDateTime.now());
        });
        order.setStatus(targetStatus);
        order.setNote(reason);
        auditService.record(actor, targetStatus.name() + "_ORDER",
                "Order", order.getId(), order.getOrderCode() + ": " + reason);
    }

    private void savePaidPayment(BookOrder order, PaymentMethod method, String referenceCode) {
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setMethod(method);
        payment.setStatus(PaymentRecordStatus.PAID);
        payment.setReferenceCode(blankToNull(referenceCode));
        payment.setPaidAt(LocalDateTime.now());
        paymentRepository.save(payment);
    }

    private void createInvoice(BookOrder order) {
        Invoice invoice = new Invoice();
        invoice.setOrder(order);
        invoice.setInvoiceCode(nextInvoiceCode());
        invoice.setIssuedAt(LocalDateTime.now());
        invoice.setTotalAmount(order.getTotalAmount());
        invoiceRepository.save(invoice);
    }

    private void saveInventoryTransaction(Book book, BookOrder order,
                                          InventoryTransactionType type,
                                          int onHandChange, int reservedChange,
                                          String reason, UserAccount actor) {
        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setBook(book);
        transaction.setOrder(order);
        transaction.setType(type);
        transaction.setOnHandChange(onHandChange);
        transaction.setReservedChange(reservedChange);
        transaction.setReason(reason);
        transaction.setPerformedBy(actor);
        inventoryTransactionRepository.save(transaction);
    }

    private UserAccount requireAdmin() {
        UserAccount user = currentUserService.requireCurrentUser();
        if (user.getRole() != Role.ADMIN) {
            throw new BusinessException("Ban khong co quyen thuc hien thao tac nay.");
        }
        return user;
    }

    private String nextOrderCode() {
        String code;
        do {
            code = "BKM-" + LocalDate.now().format(CODE_DATE) + "-"
                    + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        } while (orderRepository.existsByOrderCode(code));
        return code;
    }

    private String nextQrToken() {
        String token;
        do {
            token = UUID.randomUUID().toString();
        } while (orderRepository.existsByQrToken(token));
        return token;
    }

    private String nextInvoiceCode() {
        return "INV-" + LocalDate.now().format(CODE_DATE) + "-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private OrderViewModel toViewModel(BookOrder order) {
        UserAccount user = order.getUser();
        List<OrderLineViewModel> lines = order.getItems().stream()
                .map(item -> new OrderLineViewModel(
                        item.getBook().getId(),
                        item.getIsbn(),
                        item.getTitle(),
                        item.getUnitPrice(),
                        item.getQuantity(),
                        item.getLineTotal()))
                .toList();
        return new OrderViewModel(
                order.getId(),
                order.getOrderCode(),
                order.getQrToken(),
                user == null ? "Khach le" : user.getFullName(),
                user == null ? null : user.getEmail(),
                user == null ? null : user.getPhone(),
                order.getOrderSource(),
                order.getStatus(),
                order.getPaymentStatus(),
                order.getReservedUntil(),
                order.getTotalAmount(),
                order.getCreatedAt(),
                order.getCompletedAt(),
                order.getNote(),
                lines
        );
    }
}
