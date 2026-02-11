package com.onnet.onstream.prod.logs;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SantizationLogsService {

	@Autowired
	private SantizationLogsRepo contentRepo;

	public SantizationLogs saveContentLogs(SantizationLogs content) {
		return contentRepo.save(content);
	}

	private static final List<String> SUPPORTED_DATE_FORMATS = List.of("yyyy-MM-dd'T'HH:mm:ss", "yyyy-MM-dd HH:mm:ss",
			"yyyy-MM-dd", "dd-MM-yyyy", "MM/dd/yyyy", "yyyyMMdd");

	public void createLog(String contentId, String comment, String type, String providerId, String providerName) {
		LocalDate today = LocalDate.now();
		SantizationLogs existingLog = contentRepo.findByProviderIdAndContentTypeAndOnDate(providerId, type, today);

		if (existingLog != null) {
			if (existingLog.info == null) {
				existingLog.info = new HashMap<>();
			}
			if (!existingLog.info.containsKey(contentId)) {
				existingLog.info.put(contentId, comment);
			}
			existingLog.count = existingLog.info.size();
			contentRepo.save(existingLog);
		} else {
			SantizationLogs newLog = new SantizationLogs();
			newLog.count = 1;
			newLog.providerId = providerId;
			newLog.providerName = providerName;
			newLog.contentType = type;
			newLog.info = Map.of(contentId, comment);
			newLog.onDate = today;
			contentRepo.save(newLog);
		}
	}

	public List<SantizationLogs> contentLogsHistory(String from, String to) {
		LocalDate startDate = parseDateString(from);
		LocalDate endDate = parseDateString(to);
		return contentRepo.findByOnDate(startDate, endDate);
	}

	private LocalDate parseDateString(String dateString) {
		if (dateString == null || dateString.isEmpty()) {
			throw new IllegalArgumentException("Date string cannot be null or empty");
		}

		for (String format : SUPPORTED_DATE_FORMATS) {
			try {
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
				if (isDateFormatWithoutTime(format)) {
					LocalDate date = LocalDate.parse(dateString, formatter);
					return date;
				}
				return LocalDateTime.parse(dateString, formatter).toLocalDate();
			} catch (DateTimeParseException e) {
				continue;
			}
		}
		throw new IllegalArgumentException(
				"Unsupported date format: " + dateString + ". Supported formats: " + SUPPORTED_DATE_FORMATS);
	}

	private boolean isDateFormatWithoutTime(String format) {
		return format.equals("yyyy-MM-dd") || format.equals("dd-MM-yyyy") || format.equals("MM/dd/yyyy")
				|| format.equals("yyyyMMdd");
	}

}
