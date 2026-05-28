package com.infy.grocerysync.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.entity.Store;

@Repository
public interface StoreListRepository extends JpaRepository<Store,Integer>{

}
