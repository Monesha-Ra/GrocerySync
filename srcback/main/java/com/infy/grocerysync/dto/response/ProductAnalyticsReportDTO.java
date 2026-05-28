package com.infy.grocerysync.dto.response;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProductAnalyticsReportDTO {
	
	private TotalSalesDTO sales;
	private PopularItemsDTO popularItems;
	private PeakShoppingTimesDTO peakShoppingTimes;
	private TrendsDTO trends;
	
	@Data
	@NoArgsConstructor
	public static class TotalSalesDTO{
		Integer totalSales;
		Integer withPromotionSales;
		Integer withoutPromotionSales;
		Double averagePerPurchaseList;
		Double averageSalePerformance;
		List<Map<String,Object>> dailySales;
	}
	

	
	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class PopularItemsDTO{
		List<Map<String, Object>> byQuantity;
		List<Map<String, Object>> promotedByQuantity;
		List<Map<String, Object>> unpromotedByQuantity;
		
		List<Map<String, Object>> byRevenue;
		List<Map<String, Object>> promotedByRevenue;
		List<Map<String, Object>>  unpromotedByRevenue;
	}
	
	@Data
	@NoArgsConstructor
	public static class PeakShoppingTimesDTO{
		List<Map<String, Object>> peakShoppingHours;
		List<Map<String, Object>> peakShoppingDays;
	}
	
	@Data
	@NoArgsConstructor
	public static class TrendsDTO{
		List<Map<String,Object>> monthlySales;
		List<Map<String,Object>> industrySales;
		Integer percentageChangeSinceLastMonth;
	}
	
	
}
