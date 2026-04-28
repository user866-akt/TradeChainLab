package com.tradechainlab.repositories;

import com.tradechainlab.models.Deal;
import com.tradechainlab.models.User;
import com.tradechainlab.models.enums.DealStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DealRepository extends JpaRepository<Deal, Long> {

    List<Deal> findByBuyer(User buyer);

    List<Deal> findBySeller(User seller);

    @Query("SELECT d FROM Deal d WHERE (d.buyer = :user OR d.seller = :user) ORDER BY d.createdAt DESC")
    List<Deal> findAllUserDeals(@Param("user") User user);

    @Query("SELECT d FROM Deal d WHERE (d.buyer = :user OR d.seller = :user) AND d.status = :status ORDER BY d.createdAt DESC")
    List<Deal> findUserDealsByStatus(@Param("user") User user, @Param("status") DealStatus status);

    List<Deal> findByOrder_Id(Long orderId);

    List<Deal> findByStatus(DealStatus status);

    @Query("SELECT d FROM Deal d WHERE d.status = 'AWAITING_SELLER' OR d.status = 'AWAITING_BUYER'")
    List<Deal> findPendingConfirmation();
}