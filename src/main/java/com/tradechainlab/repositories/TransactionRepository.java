package com.tradechainlab.repositories;

import com.tradechainlab.models.Transaction;
import com.tradechainlab.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserOrderByCreatedAtDesc(User user);
}