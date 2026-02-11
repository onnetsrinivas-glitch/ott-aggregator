//package com.onnet.onstream.security;
//
//import java.io.FileInputStream;
//import java.io.IOException;
//
//import org.apache.poi.ss.usermodel.Cell;
//import org.apache.poi.ss.usermodel.Row;
//import org.apache.poi.ss.usermodel.Sheet;
//import org.apache.poi.ss.usermodel.Workbook;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//import org.json.JSONArray;
//import org.json.JSONObject;
//
//import com.onnet.onstream.contentProd.controller.HotstarContentsController;
//
//public class ExcelToJsonConverter {
//
//	public static void main(String[] args) {
//		String excelFilePath = "C:\\Users\\Prathibha\\Downloads\\Updated_hotstar_data_.xlsx";
//		int batchSize = 1000;
//		try (FileInputStream inputStream = new FileInputStream(excelFilePath)) {
//			Workbook workbook = new XSSFWorkbook(inputStream);
//			Sheet sheet = workbook.getSheetAt(0);
//
//			JSONArray jsonArray = new JSONArray();
//
//			Row headerRow = sheet.getRow(0);
//			int numColumns = headerRow.getLastCellNum();
//
//			int rowIndex = 1; // Start from the second row (0-based index)
//			while (rowIndex <= sheet.getLastRowNum()) {
//				for (int batchCount = 0; batchCount < batchSize && rowIndex <= sheet.getLastRowNum(); batchCount++) {
//					Row row = sheet.getRow(rowIndex);
//					if (row != null) {
//						JSONObject jsonObject = new JSONObject();
//
//						for (int cellIndex = 0; cellIndex < numColumns; cellIndex++) {
//							Cell headerCell = headerRow.getCell(cellIndex);
//							Cell cell = row.getCell(cellIndex);
//
//							if (headerCell != null && cell != null) {
//								String key = headerCell.getStringCellValue();
//								switch (cell.getCellType()) {
//								case STRING:
//									jsonObject.put(key, cell.getStringCellValue());
//									break;
//								case NUMERIC:
//									jsonObject.put(key, cell.getNumericCellValue());
//									break;
//								case BOOLEAN:
//									jsonObject.put(key, cell.getBooleanCellValue());
//									break;
//								default:
//									jsonObject.put(key, "");
//								}
//							}
//						}
//
//						HotstarContentsController hotstarContentsController = new HotstarContentsController();
//						hotstarContentsController.getCatalog(jsonObject);
//					}
//				}
//			}
//
//			workbook.close();
//
//			System.out.println(jsonArray.toString(2)); // The "2" argument adds indentation for better readability
//		} catch (IOException e) {
//			e.printStackTrace();
//		}
//	}
//}
