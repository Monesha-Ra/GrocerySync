package com.infy.grocerysync.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.infy.grocerysync.dto.InventoryItemDTO;
import com.infy.grocerysync.dto.PromotionDTO;
import com.infy.grocerysync.dto.PurchaseListDTO;
import com.infy.grocerysync.dto.PurchaseListItemDTO;
import com.infy.grocerysync.dto.PurchaseListItemRequestDTO;
import com.infy.grocerysync.dto.SpendingHistoryDTO;
import com.infy.grocerysync.dto.response.PurchaseHistoryDTO;
import com.infy.grocerysync.entity.InventoryItem;
import com.infy.grocerysync.entity.PurchaseList;
import com.infy.grocerysync.entity.PurchaseListItem;
import com.infy.grocerysync.entity.User;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.repository.InventoryItemRepository;
import com.infy.grocerysync.repository.PurchaseListItemRepository;
import com.infy.grocerysync.repository.PurchaseListRepository;
import com.infy.grocerysync.repository.UserRepository;

@Service
public class PurchaseListServiceImpl implements PurchaseListService {
	@Autowired
	private PurchaseListRepository purchaseListRepository;
	@Autowired
	private InventoryItemRepository inventoryItemRepository;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private PurchaseListItemRepository purchaseListItemRepository;

	private ModelMapper mapper = new ModelMapper();

	@Override
	public PurchaseListDTO getPurchaseList(Integer purchaseListId) throws GroceryException {
		PurchaseList purchaseList = purchaseListRepository.findById(purchaseListId).orElseThrow(
				() -> new GroceryException("SERVICE.PURCHASE_LIST.PURCHASE_LIST_NOT_FOUND", HttpStatus.NOT_FOUND));

		PurchaseListDTO dto = new PurchaseListDTO();
		dto.setCreatedAt(purchaseList.getCreatedAt());
		dto.setId(purchaseListId);
		dto.setTotalAmount(purchaseList.getTotalAmount());
		dto.setPurchaseListItems(purchaseList.getPurchaseListItems().stream().map(pit -> {
			PurchaseListItemDTO itemDto = new PurchaseListItemDTO();
			if (pit.getAppliedPromotion() != null)
				itemDto.setAppliedPromotion(mapper.map(pit.getAppliedPromotion(), PromotionDTO.class));
			itemDto.setCreatedAt(pit.getCreatedAt());
			itemDto.setId(pit.getId());
			itemDto.setInventoryItem(mapper.map(pit.getInventoryItem(), InventoryItemDTO.class));
			itemDto.setPriceAtPurchase(pit.getPriceAtPurchase());
			itemDto.setQuantity(pit.getQuantity());
			return itemDto;
		}).toList());
		return dto;
	}

	private double calculateTotal(List<PurchaseListItemRequestDTO> itemRequests) {
		return itemRequests.stream().mapToDouble(item -> item.getPriceAtPurchase() * item.getQuantity()).sum();
	}

	@Override
	public PurchaseListDTO createPurchaseList(List<PurchaseListItemRequestDTO> itemRequests, Integer userId)
			throws GroceryException {
		// 🔹 Fetch user first
		User userEntity = userRepository.findById(userId)
				.orElseThrow(() -> new GroceryException("SERVICE.PURCHASE_LIST.USER_NOT_FOUND", HttpStatus.NOT_FOUND));
		// 🔹 Create purchase list
		PurchaseList purchaseList = new PurchaseList();
		purchaseList.setCreatedAt(LocalDateTime.now());
		purchaseList.setTotalAmount(calculateTotal(itemRequests));
		purchaseList.setUser(userEntity); // ✅ FIXED (set before save) // 🔹 Save purchase list
		purchaseList = purchaseListRepository.save(purchaseList); // 🔹 Save items
		for (PurchaseListItemRequestDTO itemRequest : itemRequests) {
			InventoryItem inventoryItem = inventoryItemRepository
					.findByProductIdAndStoreId(itemRequest.getProductId(), itemRequest.getStoreId()).orElseThrow(
							() -> new GroceryException("SERVICE.PURCHASE_LIST.ITEM_NOT_FOUND", HttpStatus.NOT_FOUND));
			PurchaseListItem purchaseItem = new PurchaseListItem();
			purchaseItem.setInventoryItem(inventoryItem);
			purchaseItem.setPriceAtPurchase(itemRequest.getPriceAtPurchase());
			purchaseItem.setQuantity(itemRequest.getQuantity());
			purchaseItem.setCreatedAt(LocalDateTime.now());
			purchaseItem.setPurchaseList(purchaseList);
			purchaseItem.setAppliedPromotion(inventoryItem.getPromotion());
			purchaseListItemRepository.save(purchaseItem);
		} // 🔹 Build response
		PurchaseListDTO dto = new PurchaseListDTO();
		dto.setId(purchaseList.getId());
		dto.setCreatedAt(purchaseList.getCreatedAt());
		dto.setTotalAmount(purchaseList.getTotalAmount());
		return dto;
	}

	@Override
	public List<SpendingHistoryDTO> getSpendingHistory(Integer userId, LocalDateTime startDate, LocalDateTime endDate)
			throws GroceryException {

		List<PurchaseList> lists = purchaseListRepository.findByUserIdAndCreatedAtBetween(userId, startDate, endDate);

		return lists.stream().map(pl -> {
			SpendingHistoryDTO dto = new SpendingHistoryDTO();
			dto.setDate(pl.getCreatedAt().toLocalDate().toString());
			dto.setTotalAmount(pl.getTotalAmount());
			return dto;
		}).collect(Collectors.toList());
	}

	@Override
	public PurchaseHistoryDTO getAllPurchaseListByUser(Integer userId) {
		List<PurchaseList> entities = purchaseListRepository.findByUserId(userId);

		List<PurchaseListDTO> dtolist = entities.stream().map(purchaseList -> {

			PurchaseListDTO listDto = new PurchaseListDTO();
			listDto.setId(purchaseList.getId());
			listDto.setCreatedAt(purchaseList.getCreatedAt());
			listDto.setTotalAmount(purchaseList.getTotalAmount());

			List<PurchaseListItemDTO> itemDtos = purchaseList.getPurchaseListItems().stream().map(pit -> {
				PurchaseListItemDTO itemDto = new PurchaseListItemDTO();
				itemDto.setId(pit.getId());
				itemDto.setCreatedAt(pit.getCreatedAt());
				itemDto.setPriceAtPurchase(pit.getPriceAtPurchase());
				itemDto.setQuantity(pit.getQuantity());

				itemDto.setInventoryItem(mapper.map(pit.getInventoryItem(), InventoryItemDTO.class));
				if (pit.getAppliedPromotion() != null) {
					itemDto.setAppliedPromotion(mapper.map(pit.getAppliedPromotion(), PromotionDTO.class));
				}

				return itemDto;
			}).toList();

			listDto.setPurchaseListItems(itemDtos);

			return listDto;
		}).toList();

		return new PurchaseHistoryDTO(userId, dtolist);
	}
}
