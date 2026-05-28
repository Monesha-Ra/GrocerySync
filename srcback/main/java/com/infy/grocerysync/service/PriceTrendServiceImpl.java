package com.infy.grocerysync.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.infy.grocerysync.dto.request.PriceTrendRequestDTO;
import com.infy.grocerysync.dto.response.PriceTrendResponseDTO;
import com.infy.grocerysync.entity.PriceHistory;
import com.infy.grocerysync.entity.Store;
import com.infy.grocerysync.exception.GroceryException;
import com.infy.grocerysync.repository.PriceTrendRepository;
import com.infy.grocerysync.repository.StoreRepository;

@Service
public class PriceTrendServiceImpl implements PriceTrendService{
	
	@Autowired
	private PriceTrendRepository priceTrendRepo;
	
	@Autowired
	private StoreRepository storeRepo;
	
	private ModelMapper modelMapper = new ModelMapper();
	
	@Override
	public List<PriceTrendResponseDTO> getPriceTrend(PriceTrendRequestDTO request) throws GroceryException {
		System.out.println("Fetching trend"+request.getProductId()+"Stores"+request.getStoreIds());
		List<PriceTrendResponseDTO> result =new ArrayList<>();
		modelMapper.typeMap(PriceHistory.class, PriceTrendResponseDTO.PricePointDTO.class)
		.addMappings(mapper->mapper.map(PriceHistory::getRecordedAt, PriceTrendResponseDTO.PricePointDTO::setDate));
		
		for (Integer sId: request.getStoreIds()) {
			Store store =storeRepo.findById(sId).orElseThrow(()-> new GroceryException("SERVICE.STORE_NOT_FOUND"));
			
			PriceTrendResponseDTO storeDto= new PriceTrendResponseDTO();
			storeDto.setStoreName(store.getName());
			
			List<PriceHistory> historyEntities=priceTrendRepo.findTrend(request.getProductId(), sId);
			
			List<PriceTrendResponseDTO.PricePointDTO> points= historyEntities.stream()
					.map(entity->{
						PriceTrendResponseDTO.PricePointDTO point =new PriceTrendResponseDTO.PricePointDTO();
						point.setPrice(entity.getPrice());
						point.setDate(entity.getRecordedAt().toString());
						return point;
					})
					.collect(Collectors.toList());
			
			storeDto.setHistory(points);
			result.add(storeDto);
			
		}
		
		
		
		return result;
	}
	
}
