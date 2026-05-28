package com.infy.grocerysync.dto;
import lombok.AllArgsConstructor;
import lombok.Data; import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor 
@NoArgsConstructor 
public class AlternativeProductDTO 
{    public AlternativeProductDTO(Integer id, String name, String brand, String subCategory2, Integer price2,
			String reason2) {
		// TODO Auto-generated constructor stub
	}
     private Integer productId;  
	 private String productName;  
	  
	 private Integer price;  
	 private Integer stock;  
	 private String reason; // CHEAPER or OUT_OF_STOCK }
}
