package com.infy.grocerysync.utility;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.infy.grocerysync.dto.request.ProductSaleDTO;
import com.infy.grocerysync.dto.request.StockUpdateDTO;
import com.infy.grocerysync.exception.GroceryException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

@Component
public class ExcelUtil {

	@Autowired
	private Validator validator;

	public List<StockUpdateDTO> parseFile(MultipartFile file) throws GroceryException {
		List<StockUpdateDTO> result = new ArrayList<>();
		try (InputStream is = file.getInputStream(); Workbook wb = new XSSFWorkbook(is)) {

			Sheet sheet = wb.getSheetAt(0);

			for (Row row : sheet) {
				if (row.getRowNum() == 0)
					continue;
				Boolean isValid = true;
				Integer productId = getNumeric(row.getCell(0));
				Integer stock = getNumeric(row.getCell(1));
				Integer price = getNumeric(row.getCell(2));

				StockUpdateDTO stockUpdate = new StockUpdateDTO(row.getRowNum() + 1, productId, stock, price, isValid,
						new ArrayList<>());

				Set<ConstraintViolation<StockUpdateDTO>> violations = validator.validate(stockUpdate);
				if (!violations.isEmpty()) {
					stockUpdate.setErrors(
							violations.stream().map(v -> v.getPropertyPath() + ": " + v.getMessage()).toList());
					stockUpdate.setIsValid(false);
				}

				result.add(stockUpdate);
			}

			return result;
		} catch (Exception e) {
			throw new GroceryException("FILE.ERROR");
		}
	}

	private Integer getNumeric(Cell cell) {
		if (cell == null)
			return null;
		return switch (cell.getCellType()) {
		case STRING -> Integer.parseInt(cell.getStringCellValue());
		case NUMERIC -> (int) cell.getNumericCellValue();
		default -> null;
		};
	}

	private Workbook buildDailySalesSheet(Workbook wb, List<Map<String, Object>> dailySales) {
		Sheet sheet = wb.createSheet("Daily Sales");

		Row header = sheet.createRow(0);

		header.createCell(0).setCellValue("date");
		header.createCell(1).setCellValue("total_sales");
		header.createCell(2).setCellValue("promoted_sales");
		header.createCell(3).setCellValue("unpromoted_sales");

		int rowNum = 1;
		for (Map<String, Object> sale : dailySales) {
			Row row = sheet.createRow(rowNum++);
//			System.out.println(sale.get("total") + " " + sale.get("promoted") + " " + sale.get("unpromoted"));
			row.createCell(0).setCellValue((String) sale.get("date"));
			row.createCell(1).setCellValue((double) sale.get("total"));
			row.createCell(2).setCellValue((double) sale.get("promoted"));
			row.createCell(3).setCellValue((double) sale.get("unpromoted"));
		}

		for (int i = 0; i < 4; i++) {
			sheet.autoSizeColumn(i);
		}

		return wb;
	}

	private Workbook buildProductSalesSheet(Workbook wb, List<ProductSaleDTO> productSales) {
		Sheet sheet = wb.createSheet("Product Sales");

		Row header = sheet.createRow(0);

		header.createCell(0).setCellValue("product_id");
		header.createCell(1).setCellValue("product_name");
		header.createCell(2).setCellValue("quantity");
		header.createCell(3).setCellValue("sales");

		int rowNum = 1;

		for (ProductSaleDTO sale : productSales) {
			Row row = sheet.createRow(rowNum++);

			row.createCell(0).setCellValue(sale.getId());
			row.createCell(1).setCellValue(sale.getName());
			row.createCell(2).setCellValue(sale.getQuantity());
			row.createCell(3).setCellValue(sale.getSale());
		}

		for (int i = 0; i < 4; i++) {
			sheet.autoSizeColumn(i);
		}
		return wb;
	}

	private Workbook buildMonthlySalesSheet(Workbook wb,Map<String,List<Map<String, Object>>> monthlySales) {
		List<Map<String,Object>> storeSales = monthlySales.get("store");
		List<Map<String, Object>> industrySales = monthlySales.get("industry");
		
		Sheet sheet = wb.createSheet("Monthly Sales");

		Row header = sheet.createRow(0);

		header.createCell(0).setCellValue("month");
		header.createCell(1).setCellValue("store_sales");
		header.createCell(2).setCellValue("industry_avg_sales");
		header.createCell(3).setCellValue("percentage_difference");
		
		int rowNum = 1;
		for(int i = 0 ; i < storeSales.size() ; i++) {
			Row row = sheet.createRow(rowNum++);
			
			Double storeSale = (double) storeSales.get(i).get("sales");
			Integer industrySale = (int) industrySales.get(i).get("sales");
			
			Integer percentage = (int) (((storeSale - industrySale) / industrySale) * 100);
			
			
			row.createCell(0).setCellValue(Month.of((int) storeSales.get(i).get("month")).toString());
			row.createCell(1).setCellValue(storeSale);
			row.createCell(2).setCellValue(industrySale);
			row.createCell(3).setCellValue(percentage);
		}
		
		for (int i = 0; i < 4; i++) {
			sheet.autoSizeColumn(i);
		}
		
		return wb;
	}

	public byte[] buildAnalyticsReport(List<Map<String, Object>> dailySales, List<ProductSaleDTO> productSales,
			Map<String,List<Map<String, Object>>> monthlySales) throws GroceryException {
		try {
			Workbook wb = new XSSFWorkbook();

			buildDailySalesSheet(wb, dailySales);

			buildProductSalesSheet(wb, productSales);
			
			buildMonthlySalesSheet(wb,monthlySales);

			ByteArrayOutputStream out = new ByteArrayOutputStream();

			wb.write(out);
			wb.close();

			return out.toByteArray();
		} catch (IOException e) {
			throw new GroceryException("FILE.ERROR");
		}
	}
}
