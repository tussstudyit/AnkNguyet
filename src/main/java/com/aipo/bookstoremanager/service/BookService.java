package com.aipo.bookstoremanager.service;

import com.aipo.bookstoremanager.model.Book;
import com.aipo.bookstoremanager.model.InventoryTransaction;
import com.aipo.bookstoremanager.model.InventoryTransactionType;
import com.aipo.bookstoremanager.model.UserAccount;
import com.aipo.bookstoremanager.repository.BookRepository;
import com.aipo.bookstoremanager.repository.InventoryTransactionRepository;
import com.aipo.bookstoremanager.viewmodel.BookForm;
import com.aipo.bookstoremanager.viewmodel.BookViewModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final InventoryTransactionRepository inventoryTransactionRepository;
    private final CurrentUserService currentUserService;
    private final AuditService auditService;
    private final BookCoverStorageService bookCoverStorageService;

    public BookService(BookRepository bookRepository,
                       InventoryTransactionRepository inventoryTransactionRepository,
                       CurrentUserService currentUserService,
                       AuditService auditService,
                       BookCoverStorageService bookCoverStorageService) {
        this.bookRepository = bookRepository;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
        this.currentUserService = currentUserService;
        this.auditService = auditService;
        this.bookCoverStorageService = bookCoverStorageService;
    }

    @Transactional(readOnly = true)
    public Page<BookViewModel> search(String keyword, String category, int page, int size) {
        String safeKeyword = keyword == null ? "" : keyword.trim();
        String safeCategory = category == null ? "" : category.trim();
        return bookRepository.searchActive(safeKeyword, safeCategory,
                        PageRequest.of(Math.max(page, 0), size))
                .map(this::toViewModel);
    }

    @Transactional(readOnly = true)
    public List<String> categories() {
        return bookRepository.findActiveCategories();
    }

    @Transactional(readOnly = true)
    public BookViewModel getActiveBook(Long id) {
        return bookRepository.findByIdAndActiveTrue(id)
                .map(this::toViewModel)
                .orElseThrow(() -> new BusinessException("Khong tim thay sach."));
    }

    @Transactional(readOnly = true)
    public List<BookViewModel> getAllForAdmin() {
        return bookRepository.findAllByOrderByTitleAsc().stream()
                .map(this::toViewModel)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookForm getForm(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Khong tim thay sach."));
        BookForm form = new BookForm();
        form.setIsbn(book.getIsbn());
        form.setTitle(book.getTitle());
        form.setAuthor(book.getAuthor());
        form.setCategory(book.getCategory());
        form.setPublisher(book.getPublisher());
        form.setDescription(book.getDescription());
        form.setImageUrl(book.getImageUrl());
        form.setPrice(book.getPrice());
        form.setStockOnHand(book.getStockOnHand());
        form.setActive(book.isActive());
        return form;
    }

    @Transactional
    public Long save(Long id, BookForm form, MultipartFile coverImage) {
        UserAccount actor = currentUserService.requireCurrentUser();
        Book book = id == null ? new Book() : bookRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new BusinessException("Khong tim thay sach."));

        bookRepository.findByIsbn(form.getIsbn().trim())
                .filter(existing -> id == null || !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new BusinessException("ISBN da ton tai.");
                });

        int previousStock = book.getStockOnHand();
        if (form.getStockOnHand() < book.getStockReserved()) {
            throw new BusinessException("Ton thuc te khong the nho hon so luong dang giu.");
        }

        String uploadedImageUrl = bookCoverStorageService.store(coverImage, form.getTitle(), form.getIsbn());

        book.setIsbn(form.getIsbn().trim());
        book.setTitle(form.getTitle().trim());
        book.setAuthor(form.getAuthor().trim());
        book.setCategory(form.getCategory().trim());
        book.setPublisher(blankToNull(form.getPublisher()));
        book.setDescription(blankToNull(form.getDescription()));
        book.setImageUrl(uploadedImageUrl == null ? blankToNull(form.getImageUrl()) : uploadedImageUrl);
        book.setPrice(form.getPrice());
        book.setStockOnHand(form.getStockOnHand());
        book.setActive(form.isActive());
        bookRepository.save(book);

        int change = form.getStockOnHand() - previousStock;
        if (change != 0) {
            InventoryTransaction transaction = new InventoryTransaction();
            transaction.setBook(book);
            transaction.setType(InventoryTransactionType.ADJUSTMENT);
            transaction.setOnHandChange(change);
            transaction.setReservedChange(0);
            transaction.setReason(id == null ? "Ton kho khoi tao" : "Admin cap nhat ton kho");
            transaction.setPerformedBy(actor);
            inventoryTransactionRepository.save(transaction);
        }
        auditService.record(actor, id == null ? "CREATE_BOOK" : "UPDATE_BOOK",
                "Book", book.getId(), book.getTitle());
        return book.getId();
    }

    public BookViewModel toViewModel(Book book) {
        return new BookViewModel(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                book.getCategory(),
                book.getPublisher(),
                book.getDescription(),
                book.getImageUrl(),
                book.getPrice(),
                book.getStockOnHand(),
                book.getStockReserved(),
                book.getAvailableQuantity(),
                book.isActive()
        );
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
