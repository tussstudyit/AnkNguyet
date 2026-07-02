package com.aipo.bookstoremanager.repository;

import com.aipo.bookstoremanager.model.InventoryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
}
