package com.onnet.onstream.prod.sanitize;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.onnet.onstream.prod.fetch.controller.EkWatchoProdContentsController;

@RestController
@CrossOrigin(origins = "*")
@EnableScheduling
@RequestMapping("/sanitize/contents")
public class SanitizeSchedule {

	@Value("${updateDateCount:3}")
	Integer updateCount;

	@Autowired
	private EkWatchoProdContentsController ekWatchoController;

	@GetMapping("/updateAllCatalog")
	@Scheduled(cron = "0 0 5 * * *")
	public void updateCatalog() {
		try {
			ekWatchoController.updateCatalog();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@GetMapping("/populateAllCatalog")
	public void populateCatalog() {
		ekWatchoController.populateCatalog();

	}

}
