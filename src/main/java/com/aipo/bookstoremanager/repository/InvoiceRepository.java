package com.aipo.bookstoremanager.repository;

import com.aipo.bookstoremanager.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
}
