package com.infy.grocerysync.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.entity.RecurringListHistory;

@Repository
public interface RecurringListHistoryRepository
       extends JpaRepository<RecurringListHistory, Integer> {
}