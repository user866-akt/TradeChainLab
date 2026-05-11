package com.tradechainlab.services;

import com.tradechainlab.models.*;
import java.util.List;
import java.util.Map;

public interface AdminService {

    Map<String, Object> getDashboardStats();

    List<User> getAllUsers();

    User getUserById(Long userId);

    void toggleUserLock(Long userId);

    void changeUserRole(Long userId, String newRole);

    List<Deal> getAllDeals();

    List<Dispute> getAllDisputes();

    List<Dispute> getOpenDisputes();

    Dispute getDisputeById(Long disputeId);

    void resolveDispute(Long disputeId, String resolution, String adminComment, Long adminId);

    List<Transaction> getAllTransactions();
}