package com.infy.grocerysync.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class FavouriteDTO {

	private Integer id;

	private UserDTO user;

	private ProductDTO product;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;

}
