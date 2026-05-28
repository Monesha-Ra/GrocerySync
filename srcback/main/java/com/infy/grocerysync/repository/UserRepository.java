package com.infy.grocerysync.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.entity.User;

@Repository
public interface UserRepository extends CrudRepository<User, Integer>{
	public Optional<User> findByEmail(String email);

	
	@Query("""
			SELECT DISTINCT u FROM User u
				JOIN FETCH u.role r
				INNER JOIN ShoppingList sl ON u.id=sl.user.id
				INNER JOIN ShoppingListItem sli ON sl.id=sli.shoppingList.id
				INNER JOIN Product p ON p.id=sli.product.id
				INNER JOIN InventoryItem ii on p.id=ii.product.id
			WHERE ii.id=:inventoryId AND :discount >= sli.notificationThreshold
				
			""")
	public List<User> findTargetUsers(Integer inventoryId,Double discount);

	public Optional<User> findById(Integer id);

}