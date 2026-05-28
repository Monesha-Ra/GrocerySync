package com.infy.grocerysync.dto.response;

import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class PromotionAnalyticsReportDTO {
	List<Map<String, Object>> dailyPromotionUsage;
	List<Map<String, Object>> perItemUsage;
	List<String> promotionNames;
}
