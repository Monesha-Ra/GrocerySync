package com.infy.factory;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.infy.grocerysync.dto.DeliveryScheduleDTO;
import com.infy.grocerysync.dto.PurchaseListItemRequestDTO;
import com.infy.grocerysync.dto.request.DailyPromoUsage;
import com.infy.grocerysync.dto.request.ProductSaleDTO;
import com.infy.grocerysync.dto.request.PromotionUpdateRequestDTO;
import com.infy.grocerysync.dto.request.RawMapDTO;
import com.infy.grocerysync.dto.request.ScheduleDeliveryDTO;
import com.infy.grocerysync.dto.request.StockUpdateDTO;
import com.infy.grocerysync.entity.DeliverySchedule;
import com.infy.grocerysync.entity.DeliverySlot;
import com.infy.grocerysync.entity.InventoryChangeLog;
import com.infy.grocerysync.entity.InventoryItem;
import com.infy.grocerysync.entity.Notification;
import com.infy.grocerysync.entity.PriceHistory;
import com.infy.grocerysync.entity.Product;
import com.infy.grocerysync.entity.Promotion;
import com.infy.grocerysync.entity.PurchaseList;
import com.infy.grocerysync.entity.PurchaseListItem;
import com.infy.grocerysync.entity.Role;
import com.infy.grocerysync.entity.Store;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.model.DeliveryStatus;
import com.infy.grocerysync.model.DeliveryType;
import com.infy.grocerysync.model.PromotionType;

public class TestDataFactory {

	public static User createUser(Integer id, String name, String email, Integer roleId) {
		List<String> roles = List.of("ROLE_ADMIN", "ROLE_USER");
		User u1 = new User();
		u1.setId(id);
		u1.setName(name);
		u1.setEmail(email);

		Role r = new Role();
		r.setId(roleId + 1);
		r.setName(roles.get(roleId));
		u1.setRole(r);
		return u1;
	}

	public static class InventoryService {
		public static Product createProduct(Integer id, String name) {
			Product p = new Product();
			p.setId(id);
			p.setName(name);
			p.setCategory("Default Category");
			p.setSubCategory("Default SubCategory");
			p.setBrand("Default Brand");
			return p;
		}

		public static Store createStore(Integer id, String storeName, User admin) {
			Store s1 = new Store();
			s1.setId(id);
			s1.setName(storeName);
			s1.setAdmin(admin);
			return s1;
		}

		public static InventoryItem createInventoryItem(Integer id, Store store, Product product, Integer price,
				Integer stock, Promotion promotion) {
			InventoryItem i = new InventoryItem();
			i.setId(id);
			i.setStore(store);
			i.setProduct(product);
			i.setPrice(price);
			i.setStock(stock);
			i.setPromotion(promotion);
			i.setStockUpdatedAt(LocalDateTime.now());
			return i;
		}

		public static InventoryChangeLog createInventoryChangeLog(Integer id, InventoryItem item, Integer oldPrice,
				Integer newPrice, Integer oldStock, Integer newStock, LocalDateTime recordedAt) {
			return new InventoryChangeLog(id, item, oldPrice, oldStock, newPrice, newStock, recordedAt);

		}

		public static List<RawMapDTO> getDailySaleMap(String key) {
			List<RawMapDTO> result = new ArrayList<>();
			Map<String, List<Double>> map = new HashMap<>();
			List<java.sql.Date> dates = List.of(java.sql.Date.valueOf("2026-05-10"),
					java.sql.Date.valueOf("2026-05-11"), java.sql.Date.valueOf("2026-05-12"));
			map.put("daily", List.of(30000.0, 40000.0, 50000.0));
			map.put("promoted", List.of(3000.0, 4000.0, 5000.0));
			map.put("unpromoted", List.of(27000.0, 36000.0, 45000.0));

			List<Double> sales = map.get(key);
			for (int i = 0; i < dates.size(); i++) {
				RawMapDTO row = new RawMapDTO(dates.get(i), sales.get(i));
				result.add(row);
			}

			return result;
		}

		public static List<RawMapDTO> getPopularItemsMap(String key) {
			List<RawMapDTO> result = new ArrayList<>();
			Map<String, List<Integer>> map = new HashMap<>();

			List<String> items = List.of("Potato", "Tomato", "Apple");
			map.put("quantity", List.of(50, 40, 30));
			map.put("revenue", List.of(40000, 30000, 20000));

			List<Integer> data = map.get(key);
			for (int i = 0; i < items.size(); i++) {
				RawMapDTO row = new RawMapDTO(items.get(i), data.get(i));
				result.add(row);
			}
			return result;
		}

		public static List<RawMapDTO> getPeakShoppingTimesMap(String key) {
			List<RawMapDTO> result = new ArrayList<>();
			Map<String, List<Object>> map = new HashMap<>();
			map.put("times", List.of(12, 3, 9, 1, 6));
			map.put("days", List.of("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"));
			List<Long> quantity = List.of(70l, 60l, 50l, 40l, 30l, 20l, 10l);
			List<Object> data = map.get(key);
			for (int i = 0; i < data.size(); i++) {
				RawMapDTO row = new RawMapDTO(data.get(i), quantity.get(i));
				result.add(row);
			}
			return result;
		}

		public static List<RawMapDTO> getMonthlySalesMap() {
			List<RawMapDTO> result = new ArrayList<>();
			List<Double> sales = List.of(40000.0, 50000.0, 60000.0, 35000.0, 46000.0);
			for (int i = 0; i < sales.size(); i++) {
				RawMapDTO row = new RawMapDTO(i + 1, sales.get(i));
				result.add(row);
			}
			return result;
		}

		public static List<ProductSaleDTO> getProductSaleData() {
			return List.of(new ProductSaleDTO(3000, "Potato", 40l, 1600.0),
					new ProductSaleDTO(3001, "Tomato", 20l, 600.0), new ProductSaleDTO(3002, "Onion", 35l, 1400.0),
					new ProductSaleDTO(3003, "Apple", 20l, 2000.0));

		}

		public static List<StockUpdateDTO> getParsedStockUpdateData(String key) {
			Map<String, List<StockUpdateDTO>> map = new HashMap<>();
			map.put("data_invalid",
					List.of(new StockUpdateDTO(1, 3000, -40, 60, false, List.of("Stock cannot be negative"))));
			map.put("data_valid", List.of(new StockUpdateDTO(1, 3000, 40, 60, true, new ArrayList<>())));
			map.put("stock_price", List.of(new StockUpdateDTO(1, 3000, 40, 60, true, new ArrayList<>())));
			map.put("stock", List.of(new StockUpdateDTO(1, 3000, 40, null, true, new ArrayList<>())));
			map.put("price", List.of(new StockUpdateDTO(1, 3000, null, 40, true, new ArrayList<>())));

			return map.get(key);
		}
	}

	public static class DeliveryService {

		public static List<DeliverySlot> getDeliverySlots(Store store) {
			List<DeliverySlot> result = new ArrayList<>();

			result.add(new DeliverySlot(50000, store, 1, LocalTime.of(3, 0), LocalTime.of(4, 0)));
			result.add(new DeliverySlot(50001, store, 1, LocalTime.of(5, 0), LocalTime.of(6, 0)));
			return result;
		}

		public static ScheduleDeliveryDTO getScheduleDeliveryRequest() {
			return new ScheduleDeliveryDTO(4000, 6000, LocalDate.of(2026, 5, 12), LocalTime.of(4, 0),
					LocalTime.of(4, 0), DeliveryStatus.SCHEDULED, DeliveryType.DELIVERY);
		}

		public static DeliverySchedule getDeliverySchedules(Store store, PurchaseList purchaseList) {

			return new DeliverySchedule(60000, store, purchaseList, LocalDate.now(), LocalTime.now(), LocalTime.now(),
					DeliveryStatus.SCHEDULED, DeliveryType.DELIVERY, LocalDateTime.now(), LocalDateTime.now());

		}

		public static DeliveryScheduleDTO getScheduleUpdateRequest() {
			DeliveryScheduleDTO schedule = new DeliveryScheduleDTO();
			schedule.setType(DeliveryType.PICKUP);
			schedule.setDate(LocalDate.now().plusDays(10));
			schedule.setStartTime(LocalTime.of(4, 0));
			schedule.setEndTime(LocalTime.of(5, 0));
			return schedule;
		}

		public static Notification getNotification(DeliverySchedule deliverySchedule) {
			Notification notif = new Notification();
			notif.setMessage("Old notification message");
			notif.setDeliverySchedule(deliverySchedule);
			return notif;
		}
	}

	public static class PriceTrendService {
		public static PriceHistory createPriceHistory(Integer id, InventoryItem item, Integer price,
				LocalDateTime recordedAt) {
			PriceHistory ph = new PriceHistory();
			ph.setId(id);
			ph.setInventoryItem(item);
			ph.setPrice(price);
			ph.setRecordedAt(recordedAt);
			return ph;
		}
	}

	public static class StoreListService {
		public static Store createStore(Integer id, String storeName, User admin) {
			Store s1 = new Store();
			s1.setId(id);
			s1.setName(storeName);
			s1.setAdmin(admin);
			s1.setLocation("Default Location");
			return s1;
		}
	}

	public static class PromotionService {
		public static Promotion createPromotion(Integer id, String name, Store store, PromotionType type,
				Double percentage) {
			Promotion p = new Promotion();
			p.setId(id);
			p.setName(name);
			p.setType(type);
			p.setPercentage(percentage);
			p.setStore(store);
			p.setStartDate(LocalDateTime.now().minusDays(7));
			p.setEndDate(LocalDateTime.now().plusDays(7));
			return p;
		}

		public static PromotionUpdateRequestDTO getPromotionUpdateRequest() {
			PromotionUpdateRequestDTO request = new PromotionUpdateRequestDTO();
			request.setName("Promotion new");
			request.setDescription("New description");
			request.setStartDate(LocalDateTime.now().plusDays(1));
			request.setEndDate(LocalDateTime.now().plusDays(1).plusMonths(1));
			return request;
		}

		public static List<DailyPromoUsage> getDailyPromoUsage() {
			List<DailyPromoUsage> result = new ArrayList<>();

			List<java.sql.Date> dates = new ArrayList<>();
			dates.add(new java.sql.Date(2026, 5, 10));
			dates.add(new java.sql.Date(2026, 5, 11));
			dates.add(new java.sql.Date(2026, 5, 12));

			for (java.sql.Date date : dates) {
				DailyPromoUsage r1 = new DailyPromoUsage(date, 9000l, 3l);
				DailyPromoUsage r2 = new DailyPromoUsage(date, 9001l, 2l);
				result.addAll(List.of(r1, r2));
			}

			return result;
		}
	}

	public static class PurchaseListService {
		
		public static PurchaseList createPurchaseList(User user, InventoryItem item) {
			PurchaseList pl = new PurchaseList();
			pl.setId(6000);
			pl.setUser(user);
			pl.setTotalAmount(500.0);
			pl.setCreatedAt(LocalDateTime.now());
			if(item != null) {
				PurchaseListItem pli = new PurchaseListItem();
				pli.setId(8000);
				pli.setInventoryItem(item);
				pli.setPurchaseList(pl);
				pli.setQuantity(5);
				pli.setPriceAtPurchase(100.0);
				if (item.getPromotion() != null)
					pli.setAppliedPromotion(item.getPromotion());
				pl.setPurchaseListItems(List.of(pli));
			}
			return pl;
		}
		
		public static List<PurchaseListItemRequestDTO> getCreatePurchaseListRequest() {
			return List.of(new PurchaseListItemRequestDTO(3000, 4000, 40.0, 3));
		}
	}
}
