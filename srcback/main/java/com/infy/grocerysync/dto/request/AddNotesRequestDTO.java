package com.infy.grocerysync.dto.request;

import org.springframework.validation.annotation.Validated;

import com.infy.grocerysync.entity.ShoppingListItem;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Validated
public class AddNotesRequestDTO {

	@NotBlank(message="{VALIDATION.NOTE.NOTE_NOT_EMPTY}")
	private String note;
	
	@NotNull(message="VALIDATION.NOTE.SHOPPING_LIST_ITEM_REQUIRED")
	private ShoppingListItem shoppingListItem;
}
