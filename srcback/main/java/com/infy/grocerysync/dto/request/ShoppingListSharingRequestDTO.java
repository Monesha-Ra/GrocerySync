package com.infy.grocerysync.dto.request;

import org.springframework.validation.annotation.Validated;

import com.infy.grocerysync.model.PermissionType;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
@Validated
public class ShoppingListSharingRequestDTO {

	@NotNull(message="{VALIDATION.NOTE.SHOPPING_LIST_REQUIRED}")
	private Integer shoppingListId;
	@NotBlank(message="{VALIDATION.SHARING.EMAIL_NOT_BLANK}")
	@Email(message="{VALIDATION.SHARING.EMAIL_INVALID}")
	private String email;

	@NotNull(message="VALIDATION.SHARING.PERMISSION_REQUIRED")
	private PermissionType permission;
}

