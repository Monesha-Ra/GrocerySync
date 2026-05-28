package com.infy.grocerysync.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
public class PurchaseListDTO {
	private Integer id;
	private UserDTO user;
	private Double totalAmount;
	private List<PurchaseListItemDTO> purchaseListItems;
	private LocalDateTime createdAt;

}
