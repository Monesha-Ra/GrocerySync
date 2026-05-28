package com.infy.grocerysync.dto.request;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class AnalyticsRequestDTO {
	private List<Long> ids = null;
	
	@JsonFormat(pattern="yyyy-MM-dd")
	@DateTimeFormat(iso=DateTimeFormat.ISO.DATE)
	private LocalDate startDate = null;
	@JsonFormat(pattern="yyyy-MM-dd")
	@DateTimeFormat(iso=DateTimeFormat.ISO.DATE)
	private LocalDate endDate = null;
}
