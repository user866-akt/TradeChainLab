package com.tradechainlab.services;

import com.tradechainlab.models.Transaction;
import java.util.List;

public interface TransactionService {

    List<Transaction> getUserTransactions(Long userId);
}