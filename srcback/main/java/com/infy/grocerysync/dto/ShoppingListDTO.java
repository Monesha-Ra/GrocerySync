package com.infy.grocerysync.dto;

import java.time.LocalDateTime;
import java.util.List;


import lombok.Data;

@Data
public class ShoppingListDTO {
	private Integer id;
    private String name;
    private String tag;
    private UserDTO user;
    private List<ShoppingListItemDTO> shoppingListItems;
    private boolean isRecurring;
    private LocalDateTime createdAt;
}
