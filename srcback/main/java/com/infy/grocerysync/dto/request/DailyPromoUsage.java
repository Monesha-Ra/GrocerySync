package com.infy.grocerysync.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DailyPromoUsage {
	private java.sql.Date date;
	private Long promotionId;
	private Long usage;
}
