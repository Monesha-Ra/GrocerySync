package com.infy.grocerysync.repository;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.entity.Budget;
import com.infy.grocerysync.entity.User;

@Repository
public interface BudgetRepository extends CrudRepository<Budget, Integer>{

	 Optional<Budget> findByUser(User user);
	
	
}