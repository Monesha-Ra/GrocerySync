package com.infy.grocerysync.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer>{
	
	 public List<Product> findByNameContainingIgnoreCase(String name);
	 public Optional<Product> findById(Integer id);
	 public List<Product> findByCategoryContainingIgnoreCase(String name);

	 
     
	 public List<Product> findByTags_Id(Integer tagIds);

	 List<Product> findBySubCategoryAndIdNot(String subCategory,Integer productId );

	 
	 List<Product> findBySubCategoryAndId(String subCategory, Integer productId);


}
