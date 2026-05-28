package com.infy.grocerysync.repository;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.entity.Store;

@Repository("storeRepo")
public interface StoreRepository extends CrudRepository<Store, Integer> {
	Optional<Store> findByAdminId(Integer adminId);
}
