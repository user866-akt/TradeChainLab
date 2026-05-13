package com.tradechainlab.repositories;

import com.tradechainlab.models.Deal;
import com.tradechainlab.models.Dispute;
import com.tradechainlab.models.enums.DisputeStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DisputeRepository extends JpaRepository<Dispute, Long> {

    List<Dispute> findByStatus(DisputeStatus status);

    List<Dispute> findAllByOrderByCreatedAtDesc();

    Optional<Dispute> findByDeal(Deal deal);
}