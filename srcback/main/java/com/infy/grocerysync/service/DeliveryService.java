package com.infy.grocerysync.service;

import java.util.List;

import com.infy.grocerysync.dto.DeliveryScheduleDTO;
import com.infy.grocerysync.dto.request.ScheduleDeliveryDTO;
import com.infy.grocerysync.dto.response.AvailableSlotsDTO;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.UserRole;

public interface DeliveryService {
	List<AvailableSlotsDTO> getAllDeliverySlots(Integer purchaseListId) throws GroceryException;
	
	List<DeliveryScheduleDTO> scheduleNewDelivery(List<ScheduleDeliveryDTO> schedules) throws GroceryException;
	
	List<DeliveryScheduleDTO> getAllSchedules(Integer userId,UserRole userRole) throws GroceryException;
	
	DeliveryScheduleDTO updateSchedule(Integer deliveryScheduleId,DeliveryScheduleDTO schedule) throws GroceryException;
	
	void deleteSchedule(Integer scheduleId) throws GroceryException;
	
	void completeDelivery(Integer scheduleId) throws GroceryException;
	
}
