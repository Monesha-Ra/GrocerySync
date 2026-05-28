package com.infy.grocerysync.dto.response;

import java.util.List;

import com.infy.grocerysync.dto.request.StockUpdateDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StockUpdateReportDTO {
	private Integer rowNum;
	private Boolean isSuccess;
	private StockUpdateDTO data;
	List<String> errors;
}
