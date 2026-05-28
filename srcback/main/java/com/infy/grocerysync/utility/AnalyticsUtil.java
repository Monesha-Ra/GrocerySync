package com.infy.grocerysync.utility;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.infy.grocerysync.dto.request.RawMapDTO;


public class AnalyticsUtil {
	public static List<Map<String, Object>> transformRawMap(List<RawMapDTO> raw, String key, String value) {
		return raw.stream().map(r -> {
			Map<String, Object> map = new HashMap<>();
			map.put(key, r.getKey());
			map.put(value, r.getValue());
			return map;
		}).toList();
	}

	public static List<Map<String, Object>> transformDayMap(List<RawMapDTO> raw) {
		List<Map<String, Object>> result = new ArrayList<>();

		List<String> days = List.of("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday");
		for(String day:days) {
			Map<String,Object> map = new HashMap<>();
			map.put("day", day);
			map.put("quantity", findByDay(raw, day));
			result.add(map);
		}

		return result;
	}

	public static List<Map<String, Object>> transformHourRawMap(List<RawMapDTO> raw) {
		DateTimeFormatter formatted = DateTimeFormatter.ofPattern("hh:mm a");
		return raw.stream().map(r -> {
			Map<String, Object> map = new HashMap<>();
			LocalTime start = LocalTime.of((int) r.getKey(), 0);
			LocalTime end = start.plusHours(1);
			map.put("interval", formatted.format(start) + " - " + formatted.format(end));
			map.put("quantity", r.getValue());
			return map;
		}).toList();
	}

	public static List<Map<String, Object>> getIndustryMockData() {
		List<Integer> saleAmounts = List.of(1847364, 1573857, 1346759, 1983647, 1633849, 2009238);
		Random rnd = new Random();
		List<Map<String, Object>> result = new ArrayList<>();
		for (int i = 1; i < 12; i++) {
			Map<String, Object> map = new HashMap<>();
			map.put("month", i);
			map.put("sales", saleAmounts.get(rnd.nextInt(saleAmounts.size())));
			result.add(map);
		}
		return result;
	}

	public static List<Map<String, Object>> transformDailySalesMap(List<RawMapDTO> total, List<RawMapDTO> promoted,
			List<RawMapDTO> unpromoted, LocalDate startDate, LocalDate endDate) {
		List<Map<String, Object>> result = new ArrayList<>();

		LocalDate current = startDate;
		while (current.isBefore(endDate) || current.isEqual(endDate)) {
			String date = current.toString();
			Map<String, Object> map = new HashMap<>();
			map.put("date", date);

			Double totalSale = findByDate(total, date);
			Double promotedSale = findByDate(promoted, date);
			Double unpromotedSale = findByDate(unpromoted, date);

			map.put("total", totalSale);
			map.put("promoted", promotedSale);
			map.put("unpromoted", unpromotedSale);
			result.add(map);

			current = current.plusDays(1);
		}

		return result;
	}

	private static Double findByDate(List<RawMapDTO> raw, String date) {
		Integer index = raw.stream().map(r -> ((java.sql.Date) r.getKey()).toLocalDate().toString()).toList()
				.indexOf(date);
		return index == -1 ? 0 : (double) raw.get(index).getValue();
	}
	
	private static Long findByDay(List<RawMapDTO> raw,String day) {
		Integer index = raw.stream().map(r -> (String) r.getKey()).toList().indexOf(day);
		return index == -1 ? 0 : (long) raw.get(index).getValue();
	}

}
