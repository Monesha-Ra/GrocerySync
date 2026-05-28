package com.infy.grocerysync.repository;

import org.springframework.data.repository.CrudRepository;

import com.infy.grocerysync.entity.PriceHistory;

public interface PriceHistoryRepository extends CrudRepository<PriceHistory, Integer> {

}
