package com.infy.grocerysync.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.infy.grocerysync.entity.InventoryChangeLog;

public interface InventoryChangeLogRepository extends CrudRepository<InventoryChangeLog, Integer> {
	List<InventoryChangeLog> findByInventoryItemStoreIdOrderByRecordedAtDesc(Integer storeId);
}
