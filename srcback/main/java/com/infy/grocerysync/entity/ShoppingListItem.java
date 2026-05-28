package com.infy.grocerysync.entity;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "shopping_list_item")
@Data
@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
public class ShoppingListItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@OneToOne
	@JoinColumn(name = "product_id")
	private Product product;

	private Integer quantity;

	@ManyToOne
	@JoinColumn(name = "shopping_list_id")
	@JsonIgnore
	private ShoppingList shoppingList;

	@OneToMany(mappedBy = "shoppingListItem")
	@JsonIgnore
	private List<Notes> notes;

	@OneToMany(mappedBy = "shoppingListItem")
	@JsonIgnore
	private List<ShoppingListItemLog> shoppingListItemLog;

	private Double notificationThreshold;

}
