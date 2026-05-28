package com.infy.service;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.infy.grocerysync.dto.ProductDTO;
import com.infy.grocerysync.entity.Product;
import com.infy.grocerysync.entity.Tag;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.repository.ProductRepository;
import com.infy.grocerysync.service.ProductServiceImpl;
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @InjectMocks
    private ProductServiceImpl productService;
    @Mock
    private ProductRepository productRepository;
    private Product product;
    private Tag tag;
    @BeforeEach
    void setup() {
        tag = new Tag();
        tag.setId(1);
        tag.setName("Healthy");
        product = new Product();
        product.setId(1);
        product.setName("Milk");
        product.setDescription("desc");
        product.setCategory("Dairy");
        product.setSubCategory("Sub");
        product.setBrand("Amul");
        product.setIngredientsList("Milk");
        product.setAllergenWarnings("None");
        product.setHealth_score(10);
        product.setTags(List.of(tag));
    }
    @Test
    void getAllProducts_success() {
        when(productRepository.findAll())
                .thenReturn(List.of(product));
        List<ProductDTO> result =
                productService.getAllProducts();
        assertEquals(1, result.size());
        assertEquals("Milk",
                result.get(0).getName());
    }
    @Test
    void getAllProducts_empty() {
        when(productRepository.findAll())
                .thenReturn(List.of());
        List<ProductDTO> result =
                productService.getAllProducts();
        assertTrue(result.isEmpty());
    }
    @Test
    void getProductsByName_success() {
        when(productRepository
                .findByNameContainingIgnoreCase("Milk"))
                .thenReturn(List.of(product));
        List<ProductDTO> result =
                productService.getProductsByName("Milk");
        assertEquals(1, result.size());
    }
    @Test
    void getProductsByName_empty() {
        when(productRepository
                .findByNameContainingIgnoreCase("abc"))
                .thenReturn(List.of());
        List<ProductDTO> result =
                productService.getProductsByName("abc");
        assertTrue(result.isEmpty());
    }
    @Test
    void getProductById_success()
            throws GroceryException {
        when(productRepository.findById(1))
                .thenReturn(Optional.of(product));
        ProductDTO dto =
                productService.getProductById(1);
        assertNotNull(dto);
        assertEquals("Milk", dto.getName());
    }
    @Test
    void getProductById_notFound() {
        when(productRepository.findById(1))
                .thenReturn(Optional.empty());
        assertThrows(GroceryException.class,
                () -> productService.getProductById(1));
    }
    @Test
    void getProductsByCategory_success() {
        when(productRepository
                .findByCategoryContainingIgnoreCase("Dairy"))
                .thenReturn(List.of(product));
        List<ProductDTO> result =
                productService
                        .getProductsByCategory("Dairy");
        assertEquals(1, result.size());
    }
    @Test
    void getProductsByCategory_empty() {
        when(productRepository
                .findByCategoryContainingIgnoreCase("Snacks"))
                .thenReturn(List.of());
        List<ProductDTO> result =
                productService
                        .getProductsByCategory("Snacks");
        assertTrue(result.isEmpty());
    }
    @Test
    void filterByTags_success() {
        when(productRepository.findByTags_Id(1))
                .thenReturn(List.of(product));
        List<ProductDTO> result =
                productService.filterByTags(1);
        assertEquals(1, result.size());
    }
    @Test
    void filterByTags_empty() {
        when(productRepository.findByTags_Id(1))
                .thenReturn(List.of());
        List<ProductDTO> result =
                productService.filterByTags(1);
        assertTrue(result.isEmpty());
    }
    @Test
    void getProductsByIds_success() {
        when(productRepository.findAllById(any()))
                .thenReturn(List.of(product));
        List<ProductDTO> result =
                productService.getProductsByIds(
                        List.of(1));
        assertEquals(1, result.size());
    }
    @Test
    void getProductsByIds_empty() {
        when(productRepository.findAllById(any()))
                .thenReturn(List.of());
        List<ProductDTO> result =
                productService.getProductsByIds(
                        List.of(1));
        assertTrue(result.isEmpty());
    }
    @Test
    void getAlternativeProducts_returnsNull() {
        List<ProductDTO> result =
                productService.getAlternativeProducts(1);
        assertNull(result);
    }
}
