package com.infy.grocerysync.dto.response;

import java.util.List;

import com.infy.grocerysync.dto.PurchaseListDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseHistoryDTO {
	private Integer userId;
	private List<PurchaseListDTO> purchaseLists;
}
