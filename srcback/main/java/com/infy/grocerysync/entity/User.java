package com.infy.grocerysync.entity;

import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Data;

@Data
@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	private String name;
	private Long phone;
	private String email;
	private String password;

	
	@ManyToOne
	@JoinColumn(name = "role_id")
	private Role role;

	private String address;
	@ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(name="user_tag",
	joinColumns=@JoinColumn(name="user_id"),
	inverseJoinColumns=@JoinColumn(name="tag_id")
			)
	
	private List<Tag> tags;
	
	@OneToMany(mappedBy="user")
	@JsonIgnore
	private List<ShoppingListSharing> shoppingListSharing;
	
	@OneToMany(mappedBy="user")
	@JsonIgnore
	private List<Notes> notes;
	
	
	@OneToMany(mappedBy="user")
	@JsonIgnore
	private List<ShoppingListItemLog> shoppingListItemLog;
	
	
	
	@CreationTimestamp
	private LocalDateTime createdAt;
	
	
}
