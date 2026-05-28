package com.infy.grocerysync.dto;

import com.infy.grocerysync.model.RecurringType;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RecurringListDTO {

   private Boolean recurring;

   private RecurringType recurringType;

   private Integer recurringFrequency;
}