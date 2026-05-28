package com.infy.grocerysync.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SpendingHistoryDTO {
   private String date;
   private Double totalAmount;
}
