package com.aipo.bookstoremanager.repository;

import com.aipo.bookstoremanager.model.BookOrder;
import com.aipo.bookstoremanager.model.OrderStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BookOrderRepository extends JpaRepository<BookOrder, Long> {

    @EntityGraph(attributePaths = {"items", "items.book"})
    List<BookOrder> findByUserIdOrderByCreatedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"items", "items.book", "user"})
    @Query("select o from BookOrder o where o.id = :id")
    Optional<BookOrder> findWithItemsById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"items", "items.book", "user"})
    Optional<BookOrder> findByOrderCode(String orderCode);

    @EntityGraph(attributePaths = {"items", "items.book", "user"})
    Optional<BookOrder> findByQrToken(String qrToken);

    @EntityGraph(attributePaths = "user")
    List<BookOrder> findTop100ByOrderByCreatedAtDesc();

    List<BookOrder> findByStatusInAndReservedUntilBefore(Collection<OrderStatus> statuses,
                                                         LocalDateTime threshold);

    long countByStatus(OrderStatus status);

    boolean existsByOrderCode(String orderCode);

    boolean existsByQrToken(String qrToken);

    @Query("select coalesce(sum(o.totalAmount), 0) from BookOrder o where o.status = :status and o.completedAt >= :from")
    java.math.BigDecimal sumRevenueSince(@Param("status") OrderStatus status,
                                         @Param("from") LocalDateTime from);
}
