package com.infy.grocerysync.repository;

import com.infy.grocerysync.entity.Product;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProdSuggestionRepository extends JpaRepository<Product, Integer> {

   @Query("SELECT p FROM Product p " +
          "WHERE p.category IN (" +
          "  SELECT DISTINCT it.inventoryItem.product.category FROM PurchaseListItem it " +
          "  WHERE it.purchaseList.user.id = :userId" +
          ") " +
          "AND p.id NOT IN (" +
          "  SELECT it.inventoryItem.product.id FROM PurchaseListItem it " +
          "  WHERE it.purchaseList.user.id = :userId" +
          ") " +
          "GROUP BY p.id")
   List<Product> findFavoriteSuggestions(@Param("userId") Integer userId, Pageable pageable);

   @Query("SELECT p FROM Product p " +
          "WHERE p.category IN (" +
          "  SELECT DISTINCT it.inventoryItem.product.category FROM PurchaseListItem it " +
          "  WHERE it.purchaseList.user.id = :userId" +
          ") " +
          "AND p.id NOT IN (" +
          "  SELECT it.inventoryItem.product.id FROM PurchaseListItem it " +
          "  WHERE it.purchaseList.user.id = :userId" +
          ") " +
          "ORDER BY p.createdAt DESC")
   List<Product> findNewArrivalSuggestions(@Param("userId") Integer userId, Pageable pageable);
}