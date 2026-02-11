package com.onnet.onstream.prod.sanitize.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.mongodb.DuplicateKeyException;
import com.onnet.onstream.prod.sanitize.model.Episode;
import com.onnet.onstream.prod.sanitize.model.Root;
import com.onnet.onstream.prod.sanitize.model.Season;
import com.onnet.onstream.prod.sanitize.repo.EpisodeRepo;
import com.onnet.onstream.prod.sanitize.repo.RootRepo;
import com.onnet.onstream.prod.sanitize.repo.SeasonRepo;
import com.onnet.onstream.util.helpers.UtilMapper;
import com.onnet.onstream.util.model.Metadata;
import com.onnet.onstream.util.model.PageVO;

@Service
public class ContentService {

	private static final Logger logger = LoggerFactory.getLogger(ContentService.class);

	private static final List<String> SUPPORTED_DATE_FORMATS = List.of("yyyy-MM-dd'T'HH:mm:ss", "yyyy-MM-dd HH:mm:ss",
			"yyyy-MM-dd", "dd-MM-yyyy", "MM/dd/yyyy", "yyyyMMdd");

	@Autowired
	private RootRepo rootRepo;
	@Autowired
	private SeasonRepo seasonRepo;
	@Autowired
	private EpisodeRepo episodeRepo;

	// -------------------- Root --------------------

	public Root updateRoot(Root root) {
		if (root == null || root.id == null || root.onId == null || root.onId.isBlank()) {
			logger.warn("Update Root failed: Invalid input.");
			return null;
		}
		root.lastUpdated = LocalDateTime.now();
		logger.info("Updating Root with ONID: {}", root.onId);
		return rootRepo.save(root);
	}

	public Root createRoot(Root root) {
		if (root == null || root.id != null || root.onId != null) {
			logger.warn("Create Root failed: Invalid root input.");
			return null;
		}

		root.onId = generateOnId();

		try {
			logger.info("Creating new Root with ONID: {}", root.onId);
			return rootRepo.save(root);
		} catch (DuplicateKeyException e) {
			String message = e.getMessage();
			logger.warn("Duplicate key exception while saving Root: {}", message);
			if (message != null && message.toLowerCase().contains("onid")) {
				return createRoot(root); // retry
			}
			throw e;
		} catch (Exception e) {
			logger.error("Error while creating Root", e);
			throw e;
		}
	}

	public Root getRootById(String id) {
		logger.debug("Fetching Root by id: {}", id);
		return rootRepo.findById(id).orElse(null);
	}

	public Root getRootByIdOrOnId(String id, String onId) {
		logger.debug("Fetching Root by id: {}", id);
		return rootRepo.findByIdOrOnId(id, onId).orElse(null);
	}

	public Root getRootByOnId(String onId) {
		logger.debug("Fetching Root by ONID: {}", onId);
		return rootRepo.findByOnId(onId).orElse(null);
	}

	public String generateOnId() {
		long id = generateRandomId();
		String onId = "ONID" + id;

		if (getExistsByOnId(onId)) {
			logger.debug("ONID already exists: {}. Retrying...", onId);
			return generateOnId(); // Retry
		}
		return onId;
	}

	private boolean getExistsByOnId(String onId) {
		return rootRepo.existsByOnId(onId);
	}

	private long generateRandomId() {
		long min = 1000000000L;
		long max = 9999999999L;
		return min + (long) (new Random().nextDouble() * (max - min));
	}

	public List<Root> getListContentByContentInfo(Root root) {

		List<String> titles = getAllTitles(root);

		if (titles == null || titles.isEmpty()) {
			return Collections.emptyList();
		}
		return rootRepo.findWithNullSafeDates(root.contentType, titles, root.releaseDate, root.releaseDateStr,
				root.year);
	}

	private List<String> getAllTitles(Root root) {
		List<String> titles = new ArrayList<>();

		addIfValid(root.title, titles);
		addIfValid(root.originalTitle, titles);

		if (root.titles != null && !root.titles.isEmpty()) {
			root.titles.forEach(name -> addIfValid(name.value, titles));
		}

		if (root.alternativeTitle != null && !root.alternativeTitle.isEmpty()) {
			root.alternativeTitle.forEach(name -> addIfValid(name, titles));
		}

		return titles;
	}

	private void addIfValid(String value, List<String> list) {
		if (value != null && !value.trim().isEmpty() && !list.contains(value)) {
			list.add(value);
		}
	}

	// -------------------- Season --------------------

	public Season getSeasonById(String seasonId) {
		logger.debug("Fetching Season by ID: {}", seasonId);
		return seasonRepo.findById(seasonId).orElse(null);
	}

	public Season getSeasonBySeasonDetails(String onId, int seasonNo) {
		logger.debug("Fetching Season by ONID: {} and seasonNo: {}", onId, seasonNo);
		return seasonRepo.findByOnIdAndSeasonNo(onId, seasonNo).orElse(null);
	}

	public Season createSeason(Season season, Root root) {
		Season saved = seasonRepo.save(season);
		if (saved != null) {
			Map<Integer, String> seasons = Optional.ofNullable(root.seasons).orElse(new HashMap<>());
			seasons.put(saved.seasonNo, saved.id);
			root.seasons = seasons;
			root.seasonCount = Optional.ofNullable(root.seasonCount).orElse(0) + 1;
			updateRoot(root);
			logger.info("Created new Season: {} under Root ONID: {}", saved.id, root.onId);
		}
		return saved;
	}

	public Season updateSeason(Season season) {
		if (season == null || season.id == null || season.onId == null || season.onId.isBlank()) {
			logger.warn("Update Season failed: Invalid input.");
			return null;
		}
		season.lastUpdated = LocalDateTime.now();
		logger.info("Updating Season with ID: {}", season.id);
		return seasonRepo.save(season);
	}

	// -------------------- Episode --------------------

	public Episode getEpisodeByEpisodeDetails(String onId, String onSId, Integer epNo) {
		logger.debug("Fetching Episode by ONID: {}, OnSId: {}, EpNo: {}", onId, onSId, epNo);
		return episodeRepo.findByOnIdAndOnSIdAndEpNo(onId, onSId, epNo).orElse(null);
	}

	public Episode createEpisode(Episode episode) {
		logger.info("Creating new Episode for OnSId: {}", episode.onSId);
		return episodeRepo.save(episode);
	}

	public Episode updateEpisode(Episode episode) {
		if (episode == null || episode.id == null || episode.onId == null || episode.onId.isBlank()
				|| episode.onSId == null || episode.onSId.isBlank()) {
			logger.warn("Update Episode failed: Invalid input.");
			return null;
		}
		episode.lastUpdated = LocalDateTime.now();
		logger.info("Updating Episode with ID: {}", episode.id);
		return episodeRepo.save(episode);
	}

	public Episode getEpisodeById(String id) {
		logger.debug("Fetching Episode by ID: {}", id);
		return episodeRepo.findById(id).orElse(null);
	}

	// -------------------- External ID Lookups --------------------

	public Root getByContentTypeAndExIdImdbId(Integer contentType, String imdbId) {
		return rootRepo.findByContentTypeAndExternalIdsImdbId(contentType, imdbId);
	}

	public Root getByContentTypeAndExIdTmdbId(Integer contentType, String tmdbId) {
		return rootRepo.findByContentTypeAndExternalIdsTmdbId(contentType, tmdbId);
	}

	public Root getByContentTypeAndExIdTvdbId(Integer contentType, String tvdbId) {
		return rootRepo.findByContentTypeAndExternalIdsTvdbId(contentType, tvdbId);
	}

	public Root getByContentTypeAndExIdJwdbId(Integer contentType, String jwdbId) {
		return rootRepo.findByContentTypeAndExternalIdsJwdbId(contentType, jwdbId);
	}

	public Root getByContentTypeAndExIdProviderId(Integer contentType, List<String> providerId) {
		return rootRepo.findByContentTypeAndExternalIdsProviderIdsIdIn(contentType, providerId);
	}

	// Add real implementations to these stubs
	public Season getBySeasonExIdImdbId(String imdbId) {
		return seasonRepo.findByExternalIdsImdbId(imdbId);
	}

	public Season getBySeasonExIdTmdbId(String tmdbId) {
		return seasonRepo.findByExternalIdsTmdbId(tmdbId);
	}

	public Season getBySeasonExIdTvdbId(String tvdbId) {
		return seasonRepo.findByExternalIdsTvdbId(tvdbId);
	}

	public Season getBySeasonExIdJwdbId(String jwdbId) {
		return seasonRepo.findByExternalIdsJwdbId(jwdbId);
	}

	public Season getBySeasonExIdProviderId(List<String> ids) {
		return seasonRepo.findByExternalIdsProviderIdsIdIn(ids);
	}

	public Episode getByEpisodeExIdImdbId(String imdbId) {
		return episodeRepo.findByExternalIdsImdbId(imdbId);
	}

	public Episode getByEpisodeExIdTmdbId(String tmdbId) {
		return episodeRepo.findByExternalIdsTmdbId(tmdbId);
	}

	public Episode getByEpisodeExIdTvdbId(String tvdbId) {
		return episodeRepo.findByExternalIdsTvdbId(tvdbId);
	}

	public Episode getByEpisodeExIdJwdbId(String jwdbId) {
		return episodeRepo.findByExternalIdsJwdbId(jwdbId);
	}

	public Episode getByEpisodeExIdProviderId(List<String> ids) {
		return episodeRepo.findByExternalIdsProviderIdsIdIn(ids);
	}

	// -------------------- Pagination Helpers --------------------
	public List<Integer> getDistinctContentType(Optional<String> from, Optional<String> to) {
		try {
			logger.debug("Fetching distinct content types");
			LocalDateTime startDate = from.map(d -> parseDateString(d, true)).orElse(null);
			LocalDateTime endDate = to.map(d -> parseDateString(d, false)).orElse(null);

			if (startDate != null && endDate != null) {
				return rootRepo.findDistinctContentTypeBetween(startDate, endDate);
			} else if (startDate != null) {
				return rootRepo.findDistinctContentTypeAfter(startDate);
			} else if (endDate != null) {
				return rootRepo.findDistinctContentTypeBefore(endDate);
			}
			return rootRepo.findDistinctContentType();
		} catch (Exception e) {
			logger.error("Error while fetching distinct content types", e);
			throw new RuntimeException("Failed to fetch content types", e);
		}
	}

	public PageVO<Root> getDataPageableByContentType(Integer contentType, Integer pageNo, Integer pageSize,
			Optional<String> from, Optional<String> to) {
		try {
			logger.debug("Fetching root data for contentType: {}, page: {}, size: {}", contentType, pageNo, pageSize);
			Sort sort = Sort.by(Sort.Direction.DESC, "onId");
			Pageable pageable = PageRequest.of(pageNo - 1, pageSize, sort);
			LocalDateTime startDate = from.map(d -> parseDateString(d, true)).orElse(null);
			LocalDateTime endDate = to.map(d -> parseDateString(d, false)).orElse(null);

			Page<Root> page;
			if (startDate != null && endDate != null) {
				page = rootRepo.findByContentTypeAndLastUpdatedBetween(contentType, startDate, endDate, pageable);
			} else if (startDate != null) {
				page = rootRepo.findByContentTypeAndLastUpdatedAfter(contentType, startDate, pageable);
			} else if (endDate != null) {
				page = rootRepo.findByContentTypeAndLastUpdatedBefore(contentType, endDate, pageable);
			} else {
				page = rootRepo.findByContentType(contentType, pageable);
			}

			return convertToPageVO(page);
		} catch (Exception e) {
			logger.error("Error while fetching root data for contentType: {}", contentType, e);
			throw new RuntimeException("Failed to fetch root data", e);
		}
	}

	public PageVO<Season> getSeasonPageableByOnId(String onId, Integer pageNo, Integer pageSize, Optional<String> from,
			Optional<String> to) {
		try {
			logger.debug("Fetching seasons for onId: {}, page: {}, size: {}", onId, pageNo, pageSize);
//			Sort sort = Sort.by(Sort.Direction.DESC, "seasonNo", "lastUpdated");

			Pageable pageable = PageRequest.of(pageNo - 1, pageSize);
			LocalDateTime startDate = from.map(d -> parseDateString(d, true)).orElse(null);
			LocalDateTime endDate = to.map(d -> parseDateString(d, false)).orElse(null);

			Page<Season> page;
			if (startDate != null && endDate != null) {
				page = seasonRepo.findByOnIdAndLastUpdatedBetween(onId, startDate, endDate, pageable);
			} else if (startDate != null) {
				page = seasonRepo.findByOnIdAndLastUpdatedAfter(onId, startDate, pageable);
			} else if (endDate != null) {
				page = seasonRepo.findByOnIdAndLastUpdatedBefore(onId, endDate, pageable);
			} else {
				page = seasonRepo.findByOnId(onId, pageable);
			}

			return convertToPageVO(page);
		} catch (Exception e) {
			logger.error("Error while fetching seasons for onId: {}", onId, e);
			throw new RuntimeException("Failed to fetch seasons", e);
		}
	}

	public PageVO<Episode> getEpisodePageableByOnSId(String onSId, Integer pageNo, Integer pageSize,
			Optional<String> from, Optional<String> to) {
		try {
			logger.debug("Fetching episodes for onSId: {}, page: {}, size: {}", onSId, pageNo, pageSize);
			Sort sort = Sort.by(Sort.Direction.DESC, "epNo", "lastUpdated");
			Pageable pageable = PageRequest.of(pageNo - 1, pageSize, sort);
			LocalDateTime startDate = from.map(d -> parseDateString(d, true)).orElse(null);
			LocalDateTime endDate = to.map(d -> parseDateString(d, false)).orElse(null);

			Page<Episode> page;
			if (startDate != null && endDate != null) {
				page = episodeRepo.findByOnSIdAndLastUpdatedBetween(onSId, startDate, endDate, pageable);
			} else if (startDate != null) {
				page = episodeRepo.findByOnSIdAndLastUpdatedAfter(onSId, startDate, pageable);
			} else if (endDate != null) {
				page = episodeRepo.findByOnSIdAndLastUpdatedBefore(onSId, endDate, pageable);
			} else {
				page = episodeRepo.findByOnSId(onSId, pageable);
			}

			return convertToPageVO(page);
		} catch (Exception e) {
			logger.error("Error while fetching episodes for onSId: {}", onSId, e);
			throw new RuntimeException("Failed to fetch episodes", e);
		}
	}
	// -------------------- Date Utilities --------------------

	private LocalDateTime parseDateString(String dateString, Boolean type) {
		if (dateString == null || dateString.isEmpty()) {
			throw new IllegalArgumentException("Date string cannot be null or empty");
		}
		for (String format : SUPPORTED_DATE_FORMATS) {
			try {
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
				if (isDateFormatWithoutTime(format)) {
					LocalDate date = LocalDate.parse(dateString, formatter);
					return type ? date.atStartOfDay() : date.atTime(LocalTime.MAX);
				}
				return LocalDateTime.parse(dateString, formatter);
			} catch (DateTimeParseException ignored) {
			}
		}
		throw new IllegalArgumentException("Unsupported date format: " + dateString);
	}

	private boolean isDateFormatWithoutTime(String format) {
		return List.of("yyyy-MM-dd", "dd-MM-yyyy", "MM/dd/yyyy", "yyyyMMdd").contains(format);
	}

	private <T> PageVO<T> convertToPageVO(Page<T> page) {
		Metadata metadata = new Metadata(page.getSize(), null, null);
		UtilMapper.setMetadata(metadata, page);
		PageVO<T> pageVO = new PageVO<>(metadata);
		pageVO.setData(page.getContent());
		return pageVO;
	}

	public PageVO<Season> getSeasonPageable(Integer pageNo, Integer pageSize, Optional<String> from,
			Optional<String> to) {
		try {
			logger.debug("Fetching seasons page: {}, size: {}", pageNo, pageSize);
//			Sort sort = Sort.by(Sort.Direction.DESC, "seasonNo", "lastUpdated");

			Pageable pageable = PageRequest.of(pageNo - 1, pageSize);
			LocalDateTime startDate = from.map(d -> parseDateString(d, true)).orElse(null);
			LocalDateTime endDate = to.map(d -> parseDateString(d, false)).orElse(null);

			Page<Season> page;
			if (startDate != null && endDate != null) {
				page = seasonRepo.findByLastUpdatedBetween(startDate, endDate, pageable);
			} else if (startDate != null) {
				page = seasonRepo.findByLastUpdatedAfter(startDate, pageable);
			} else if (endDate != null) {
				page = seasonRepo.findByLastUpdatedBefore(endDate, pageable);
			} else {
				page = seasonRepo.findAll(pageable);
			}

			return convertToPageVO(page);
		} catch (Exception e) {
			throw new RuntimeException("Failed to fetch seasons", e);
		}
	}

	public PageVO<Episode> getEpisodePageable(Integer pageNo, Integer pageSize, Optional<String> from,
			Optional<String> to) {
		try {
			logger.debug("Fetching episodes page: {}, size: {}", pageNo, pageSize);
			Sort sort = Sort.by(Sort.Direction.DESC, "epNo", "lastUpdated");
			Pageable pageable = PageRequest.of(pageNo - 1, pageSize, sort);
			LocalDateTime startDate = from.map(d -> parseDateString(d, true)).orElse(null);
			LocalDateTime endDate = to.map(d -> parseDateString(d, false)).orElse(null);

			Page<Episode> page;
			if (startDate != null && endDate != null) {
				page = episodeRepo.findByLastUpdatedBetween(startDate, endDate, pageable);
			} else if (startDate != null) {
				page = episodeRepo.findByLastUpdatedAfter(startDate, pageable);
			} else if (endDate != null) {
				page = episodeRepo.findByLastUpdatedBefore(endDate, pageable);
			} else {
				page = episodeRepo.findAllEpisode(pageable);
			}

			return convertToPageVO(page);
		} catch (Exception e) {
			throw new RuntimeException("Failed to fetch episodes", e);
		}
	}
}
