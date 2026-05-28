package com.infy.grocerysync.dto.response;

import java.util.List;

import com.infy.grocerysync.dto.DeliverySlotDTO;
import com.infy.grocerysync.dto.StoreDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AvailableSlotsDTO {
	private StoreDTO store;
	private List<DeliverySlotDTO> deliverySlots;
}	
