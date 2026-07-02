package com.aipo.bookstoremanager.repository;

import com.aipo.bookstoremanager.model.Book;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    @Query("""
            select b from Book b
            where b.active = true
              and (:keyword = '' or lower(b.title) like lower(concat('%', :keyword, '%'))
                   or lower(b.author) like lower(concat('%', :keyword, '%'))
                   or lower(b.isbn) like lower(concat('%', :keyword, '%')))
              and (:category = '' or b.category = :category)
            order by b.title
            """)
    Page<Book> searchActive(@Param("keyword") String keyword,
                            @Param("category") String category,
                            Pageable pageable);

    @Query("select distinct b.category from Book b where b.active = true order by b.category")
    java.util.List<String> findActiveCategories();

    Optional<Book> findByIdAndActiveTrue(Long id);

    Optional<Book> findByIsbn(String isbn);

    java.util.List<Book> findAllByOrderByTitleAsc();

    @Query("select count(b) from Book b where b.active = true and (b.stockOnHand - b.stockReserved) <= :threshold")
    long countLowStock(@Param("threshold") int threshold);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Book b where b.id = :id")
    Optional<Book> findByIdForUpdate(@Param("id") Long id);
}
