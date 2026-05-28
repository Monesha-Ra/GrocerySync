package com.infy.grocerysync.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import com.infy.grocerysync.entity.Store;
import com.infy.grocerysync.model.DeliveryStatus;
import com.infy.grocerysync.model.DeliveryType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeliveryScheduleDTO {
	private Integer id;
	private StoreDTO store;
	private LocalDate date;
	private Integer purchaseListId;
	private List<PurchaseListItemDTO> purchaseListItems;
	private LocalTime startTime;
	private LocalTime endTime;
	private DeliveryStatus status;
	private DeliveryType type;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	private String deliveryAddress;
	private String customerName;
}
