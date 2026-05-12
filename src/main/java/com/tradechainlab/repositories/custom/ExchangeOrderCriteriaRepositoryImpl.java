package com.tradechainlab.repositories.custom;

import com.tradechainlab.models.ExchangeOrder;
import com.tradechainlab.models.enums.OrderStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.*;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class ExchangeOrderCriteriaRepositoryImpl implements ExchangeOrderCriteriaRepository {

    private final EntityManager entityManager;

    public ExchangeOrderCriteriaRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<ExchangeOrder> findFilteredOrders(
            Long sellCurrencyId,
            Long buyCurrencyId,
            OrderStatus status,
            Long excludeUserId) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<ExchangeOrder> query = cb.createQuery(ExchangeOrder.class);
        Root<ExchangeOrder> order = query.from(ExchangeOrder.class);

        List<Predicate> predicates = new ArrayList<>();

        if (sellCurrencyId != null) {
            predicates.add(cb.equal(order.get("sellCurrency").get("id"), sellCurrencyId));
        }

        if (buyCurrencyId != null) {
            predicates.add(cb.equal(order.get("buyCurrency").get("id"), buyCurrencyId));
        }

        if (status != null) {
            predicates.add(cb.equal(order.get("status"), status));
        }

        if (excludeUserId != null) {
            predicates.add(cb.notEqual(order.get("seller").get("id"), excludeUserId));
        }

        query.where(cb.and(predicates.toArray(new Predicate[0])));
        query.orderBy(cb.desc(order.get("createdAt")));

        return entityManager.createQuery(query).getResultList();
    }
}