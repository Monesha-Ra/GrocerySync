package com.infy.grocerysync.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.infy.grocerysync.dto.ProductDTO;
import com.infy.grocerysync.dto.TagDTO;
import com.infy.grocerysync.entity.Product;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.repository.ProductRepository;

@Service
public class ProductServiceImpl implements ProductService{
	
	@Autowired
	private ProductRepository productRepository;
	
	
	private ModelMapper mapper=new ModelMapper();
	@Override
	public List<ProductDTO> getAllProducts() {
		List<Product> products =productRepository.findAll();
		
		return products.stream().map(product ->{
			ProductDTO dto=new ProductDTO();
			dto.setId(product.getId());
			dto.setName(product.getName());
			dto.setDescription(product.getDescription());
			dto.setCategory(product.getCategory());
			dto.setSubCategory(product.getSubCategory());
			dto.setBrand(product.getBrand());
			dto.setAllergenWarnings(product.getAllergenWarnings());
			dto.setIngredientsList(product.getIngredientsList());
			dto.setHealth_score(product.getHealth_score());
			List<TagDTO> tags=product.getTags().stream().map(tag->{
				TagDTO t=new TagDTO();
				t.setId(tag.getId());
				t.setName(tag.getName());
				t.setCreatedAt(tag.getCreatedAt());
				return t;
			}).collect(Collectors.toList());
			dto.setTags(tags);
			dto.setCreatedAt(product.getCreatedAt());
			return dto;
		}).collect(Collectors.toList());
	}

	@Override
	public List<ProductDTO> getProductsByName(String name) {
		
		List<Product> products =productRepository.findByNameContainingIgnoreCase(name);
		return products.stream().map(product ->{
			ProductDTO dto=new ProductDTO();
			dto.setId(product.getId());
			dto.setName(product.getName());
			dto.setDescription(product.getDescription());
			dto.setCategory(product.getCategory());
			dto.setSubCategory(product.getSubCategory());
			dto.setBrand(product.getBrand());
			dto.setAllergenWarnings(product.getAllergenWarnings());
			dto.setIngredientsList(product.getIngredientsList());
			dto.setHealth_score(product.getHealth_score());
			List<TagDTO> tags=product.getTags().stream().map(tag->{
				TagDTO t=new TagDTO();
				t.setId(tag.getId());
				t.setName(tag.getName());
				t.setCreatedAt(tag.getCreatedAt());
				return t;
			}).collect(Collectors.toList());
			dto.setTags(tags);
			dto.setCreatedAt(product.getCreatedAt());
			return dto;
		}).collect(Collectors.toList());
	}
	@Override
	public ProductDTO getProductById(Integer id) throws GroceryException {
		
		Product product =productRepository.findById(id).orElseThrow(()->new GroceryException("Some error occured"));
		
			ProductDTO dto=new ProductDTO();
			dto.setId(product.getId());
			dto.setName(product.getName());
			dto.setDescription(product.getDescription());
			dto.setCategory(product.getCategory());
			dto.setSubCategory(product.getSubCategory());
			dto.setBrand(product.getBrand());
			dto.setNutritionInformation(product.getNutritionInformation());
			dto.setAllergenWarnings(product.getAllergenWarnings());
			dto.setIngredientsList(product.getIngredientsList());
			dto.setHealth_score(product.getHealth_score());
			List<TagDTO> tags=product.getTags().stream().map(tag->{
				TagDTO t=new TagDTO();
				t.setId(tag.getId());
				t.setName(tag.getName());
				t.setCreatedAt(tag.getCreatedAt());
				return t;
			}).collect(Collectors.toList());
//			mapper.map(product.getTags(),List.class);
			dto.setTags(tags);
			dto.setCreatedAt(product.getCreatedAt());
			
			return dto;
		
	}

	@Override
	public List<ProductDTO> getProductsByCategory(String category) {
		List<Product> products =productRepository.findByCategoryContainingIgnoreCase(category);
		return products.stream().map(product ->{
			ProductDTO dto=new ProductDTO();
			dto.setId(product.getId());
			dto.setName(product.getName());
			dto.setDescription(product.getDescription());
			dto.setCategory(product.getCategory());
			dto.setSubCategory(product.getSubCategory());
			dto.setBrand(product.getBrand());
			dto.setAllergenWarnings(product.getAllergenWarnings());
			dto.setIngredientsList(product.getIngredientsList());
			dto.setHealth_score(product.getHealth_score());

			List<TagDTO> tags=product.getTags().stream().map(tag->{
				TagDTO t=new TagDTO();
				t.setId(tag.getId());
				t.setName(tag.getName());
				t.setCreatedAt(tag.getCreatedAt());
				return t;
			}).collect(Collectors.toList());
			dto.setTags(tags);
			dto.setCreatedAt(product.getCreatedAt());
			return dto;
		}).collect(Collectors.toList());
	}

	@Override
	public List<ProductDTO> filterByTags(Integer tagIds) {
		
		List<Product> products=productRepository.findByTags_Id(tagIds);
		List<ProductDTO> productsDTO=products.stream().map((p)->
		{
			return mapper.map(p,ProductDTO.class);
		}
			).collect(Collectors.toList());
		
		return productsDTO;
		}
	@Override
	public List<ProductDTO> getProductsByIds(List<Integer> ids){
		return productRepository.findAllById(ids).stream().map((p)->{
			return mapper.map(p,ProductDTO.class);
		}
				).collect(Collectors.toList());
	}
	
	
	public List<ProductDTO> getAlternativeProducts(Integer productId) {
		// TODO Auto-generated method stub
		return null;
	}

}
