package com.infy.grocerysync.dto;

import java.time.LocalTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeliverySlotDTO {
	private Integer id;
	private StoreDTO store;
	private Integer dayOfWeek;
	private LocalTime startTime;
	private LocalTime endTime;
}
