package com.onnet.onstream.prod.sanitize.ekWatcho;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ekWatcho")
public class EkWatchoController {

	private Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private EkWatchoService sanitizeService;

	@GetMapping("/sanitize")
	public void sanitizeCatalog() {

		logger.info("EKWATCHOCT : C01 Begin");

		sanitizeService.sanitizeCatalog();

		logger.debug("EKWATCHOCT : SANAC01 Exit. response: {}");

	}

	@GetMapping("/updatedSanitize")
	public void sanitizeLatestCatalog(@RequestParam Optional<String> from, @RequestParam Optional<String> to) {
		logger.info("EKWATCHOCT : U01 Begin - Processing updated sanitization");

		logger.info("Provider EKWATCHO : From : {} to : {}", from, to);

		sanitizeService.sanitizeUpdatedCatalog(from, to);

		logger.debug("EKWATCHOCT : U01 Exit. response: {}");

	}
}
