package com.onnet.onstream.prod.sanitize.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.onnet.onstream.prod.sanitize.service.ProviderService;

@RestController
@RequestMapping("/provider")
public class ProviderController {

	private Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private ProviderService providerService;

	@GetMapping("/update")
	public void updateProvider() {

		logger.info("APIID : SANAC01 Begin");

		logger.debug("APIID : SANAC01 Begin");

		providerService.updateProviderByOnnet();

		logger.debug("APIID : SANAC01 Exit. response: {}");

	}

}
