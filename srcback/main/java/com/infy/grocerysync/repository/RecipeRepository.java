package com.infy.grocerysync.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.entity.Recipe;

@Repository
public interface RecipeRepository extends CrudRepository<Recipe, Integer>{
	@Query("SELECT r FROM Recipe r WHERE LOWER(r.ingredients) LIKE LOWER(CONCAT('%', :ingredient, '%'))")
	List<Recipe> findByIngredient(@Param("ingredient") String ingredient);

}
