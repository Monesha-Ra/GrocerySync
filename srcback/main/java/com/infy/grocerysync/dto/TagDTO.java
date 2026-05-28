package com.infy.grocerysync.dto;



import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class TagDTO {
	
	

	private Integer id;
	private String name;

	@CreationTimestamp
	private LocalDateTime createdAt;
	
}
