package com.aipo.bookstoremanager.repository;

import com.aipo.bookstoremanager.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}
