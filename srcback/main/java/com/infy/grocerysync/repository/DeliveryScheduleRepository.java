package com.infy.grocerysync.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.entity.DeliverySchedule;

@Repository
public interface DeliveryScheduleRepository extends CrudRepository<DeliverySchedule, Integer> {
	List<DeliverySchedule> findByPurchaseListUserIdOrderByDate(Integer userId);
	List<DeliverySchedule> findByStoreAdminIdOrderByDate(Integer adminId);
}
