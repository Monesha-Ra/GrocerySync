package com.infy.grocerysync.repository;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.infy.grocerysync.entity.Tag;

@Repository
public interface TagRepository extends CrudRepository<Tag,Integer> {
		Optional <Tag> findByNameIgnoreCase(String name);
}
