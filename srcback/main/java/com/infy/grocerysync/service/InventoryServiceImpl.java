package com.infy.grocerysync.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.infy.grocerysync.dto.InventoryChangeLogDTO;
import com.infy.grocerysync.dto.InventoryItemDTO;
import com.infy.grocerysync.dto.PromotionDTO;
import com.infy.grocerysync.dto.request.AnalyticsRequestDTO;
import com.infy.grocerysync.dto.request.ProductSaleDTO;
import com.infy.grocerysync.dto.request.RawMapDTO;
import com.infy.grocerysync.dto.request.StockUpdateDTO;
import com.infy.grocerysync.dto.response.ProductAnalyticsReportDTO;
import com.infy.grocerysync.dto.response.ProductAnalyticsReportDTO.PeakShoppingTimesDTO;
import com.infy.grocerysync.dto.response.ProductAnalyticsReportDTO.PopularItemsDTO;
import com.infy.grocerysync.dto.response.ProductAnalyticsReportDTO.TotalSalesDTO;
import com.infy.grocerysync.dto.response.ProductAnalyticsReportDTO.TrendsDTO;
import com.infy.grocerysync.dto.response.ProductForUpdateDTO;
import com.infy.grocerysync.dto.response.StockUpdateReportDTO;
import com.infy.grocerysync.entity.InventoryChangeLog;
import com.infy.grocerysync.entity.InventoryItem;
import com.infy.grocerysync.entity.Notification;
import com.infy.grocerysync.entity.PriceHistory;
import com.infy.grocerysync.entity.Promotion;
import com.infy.grocerysync.entity.Store;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.PriceChangeType;
import com.infy.grocerysync.model.PromotionType;
import com.infy.grocerysync.repository.InventoryChangeLogRepository;
import com.infy.grocerysync.repository.InventoryItemRepository;
import com.infy.grocerysync.repository.NotificationRepository;
import com.infy.grocerysync.repository.PriceHistoryRepository;
import com.infy.grocerysync.repository.PromotionRepository;
import com.infy.grocerysync.repository.StoreRepository;
import com.infy.grocerysync.repository.UserRepository;
import com.infy.grocerysync.utility.AnalyticsUtil;
import com.infy.grocerysync.utility.ExcelUtil;
import com.infy.grocerysync.utility.NotificationBuilder;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class InventoryServiceImpl implements InventoryService {

	@Autowired
	private StoreRepository storeRepo;

	@Autowired
	private InventoryItemRepository inventoryRepo;

	@Autowired
	private PriceHistoryRepository priceHistoryRepo;

	@Autowired
	private InventoryChangeLogRepository inventoryChangeLogRepo;

	@Autowired
	private PromotionRepository promotionRepo;

	@Autowired
	private UserRepository userRepo;

	@Autowired
	private NotificationRepository notificationRepo;

	@Autowired
	private ExcelUtil excelUtil;

	private ModelMapper mapper = new ModelMapper();

	public List<StockUpdateReportDTO> updateStockInBulk(MultipartFile file, Integer adminId) throws GroceryException {
		Store store = storeRepo.findByAdminId(adminId)
				.orElseThrow(() -> new GroceryException("SERVICE.INVENTORY.STORE_NOT_FOUND", HttpStatus.NOT_FOUND));

		List<StockUpdateDTO> stocks = excelUtil.parseFile(file);
		List<StockUpdateReportDTO> result = new ArrayList<>();

		for (StockUpdateDTO stock : stocks) {
			List<String> errs;
//			verify whether product id, price and stock are valid
			if (Boolean.FALSE.equals(stock.getIsValid())) {
				errs = stock.getErrors();
				stock.setErrors(null);
				result.add(new StockUpdateReportDTO(stock.getRowNum(), false, stock, errs));
				continue;
			}

//			verify if product is present in the store
			InventoryItem inventoryItem = inventoryRepo.findByProductIdAndStoreId(stock.getProductId(), store.getId())
					.orElse(null);
			if (inventoryItem == null) {
				errs = stock.getErrors();
				stock.setErrors(null);
				errs.add("Product is not present in this store");

				result.add(new StockUpdateReportDTO(stock.getRowNum(), false, stock, errs));
				continue;
			}
			Integer oldPrice = inventoryItem.getPrice();
			Integer oldStock = inventoryItem.getStock();
//			update price and stock
			if (stock.getPrice() != null) {
				inventoryItem.setPrice(stock.getPrice());
//				record price change
				PriceHistory priceHistory = new PriceHistory();
				priceHistory.setInventoryItem(inventoryItem);
				priceHistory.setPrice(stock.getPrice());
				priceHistory.setType(PriceChangeType.MANUAL);
				priceHistory.setRecordedAt(LocalDateTime.now());
				priceHistoryRepo.save(priceHistory);

			}
			if (stock.getStock() != null)
				inventoryItem.setStock(stock.getStock());

			errs = stock.getErrors();
			stock.setErrors(null);
			result.add(new StockUpdateReportDTO(stock.getRowNum(), true, stock, errs));

			inventoryItem.setStockUpdatedAt(LocalDateTime.now());

			InventoryChangeLog changeLog = new InventoryChangeLog(null, inventoryItem, oldPrice, oldStock,
					stock.getPrice() == null ? oldPrice : stock.getPrice(),
					stock.getStock() == null ? oldStock : stock.getStock(), LocalDateTime.now());
			inventoryChangeLogRepo.save(changeLog);
		}

		return result;
	}

	public Boolean updateStockIndividual(StockUpdateDTO stockUpdate, Integer adminId) throws GroceryException {
		Store store = storeRepo.findByAdminId(adminId)
				.orElseThrow(() -> new GroceryException("SERVICE.INVENTORY.STORE_NOT_FOUND", HttpStatus.NOT_FOUND));

		InventoryItem inventoryItem = inventoryRepo.findByProductIdAndStoreId(stockUpdate.getProductId(), store.getId())
				.orElseThrow(() -> new GroceryException("SERVICE.INVENTORY.PRODUCT_NOT_FOUND", HttpStatus.NOT_FOUND));

		Integer oldPrice = inventoryItem.getPrice();
		Integer oldStock = inventoryItem.getStock();

		if (stockUpdate.getStock() != null)
			inventoryItem.setStock(stockUpdate.getStock());
		if (stockUpdate.getPrice() != null) {
			inventoryItem.setPrice(stockUpdate.getPrice());
			PriceHistory priceHistory = new PriceHistory();
			priceHistory.setInventoryItem(inventoryItem);
			priceHistory.setPrice(stockUpdate.getPrice());
			priceHistory.setType(PriceChangeType.MANUAL);
			priceHistory.setRecordedAt(LocalDateTime.now());
			priceHistoryRepo.save(priceHistory);
		}

		inventoryItem.setUpdatedAt(LocalDateTime.now());

		InventoryChangeLog changeLog = new InventoryChangeLog(null, inventoryItem, oldPrice, oldStock,
				stockUpdate.getPrice() == null ? oldPrice : stockUpdate.getPrice(),
				stockUpdate.getStock() == null ? oldStock : stockUpdate.getStock(), LocalDateTime.now());
		inventoryChangeLogRepo.save(changeLog);

		return true;

	}

	public List<InventoryChangeLogDTO> getInventoryChangeLog(Integer adminId) throws GroceryException {
		Store store = storeRepo.findByAdminId(adminId)
				.orElseThrow(() -> new GroceryException("SERVICE.INVENTORY.STORE_NOT_FOUND", HttpStatus.NOT_FOUND));

		List<InventoryChangeLog> inventoryChangeLogs = inventoryChangeLogRepo
				.findByInventoryItemStoreIdOrderByRecordedAtDesc(store.getId());

		return inventoryChangeLogs.stream().map(inv -> {
			InventoryChangeLogDTO dto = mapper.map(inv, InventoryChangeLogDTO.class);
			dto.setProductId(inv.getInventoryItem().getProduct().getId());
			dto.setProductName(inv.getInventoryItem().getProduct().getName());
			return dto;
		}).toList();

	}

	@Override
	public ProductForUpdateDTO getProductForUpdate(Integer productId, Integer adminId) throws GroceryException {
		Store store = storeRepo.findByAdminId(adminId)
				.orElseThrow(() -> new GroceryException("SERVICE.INVENTORY.STORE_NOT_FOUND", HttpStatus.NOT_FOUND));

		InventoryItem inventoryItem = inventoryRepo.findByProductIdAndStoreId(productId, store.getId())
				.orElseThrow(() -> new GroceryException("SERVICE.INVENTORY.PRODUCT_NOT_FOUND", HttpStatus.NOT_FOUND));

		return new ProductForUpdateDTO(productId, inventoryItem.getProduct().getName(), inventoryItem.getStock(),
				inventoryItem.getPrice());
	}

	@Override
	public List<InventoryItemDTO> getInventoryItems(Integer promotionId, Integer adminId) throws GroceryException {

		Store store = storeRepo.findByAdminId(adminId)
				.orElseThrow(() -> new GroceryException("SERVICE.INVENTORY.STORE_NOT_FOUND", HttpStatus.NOT_FOUND));

		if (promotionId != null)
			return inventoryRepo.findByPromotionId(promotionId).stream()
					.map(it -> mapper.map(it, InventoryItemDTO.class)).toList();

//		get suggested items;
		List<InventoryItem> items = inventoryRepo.findByStoreId(store.getId());
		List<Integer> lowSalesIds = inventoryRepo.findLowSalesIds(store.getId(), LocalDateTime.now().minusDays(7));
		List<Integer> highStockIds = inventoryRepo.findOldHighStockIds(store.getId(), 50,
				LocalDateTime.now().minusDays(7));

		Set<Integer> suggestedIds = new HashSet<>();
		suggestedIds.addAll(lowSalesIds);
		suggestedIds.addAll(highStockIds);

		return items.stream().map(it -> {
			InventoryItemDTO dto = mapper.map(it, InventoryItemDTO.class);
			dto.setIsSuggested(suggestedIds.contains(it.getId()));
			return dto;
		}).toList();

	}

	@Override
	public PromotionDTO applyPromotion(Integer inventoryId, Integer promotionId) throws GroceryException {
		Promotion promotion = promotionRepo.findById(promotionId)
				.orElseThrow(() -> new GroceryException("SERVICE.INVENTORY.PROMOTION_NOT_FOUND", HttpStatus.NOT_FOUND));
		if (LocalDateTime.now().isAfter(promotion.getEndDate())) {
			throw new GroceryException("SERVICE.INVENTORY.PROMOTION_EXPIRED", HttpStatus.BAD_REQUEST);
		}
		InventoryItem inventoryItem = inventoryRepo.findById(inventoryId)
				.orElseThrow(() -> new GroceryException("SERVICE.INVENTORY.NOT_FOUND", HttpStatus.NOT_FOUND));
		if (inventoryItem.getPromotion() != null)
			throw new GroceryException("SERVICE.INVENTORY.PROMOTION_EXISTS", HttpStatus.CONFLICT);

		inventoryItem.setPromotion(promotion);

		if (promotion.getType().equals(PromotionType.FLAT_DISCOUNT)) {
			System.out.println("flag");
			PriceHistory promoStart = new PriceHistory();
			promoStart.setRecordedAt(LocalDateTime.now());
			promoStart.setInventoryItem(inventoryItem);
			promoStart.setType(PriceChangeType.PROMOTION);
			promoStart.setPrice((int) (inventoryItem.getPrice() * (1 - promotion.getPercentage() / 100.0)));
			priceHistoryRepo.save(promoStart);
			
			PriceHistory promoEnd = new PriceHistory();
			promoEnd.setRecordedAt(promotion.getEndDate());
			promoEnd.setInventoryItem(inventoryItem);
			promoEnd.setType(PriceChangeType.PROMOTION);
			promoEnd.setPrice(inventoryItem.getPrice());
			priceHistoryRepo.save(promoEnd);
		}

//		
		List<User> targetUsers = userRepo.findTargetUsers(inventoryId, promotion.getPercentage());

		for (User user : targetUsers) {
			Notification notif = NotificationBuilder.buildPromotionNotification(promotion, inventoryItem, user);
			notificationRepo.save(notif);
		}
		return mapper.map(promotion, PromotionDTO.class);
	}

	@Override
	public void removePromotion(Integer inventoryId) throws GroceryException {
		InventoryItem inventoryItem = inventoryRepo.findById(inventoryId)
				.orElseThrow(() -> new GroceryException("SERVICE.INVENTORY.NOT_FOUND", HttpStatus.NOT_FOUND));

		inventoryItem.setPromotion(null);

		notificationRepo.deleteAllByInventoryItemId(inventoryId);

	}

	@Override
	public List<InventoryItemDTO> getItemsBySustainability(Integer minScore) throws GroceryException {
		List<InventoryItem> items = inventoryRepo.findBySustainabilityScoreGreaterThanEqual(minScore);
		if (items.isEmpty()) {
			throw new GroceryException("SERVICE.INVENTORY.SUSTAINABLE_ITEMS_NOT_FOUND", HttpStatus.NOT_FOUND);
		}
		return items.stream().map(i -> {
			InventoryItemDTO dto = new InventoryItemDTO();
			dto.setId(i.getId());
			dto.setPrice(i.getPrice());
			dto.setStock(i.getStock());
			dto.setRating(i.getRating());
			dto.setCreatedAt(i.getCreatedAt());
			dto.setUpdatedAt(i.getUpdatedAt());
			dto.setPackagingType(i.getPackagingType());
			dto.setIsRecyclable(i.getIsRecyclable());
			dto.setSustainabilityScore(i.getSustainabilityScore());
			dto.setEcoLabel(i.getEcoLabel());
			dto.setStoreName(i.getStore().getName());
			dto.setName(i.getProduct().getName());
			dto.setBrand(i.getProduct().getBrand());
			dto.setCategory(i.getProduct().getCategory());
			dto.setProductId(i.getProduct().getId());
			return dto;
		}).toList();
	}

	@Override
	public List<InventoryItemDTO> getEcoFriendlyAlternatives(Integer inventoryId) throws GroceryException {
		Optional<InventoryItem> itemOpt = inventoryRepo.findById(inventoryId);
		if (itemOpt.isEmpty())
			throw new GroceryException("SERVICE.INVENTORY.NOT_FOUND", HttpStatus.NOT_FOUND);

		InventoryItem item = itemOpt.get();

		List<InventoryItem> alternatives = inventoryRepo.findAlternatives(item.getProduct().getId(), inventoryId);
		if (alternatives.isEmpty()) {
			throw new GroceryException("SERVICE.INVENTORY.ECO_ITEMS_NOT_FOUND", HttpStatus.NOT_FOUND);
		}
		return alternatives.stream().map(i -> {
			InventoryItemDTO dto = new InventoryItemDTO();
			dto.setId(i.getId());
			dto.setPrice(i.getPrice());
			dto.setStock(i.getStock());
			dto.setRating(i.getRating());
			dto.setCreatedAt(i.getCreatedAt());
			dto.setUpdatedAt(i.getUpdatedAt());
			dto.setPackagingType(i.getPackagingType());
			dto.setIsRecyclable(i.getIsRecyclable());
			dto.setSustainabilityScore(i.getSustainabilityScore());
			dto.setEcoLabel(i.getEcoLabel());
			dto.setName(i.getProduct().getName());
			dto.setBrand(i.getProduct().getBrand());
			dto.setCategory(i.getProduct().getCategory());

			return dto;
		}).toList();
	}

	@Override
	public ProductAnalyticsReportDTO getInventoryAnalytics(Integer adminId, AnalyticsRequestDTO analytics)
			throws GroceryException {
		Integer storeId = storeRepo.findByAdminId(adminId).get().getId();

		LocalDate startDate = analytics.getStartDate();
		LocalDate endDate = analytics.getEndDate();

		ProductAnalyticsReportDTO report = new ProductAnalyticsReportDTO();

//		sales kpi
		TotalSalesDTO sales = new TotalSalesDTO();

		Integer withPromoSales = inventoryRepo.findTotalSalesWithPromotion(storeId, startDate, endDate);
		Integer withoutPromoSales = inventoryRepo.findTotalSalesWithoutPromotion(storeId, startDate, endDate);
		Integer totalSales = withPromoSales + withoutPromoSales;
		Double averagePerPurchaseList = inventoryRepo.findAveragePerPurchaseList(storeId, startDate, endDate);

		Double globalAverageSales = inventoryRepo.findGlobalAverageSale();
		Double percentage = ((totalSales - globalAverageSales) / globalAverageSales) * 100;
		percentage = (double) Math.round(percentage * 100) / 100;

		sales.setTotalSales(totalSales);
		sales.setWithoutPromotionSales(withoutPromoSales);
		sales.setWithPromotionSales(withPromoSales);
		sales.setAveragePerPurchaseList(averagePerPurchaseList);
		sales.setAverageSalePerformance(percentage);

		List<RawMapDTO> dailySales = inventoryRepo.findDailySales(storeId, startDate, endDate);
		List<RawMapDTO> dailyPromotedSales = inventoryRepo.findDailySalesWithPromotion(storeId, startDate, endDate);
		List<RawMapDTO> dailyUnpromotedSales = inventoryRepo.findDailySalesWithoutPromotion(storeId, startDate,
				endDate);

		sales.setDailySales(AnalyticsUtil.transformDailySalesMap(dailySales, dailyPromotedSales, dailyUnpromotedSales,
				startDate, endDate));

		report.setSales(sales);

//		popular items
		PopularItemsDTO popular = new PopularItemsDTO();

		List<RawMapDTO> popularByQty = inventoryRepo.findPopularItemsByQuantity(storeId, startDate, endDate);
		List<RawMapDTO> promotedPopularByQty = inventoryRepo.findPromotedPopularItemsByQuantity(storeId, startDate,
				endDate);
		List<RawMapDTO> unpromotedPopularByQty = inventoryRepo.findUnpromotedPopularItemsByQuantity(storeId, startDate,
				endDate);

		List<RawMapDTO> popularByRevenue = inventoryRepo.findPopularItemsByRevenue(storeId, startDate, endDate);
		List<RawMapDTO> promotedPopularByRevenue = inventoryRepo.findPromotedPopularItemsByRevenue(storeId, startDate,
				endDate);
		List<RawMapDTO> unpromotedPopularByRevenue = inventoryRepo.findUnpromotedPopularItemsByRevenue(storeId,
				startDate, endDate);

		popular.setByQuantity(AnalyticsUtil.transformRawMap(popularByQty, "product", "quantity"));
		popular.setPromotedByQuantity(AnalyticsUtil.transformRawMap(promotedPopularByQty, "product", "quantity"));
		popular.setUnpromotedByQuantity(AnalyticsUtil.transformRawMap(unpromotedPopularByQty, "product", "quantity"));

		popular.setByRevenue(AnalyticsUtil.transformRawMap(popularByRevenue, "product", "sales"));
		popular.setPromotedByRevenue(AnalyticsUtil.transformRawMap(promotedPopularByRevenue, "product", "sales"));
		popular.setUnpromotedByRevenue(AnalyticsUtil.transformRawMap(unpromotedPopularByRevenue, "product", "sales"));

		report.setPopularItems(popular);

//		peak shopping times
		PeakShoppingTimesDTO peakTimes = new PeakShoppingTimesDTO();

		List<RawMapDTO> peakShoppingHours = inventoryRepo.findPeakShoppingHours(storeId, startDate, endDate);
		peakTimes.setPeakShoppingHours(AnalyticsUtil.transformHourRawMap(peakShoppingHours));

		List<RawMapDTO> peakShoppingDays = inventoryRepo.findPeakShoppingDay(storeId, startDate, endDate);
		peakTimes.setPeakShoppingDays(AnalyticsUtil.transformDayMap(peakShoppingDays));

		report.setPeakShoppingTimes(peakTimes);

//		trends
		TrendsDTO trends = new TrendsDTO();

		List<RawMapDTO> monthlySalesRaw = inventoryRepo.findMonthlySales(storeId);
		trends.setMonthlySales(AnalyticsUtil.transformRawMap(monthlySalesRaw, "month", "sales"));

		trends.setIndustrySales(AnalyticsUtil.getIndustryMockData());

		Double current = (double) monthlySalesRaw.get(monthlySalesRaw.size() - 1).getValue();
		Double prev = (double) monthlySalesRaw.get(monthlySalesRaw.size() - 2).getValue();
		Integer difference = (int) (((current - prev) / prev) * 100);
		trends.setPercentageChangeSinceLastMonth(difference);

		report.setTrends(trends);

		return report;
	}

	@Override
	public byte[] exportAnalyticsData(Integer adminId, AnalyticsRequestDTO analytics) throws GroceryException {
		Store store = storeRepo.findByAdminId(adminId).get();
		Integer storeId = store.getId();
		LocalDate startDate = analytics.getStartDate();
		LocalDate endDate = analytics.getEndDate();

//		daily sales
		List<RawMapDTO> dailySales = inventoryRepo.findDailySales(storeId, startDate, endDate);
		List<RawMapDTO> dailyPromotedSales = inventoryRepo.findDailySalesWithPromotion(storeId, startDate, endDate);
		List<RawMapDTO> dailyUnpromotedSales = inventoryRepo.findDailySalesWithoutPromotion(storeId, startDate,
				endDate);

		List<Map<String, Object>> dailySalesMap = AnalyticsUtil.transformDailySalesMap(dailySales, dailyPromotedSales,
				dailyUnpromotedSales, startDate, endDate);

//		product sales
		List<ProductSaleDTO> productSales = inventoryRepo.findPerProductSales(storeId, startDate, endDate);

//		monthly sales
		List<RawMapDTO> monthlySalesRaw = inventoryRepo.findMonthlySales(storeId);
		List<Map<String, Object>> monthlySales = AnalyticsUtil.transformRawMap(monthlySalesRaw, "month", "sales");
		List<Map<String, Object>> industryMonthlySales = AnalyticsUtil.getIndustryMockData().stream()
				.limit(monthlySales.size()).toList();

		Map<String, List<Map<String, Object>>> monthlySalesMap = new HashMap<>();
		monthlySalesMap.put("store", monthlySales);
		monthlySalesMap.put("industry", industryMonthlySales);

		return excelUtil.buildAnalyticsReport(dailySalesMap, productSales, monthlySalesMap);
	}
	
	@Override
	public List<InventoryItemDTO> getPromotedInventoryItems() {

		List<InventoryItem> inventoryItems = inventoryRepo.findByPromotion_IdIsNotNull();

		return mapper.map(inventoryItems, new TypeToken<List<InventoryItemDTO>>() {}.getType());	}
}
