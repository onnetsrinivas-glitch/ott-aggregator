package com.onnet.onstream.prod.logs;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/contents")
public class SantizationLogsController {

	@Autowired
	private SantizationLogsService contentService;

	@GetMapping(value = "/logs", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
	public ResponseEntity<byte[]> getUpdatedContentsSheet(@RequestParam String from, @RequestParam String to) {
		List<SantizationLogs> data = contentService.contentLogsHistory(from, to);
		Workbook workbook = createExcel(data);

		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		try {
			workbook.write(outputStream);
			outputStream.close();
		} catch (IOException e) {
			e.printStackTrace();
		}

		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=content_updates.xlsx");

		return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_OCTET_STREAM)
				.body(outputStream.toByteArray());
	}

	private Workbook createExcel(List<SantizationLogs> data) {
		Workbook workbook = new XSSFWorkbook();
		Sheet sheet = workbook.createSheet("SantizationLogss");

		Row headerRow = sheet.createRow(0);
		headerRow.createCell(0).setCellValue("slNo");
		headerRow.createCell(1).setCellValue("onDate");
		headerRow.createCell(2).setCellValue("providerId");
		headerRow.createCell(3).setCellValue("count");

		for (int i = 0; i < data.size(); i++) {
			SantizationLogs contentUpdate = data.get(i);
			Row row = sheet.createRow(i + 1);
			row.createCell(0).setCellValue(i + 1);
			row.createCell(1).setCellValue(contentUpdate.getOnDate());
			row.createCell(2).setCellValue(contentUpdate.getProviderId());
			row.createCell(4).setCellValue(contentUpdate.getCount());
		}

		return workbook;
	}
}
