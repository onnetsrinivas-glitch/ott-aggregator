package com.onnet.onstream.prod.sanitize.controller;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.onnet.onstream.prod.sanitize.model.Episode;
import com.onnet.onstream.prod.sanitize.model.Root;
import com.onnet.onstream.prod.sanitize.model.Season;
import com.onnet.onstream.prod.sanitize.service.ContentService;
import com.onnet.onstream.util.model.PageVO;

@RestController
@RequestMapping("/data/contents")
public class ContentController {

	private static final Logger logger = LoggerFactory.getLogger(ContentController.class);
	private static final int DEFAULT_PAGE_SIZE = 20;
	private static final int MAX_PAGE_SIZE = 100;
	private static final int SEPERATE_PAGE_SIZE = 50;

	private final ContentService contentService;

	public ContentController(ContentService contentService) {
		this.contentService = contentService;
	}

	@GetMapping("/types")
	public ResponseEntity<List<Integer>> getDistinctType(@RequestParam Optional<String> from,
			@RequestParam Optional<String> to) {
		try {
			logger.info("Fetching distinct content types from: {}, to: {}", from.orElse(null), to.orElse(null));
			List<Integer> types = contentService.getDistinctContentType(from, to);
			return ResponseEntity.ok(types);
		} catch (Exception e) {
			logger.error("Error fetching distinct content types", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		}
	}

	@GetMapping("")
	public ResponseEntity<PageVO<Root>> getData(@RequestParam Integer contentType,
			@RequestParam(defaultValue = "1") Integer pageNo,
			@RequestParam(defaultValue = DEFAULT_PAGE_SIZE + "") Integer pageSize, @RequestParam Optional<String> from,
			@RequestParam Optional<String> to) {
		try {
			pageSize = validatePageSize(pageSize, "root");
			logger.info("Fetching content data for type: {}, page: {}, size: {}", contentType, pageNo, pageSize);
			PageVO<Root> data = contentService.getDataPageableByContentType(contentType, pageNo, pageSize, from, to);
			return ResponseEntity.ok(data);
		} catch (IllegalArgumentException e) {
			logger.warn("Invalid request parameters: {}", e.getMessage());
			return ResponseEntity.badRequest().body(null);
		} catch (Exception e) {
			logger.error("Error fetching content data", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		}
	}

	@GetMapping("/seasons")
	public ResponseEntity<PageVO<Season>> getSeasonData(@RequestParam String onId,
			@RequestParam(defaultValue = "1") Integer pageNo,
			@RequestParam(defaultValue = DEFAULT_PAGE_SIZE + "") Integer pageSize, @RequestParam Optional<String> from,
			@RequestParam Optional<String> to) {
		try {
			pageSize = validatePageSize(pageSize, "season");
			logger.info("Fetching season data for onId: {}, page: {}, size: {}", onId, pageNo, pageSize);
			if (onId == null || onId.isEmpty()) {
				throw new IllegalArgumentException("onId cannot be null or empty");
			}
			PageVO<Season> seasons = contentService.getSeasonPageableByOnId(onId, pageNo, pageSize, from, to);
			return ResponseEntity.ok(seasons);
		} catch (IllegalArgumentException e) {
			logger.warn("Invalid request parameters: {}", e.getMessage());
			return ResponseEntity.badRequest().body(null);
		} catch (Exception e) {
			logger.error("Error fetching season data", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		}
	}

	@GetMapping("/episodes")
	public ResponseEntity<PageVO<Episode>> getEpisodeData(@RequestParam String onSId,
			@RequestParam(defaultValue = "1") Integer pageNo,
			@RequestParam(defaultValue = DEFAULT_PAGE_SIZE + "") Integer pageSize, @RequestParam Optional<String> from,
			@RequestParam Optional<String> to) {
		try {
			pageSize = validatePageSize(pageSize, "episode");
			logger.info("Fetching episode data for onSId: {}, page: {}, size: {}", onSId, pageNo, pageSize);
			if (onSId == null || onSId.isEmpty()) {
				throw new IllegalArgumentException("onSId cannot be null or empty");
			}
			PageVO<Episode> episodes = contentService.getEpisodePageableByOnSId(onSId, pageNo, pageSize, from, to);
			return ResponseEntity.ok(episodes);
		} catch (IllegalArgumentException e) {
			logger.warn("Invalid request parameters: {}", e.getMessage());
			return ResponseEntity.badRequest().body(null);
		} catch (Exception e) {
			logger.error("Error fetching episode data", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		}
	}

	@GetMapping("/seasonList")
	public ResponseEntity<PageVO<Season>> getSeasonData(@RequestParam(defaultValue = "1") Integer pageNo,
			@RequestParam(defaultValue = DEFAULT_PAGE_SIZE + "") Integer pageSize, @RequestParam Optional<String> from,
			@RequestParam Optional<String> to) {
		try {
			pageSize = validatePageSize(pageSize, "season");
			logger.info("Fetching season data, page: {}, size: {}", pageNo, pageSize);
			PageVO<Season> seasons = contentService.getSeasonPageable(pageNo, pageSize, from, to);
			return ResponseEntity.ok(seasons);
		} catch (IllegalArgumentException e) {
			logger.warn("Invalid request parameters: {}", e.getMessage());
			return ResponseEntity.badRequest().body(null);
		} catch (Exception e) {
			logger.error("Error fetching season data", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		}
	}

	@GetMapping("/episodeList")
	public ResponseEntity<PageVO<Episode>> getEpisodeData(@RequestParam(defaultValue = "1") Integer pageNo,
			@RequestParam(defaultValue = DEFAULT_PAGE_SIZE + "") Integer pageSize, @RequestParam Optional<String> from,
			@RequestParam Optional<String> to) {
		try {
			pageSize = validatePageSize(pageSize, "episode");
			logger.info("Fetching episode data page: {}, size: {}", pageNo, pageSize);
			PageVO<Episode> episodes = contentService.getEpisodePageable(pageNo, pageSize, from, to);
			return ResponseEntity.ok(episodes);
		} catch (IllegalArgumentException e) {
			logger.warn("Invalid request parameters: {}", e.getMessage());
			return ResponseEntity.badRequest().body(null);
		} catch (Exception e) {
			logger.error("Error fetching episode data", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		}
	}

	private int validatePageSize(int pageSize, String type) {
		if (pageSize <= 0) {
			logger.warn("Invalid pageSize: {}. Using default: {}", pageSize, DEFAULT_PAGE_SIZE);
			return DEFAULT_PAGE_SIZE;
		}
		if (pageSize > MAX_PAGE_SIZE && !type.equals("root")) {
			logger.warn("PageSize {} exceeds maximum allowed {}. Using maximum.", pageSize, MAX_PAGE_SIZE);
			return MAX_PAGE_SIZE;
		}
		if (pageSize > SEPERATE_PAGE_SIZE && type.equals("root")) {
			logger.warn("PageSize {} exceeds maximum allowed {}. Using maximum.", pageSize, SEPERATE_PAGE_SIZE);
			return SEPERATE_PAGE_SIZE;
		}
		return pageSize;
	}
}