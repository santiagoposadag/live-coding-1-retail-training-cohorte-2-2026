package com.example.demo.application.points;

import com.example.demo.domain.PointsTransaction;

import java.util.List;

public interface PointsRepository {
    void save(PointsTransaction transaction);

    List<PointsTransaction> findByCustomerId(String customerId);

    // Sum of the customer's transaction points; 0 when there are none.
    int balanceOf(String customerId);
}
