package com.infy.grocerysync.dto.request;

import java.time.LocalDate;
import java.time.LocalTime;

import com.infy.grocerysync.model.DeliveryStatus;
import com.infy.grocerysync.model.DeliveryType;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ScheduleDeliveryDTO {
	@NotNull(message = "{schedule.storeId.notnull}")
	private Integer storeId;
	
	@NotNull(message = "{schedule.purchaseListId.notnull}")
	private Integer purchaseListId;
	
	@FutureOrPresent(message = "{schedule.date.invalid}")
	private LocalDate date;
	
	@NotNull(message = "{schedule.startTime.notnull}")
	private LocalTime startTime;
	
	@NotNull(message = "{schedule.endTime.notnull}")
	private LocalTime endTime;
	
	private DeliveryStatus status = DeliveryStatus.SCHEDULED;
	
	@NotNull(message = "{schedule.type.notnull}")
	private DeliveryType type;
}
