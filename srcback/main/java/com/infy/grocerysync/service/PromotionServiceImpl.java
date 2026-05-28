package com.infy.grocerysync.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.infy.grocerysync.dto.PromotionDTO;
import com.infy.grocerysync.dto.request.AnalyticsRequestDTO;
import com.infy.grocerysync.dto.request.DailyPromoUsage;
import com.infy.grocerysync.dto.request.PromotionUpdateRequestDTO;
import com.infy.grocerysync.dto.response.PromotionAnalyticsReportDTO;
import com.infy.grocerysync.entity.InventoryItem;
import com.infy.grocerysync.entity.Notification;
import com.infy.grocerysync.entity.Promotion;
import com.infy.grocerysync.entity.Store;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.repository.InventoryItemRepository;
import com.infy.grocerysync.repository.NotificationRepository;
import com.infy.grocerysync.repository.PromotionRepository;
import com.infy.grocerysync.repository.PurchaseListItemRepository;
import com.infy.grocerysync.repository.StoreRepository;
import com.infy.grocerysync.repository.UserRepository;
import com.infy.grocerysync.utility.NotificationBuilder;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class PromotionServiceImpl implements PromotionService {

	@Autowired
	private PromotionRepository promotionRepo;

	@Autowired
	private InventoryItemRepository inventoryItemRepo;

	@Autowired
	private StoreRepository storeRepo;

	@Autowired
	private NotificationRepository notificationRepo;

	@Autowired
	private PurchaseListItemRepository purchaseListItemRepo;

	@Autowired
	private UserRepository userRepo;

	private ModelMapper modelMapper = new ModelMapper();

	@Override
	public PromotionDTO createPromotion(PromotionDTO promotion, Integer adminId) throws GroceryException {
		Store store = storeRepo.findByAdminId(adminId).get();
		Promotion newPromotion = modelMapper.map(promotion, Promotion.class);
		newPromotion.setStore(store);

		newPromotion = promotionRepo.save(newPromotion);
		return modelMapper.map(newPromotion, PromotionDTO.class);

	}

	@Override
	public List<PromotionDTO> getAllPromotions(Boolean active, Integer adminId) throws GroceryException {
		Stream<Promotion> promotionStream;
		if (active == null) {
			promotionStream = promotionRepo.findByStoreAdminIdAndIsDeletedFalse(adminId).stream();
		} else if (Boolean.TRUE.equals(active))
			promotionStream = promotionRepo.getActivePromotionsByStoreAdminId(adminId).stream();
		else
			promotionStream = promotionRepo.getExpiredPromotionsByStoreAdminId(adminId).stream();

		return promotionStream.map(p -> modelMapper.map(p, PromotionDTO.class)).toList();
	}

	@Override
	public void deletePromotion(Integer promotionId) throws GroceryException {
		Promotion promotion = promotionRepo.findById(promotionId)
				.orElseThrow(() -> new GroceryException("SERVICE.PROMOTION.PROMOTION_NOT_FOUND", HttpStatus.NOT_FOUND));
		List<InventoryItem> promotedInventoryItems = inventoryItemRepo.findByPromotionId(promotionId);
		promotedInventoryItems.forEach(ii -> ii.setPromotion(null));
		notificationRepo
				.deleteNotificationsByInventoryItemIds(promotedInventoryItems.stream().map(ii -> ii.getId()).toList());
//		promotionRepo.delete(promotion);
		promotion.setIsDeleted(true);
	}

	@Override
	public PromotionDTO updatePromotion(Integer promotionId, PromotionUpdateRequestDTO newPromotion)
			throws GroceryException {
		Promotion promotion = promotionRepo.findById(promotionId)
				.orElseThrow(() -> new GroceryException("SERVICE.PROMOTION.PROMOTION_NOT_FOUND", HttpStatus.NOT_FOUND));
		promotion.setDescription(newPromotion.getDescription());
		promotion.setEndDate(newPromotion.getEndDate());
		promotion.setStartDate(newPromotion.getStartDate());
		promotion.setName(newPromotion.getName());
		
		notificationRepo.deletePromotionNotifications(promotionId);
		List<InventoryItem> items = inventoryItemRepo.findByPromotionId(promotionId);
		for (InventoryItem item : items) {
			List<User> targetUsers = userRepo.findTargetUsers(item.getId(), promotion.getPercentage());
			for (User user : targetUsers) {
				Notification notif = NotificationBuilder.buildPromotionNotification(promotion, item, user);
				notificationRepo.save(notif);
			}
		}

		return modelMapper.map(promotion, PromotionDTO.class);
	}

	private List<Map<String, Object>> getDailyPromoUsage(AnalyticsRequestDTO analytics) {
		List<Promotion> promotions = promotionRepo
				.findAllById(analytics.getIds().stream().map(Number::intValue).toList());
		LocalDate startDate = promotions.stream().map(p -> p.getStartDate().toLocalDate()).min(LocalDate::compareTo)
				.orElse(null);
		LocalDate endDate = promotions.stream().map(p -> p.getEndDate().toLocalDate()).max(LocalDate::compareTo)
				.orElse(null);
		endDate = endDate.isBefore(LocalDate.now()) ? endDate : LocalDate.now();
		if (analytics.getStartDate() != null)
			startDate = analytics.getStartDate();
		if (analytics.getEndDate() != null)
			endDate = analytics.getEndDate();

		List<DailyPromoUsage> dailyUsageRaw = purchaseListItemRepo.getDailyPromotionUsage(analytics.getIds(), startDate,
				endDate);

		Map<LocalDate, Map<Long, Long>> dateMap = new TreeMap<>();
		for (DailyPromoUsage row : dailyUsageRaw) {
			dateMap.computeIfAbsent(row.getDate().toLocalDate(), d -> new HashMap<>()).merge(row.getPromotionId(),
					row.getUsage(), Long::sum);
		}

		List<Map<String, Object>> result = new ArrayList<>();
		LocalDate current = startDate;
		while (!current.isAfter(endDate)) {
			Map<String, Object> row = new HashMap<>();
			row.put("date", current.toString());
			Map<Long, Long> promoMap = dateMap.getOrDefault(current, new HashMap<>());
			for (Promotion promo : promotions) {
				row.put(promo.getName(), promoMap.getOrDefault(promo.getId().longValue(), 0L));
			}
			result.add(row);
			current = current.plusDays(1);
		}
		return result;
	}

	private List<Map<String, Object>> getPerItemUsage(AnalyticsRequestDTO analytics) {
		List<Map<String, Object>> result = new ArrayList<>();
		List<Promotion> promotions = promotionRepo
				.findAllById(analytics.getIds().stream().map(Number::intValue).toList());
		for (Promotion promo : promotions) {
			Map<String, Object> row = new HashMap<>();
			row.put("promotionId", promo.getId());
			row.put("promotion", promo.getName());
			row.put("promotionType", promo.getType());

			List<Map<String, Object>> items = new ArrayList<>();

			Integer totalQuantity = 0;
			Integer totalRevenue = 0;

			List<InventoryItem> inventoryItems = inventoryItemRepo.findByPromotionId(promo.getId());
			for (InventoryItem invItem : inventoryItems) {
				Map<String, Object> itemMap = new HashMap<>();
				Integer quantity = purchaseListItemRepo.findByInventoryItemId(invItem.getId()).stream()
						.mapToInt(pli -> pli.getQuantity()).sum();
				Integer revenue = (int) purchaseListItemRepo.findByInventoryItemId(invItem.getId()).stream()
						.mapToDouble(pli -> pli.getQuantity() * pli.getPriceAtPurchase()).sum();

				totalQuantity += quantity;
				totalRevenue += revenue;

				itemMap.put("product", invItem.getProduct().getName());
				itemMap.put("quantity", quantity);
				itemMap.put("sales", revenue);
				items.add(itemMap);
			}
			row.put("totalQuantity", totalQuantity);
			row.put("totalSales", totalRevenue);
			row.put("products", items);
			result.add(row);
		}

		return result;
	}

	private List<String> getPromotionNames(AnalyticsRequestDTO analytics) {
		return promotionRepo.getPromotionNames(analytics.getIds().stream().map(Number::intValue).toList());
	}

	@Override
	public PromotionAnalyticsReportDTO getPromotionAnalytics(AnalyticsRequestDTO analytics, Integer adminId)
			throws GroceryException {

		PromotionAnalyticsReportDTO report = new PromotionAnalyticsReportDTO();

		report.setDailyPromotionUsage(getDailyPromoUsage(analytics));
		report.setPerItemUsage(getPerItemUsage(analytics));
		report.setPromotionNames(getPromotionNames(analytics));

		return report;
	}
}
