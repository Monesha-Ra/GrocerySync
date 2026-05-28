package com.infy.grocerysync.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.infy.grocerysync.dto.HomeResponseDTO;
import com.infy.grocerysync.dto.InventoryItemDTO;
import com.infy.grocerysync.dto.ProductDTO;
import com.infy.grocerysync.dto.response.ProdSuggestionDTO;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.model.GSUserDetails;
import com.infy.grocerysync.service.InventoryService;
import com.infy.grocerysync.service.ProdSuggestionService;
import com.infy.grocerysync.service.ProductService;
import com.infy.grocerysync.service.PromotionService;


@RestController
@RequestMapping("/grocsync")
@CrossOrigin(origins = "http://localhost:3000")
public class ProductController {
	private static final String IS_USER = "hasRole('USER')";
	
	@Autowired
	private ProductService productService;
	
	@Autowired
	private ProdSuggestionService prodSuggestionService;
	
	@Autowired
	private InventoryService inventoryService;
	@GetMapping(value="/products")
	@PreAuthorize(IS_USER)
	public ResponseEntity<List<ProductDTO>> getAllProducts() throws GroceryException {
		List<ProductDTO> productList = productService.getAllProducts();
		return new ResponseEntity<>(productList, HttpStatus.OK);
	}
	
	@GetMapping(value="/searchProduct")
	@PreAuthorize(IS_USER)
	public ResponseEntity<List<ProductDTO>> getProductsByName(@RequestParam String name) throws GroceryException {
		List<ProductDTO> productList = productService.getProductsByName(name);
		if(productList.isEmpty()) {
			return ResponseEntity.noContent().build();
		}
		return new ResponseEntity<>(productList, HttpStatus.OK);
	}
	@GetMapping(value="/getProductById/{id}")
	@PreAuthorize(IS_USER)
	public ResponseEntity<ProductDTO> getProductById(@PathVariable Integer id) throws GroceryException {
		ProductDTO product = productService.getProductById(id);
		if(product==null) {
			return ResponseEntity.noContent().build();
		}
		return new ResponseEntity<>(product, HttpStatus.OK);
	}
	
	@GetMapping(value="/searchcatg")
	@PreAuthorize(IS_USER)
	public ResponseEntity<List<ProductDTO>> getProductsByCategory(@RequestParam String category) throws GroceryException {
		List<ProductDTO> productList = productService.getProductsByCategory(category);
		if(productList.isEmpty()) {
			return ResponseEntity.noContent().build();
		}
		return new ResponseEntity<>(productList, HttpStatus.OK);
	}
	@GetMapping
	@PreAuthorize(IS_USER)
    public ResponseEntity<HomeResponseDTO> getHomeData() {

        List<ProductDTO> products = productService.getAllProducts();
        List<InventoryItemDTO> inventoryItems = inventoryService.getPromotedInventoryItems();
        HomeResponseDTO homeResponseDTO=new HomeResponseDTO(products,inventoryItems);

        return new ResponseEntity<>(homeResponseDTO,HttpStatus.OK);
    }
	
	@GetMapping(value="/filterProductsByTags")
	@PreAuthorize(IS_USER)
	public ResponseEntity<List<ProductDTO>> getProductsByTags(@RequestParam("id") Integer tagIds) throws GroceryException {
		
		List<ProductDTO> productList = productService.filterByTags(tagIds);
		if(productList.isEmpty()) {
			return ResponseEntity.noContent().build();
		}
		return new ResponseEntity<>(productList, HttpStatus.OK);
	}
	
	@GetMapping("/suggestion")
	@PreAuthorize(IS_USER)
	public ResponseEntity<List<ProdSuggestionDTO>> getSuggestions(@AuthenticationPrincipal GSUserDetails user){
		return ResponseEntity.ok(prodSuggestionService.getCategorizedSuggestions(user.getId()));
	}
	@PostMapping(value="/favProducts")
	@PreAuthorize(IS_USER)
	public ResponseEntity<List<ProductDTO>> getFavouriteProducts(@RequestBody List<Integer> ids) throws GroceryException {
		List<ProductDTO> productList = productService.getProductsByIds(ids);
		if(productList.isEmpty()) {
			return ResponseEntity.noContent().build(); 
		}
		return new ResponseEntity<>(productList, HttpStatus.OK); 
	}
	
}
