package com.infy.grocerysync.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.infy.grocerysync.entity.DeliverySlot;

public interface DeliverySlotRepository extends CrudRepository<DeliverySlot, Integer> {
	List<DeliverySlot> findByStoreId(Integer storeId);
	
}
