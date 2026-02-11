package com.onnet.onstream.prod.fetch.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onnet.onstream.prod.fetch.model.ContentDetails;
import com.onnet.onstream.prod.fetch.model.EkWatchoProdContents;
import com.onnet.onstream.prod.fetch.repo.EkWatcho.EkWatchoProdContentsRepository;
import com.onnet.onstream.util.helpers.UtilMapper;
import com.onnet.onstream.util.model.Metadata;
import com.onnet.onstream.util.model.PageVO;

@Service
public class EkWatchoProdContentsService {
	private static final Logger logger = LoggerFactory.getLogger(EkWatchoProdContentsService.class);
	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
	ObjectMapper mapper = new ObjectMapper();

	@Autowired
	private EkWatchoProdContentsRepository contentsRepository;

	public EkWatchoProdContents createContents(EkWatchoProdContents contents) {
		logger.debug("EkWatcho Contents Service - createContents()");
		try {
			contents.setUpdatedDate(new Date());
			contents.setCreatedDate(new Date());
			return contentsRepository.save(contents);
		} catch (Exception e) {
			logger.error("EkWatcho Contents Service - createContents : {}", e.getLocalizedMessage());
			return null;
		}
	}

	public EkWatchoProdContents updateContents(EkWatchoProdContents contents) {
		try {
			logger.info("EkWatcho Contents Service - updateContents : {}", contents.getId());
			contents.setUpdatedDate(new Date());
			return contentsRepository.save(contents);
		} catch (Exception e) {
			logger.error("EkWatcho Contents Service - updateContents {} : {}", contents.getId(),
					e.getLocalizedMessage());
			return null;
		}
	}

	public EkWatchoProdContents deleteContents(String id) {
		try {
			logger.info("EkWatcho Contents Service - deleteContents :{}", id);
			Optional<EkWatchoProdContents> data = contentsRepository.findById(id);
			data.get().setIsDeleteFlag(true);
			return updateContents(data.get());
		} catch (Exception e) {
			logger.error("EkWatcho Contents Service - deleteContents {} : {}", id, e.getLocalizedMessage());
			return null;
		}
	}

	public EkWatchoProdContents getContentById(String contentId) {
		logger.info("EkWatcho Contents Service - getContentById : {}", contentId);
		try {
			Optional<EkWatchoProdContents> data = contentsRepository.findById(contentId);
			return data.orElse(null);
		} catch (Exception e) {
			logger.error("EkWatcho Contents Service - findById {} : {}", contentId, e.getLocalizedMessage());
			return null;
		}
	}

	public List<String> getContentTypeList() {
		logger.info("EkWatcho Contents Service - typeList");

		try {
			return contentsRepository.getDistinctContentObject();
		} catch (Exception e) {
			logger.error("EkWatcho Contents Service - typeList : {}", e.getLocalizedMessage());
			return new ArrayList<>();
		}
	}

	public List<String> getUpdatedCatalogListIdByType(String type, Optional<String> from, Optional<String> to) {
		try {
			Date[] dateRange = parseDateRange(from, to);
			return contentsRepository.getUpdatedDistinctIdByContentObject(type, dateRange[0], dateRange[1]);
		} catch (Exception e) {
			logger.error("EkWatcho Contents Service - getUpdatedCatalogListIdByType : {}", e.getLocalizedMessage());
			return null;
		}
	}

	public PageVO<EkWatchoProdContents> getUpdatedCatalogSeasonPageable(String id, int pageNo, int pageSize,
			String from, String to, String sortBy) {
		try {
			Date[] dateRange = parseDateRange(Optional.ofNullable(from), Optional.ofNullable(to));
			Pageable pageable = PageRequest.of(pageNo - 1, pageSize, Sort.by(Sort.Direction.DESC, sortBy));
			Page<EkWatchoProdContents> page = contentsRepository.getUpdatedSeasonByIdPageable(id, dateRange[0],
					dateRange[1], pageable);
			Metadata metadata = new Metadata(pageSize, sortBy, "DESC", id);
			UtilMapper.setMetadata(metadata, page);
			PageVO<EkWatchoProdContents> pageVO = new PageVO<>(metadata);
			pageVO.setData(page.getContent());
			return pageVO;
		} catch (Exception e) {
			logger.error("EkWatcho Contents Service - getUpdatedCatalogSeasonPageable : {}", e.getLocalizedMessage());
			return null;
		}
	}

	public PageVO<EkWatchoProdContents> getUpdatedCatalogEpisodePageable(String id, int pageNo, int pageSize,
			String from, String to, String sortBy) {
		try {
			Date[] dateRange = parseDateRange(Optional.ofNullable(from), Optional.ofNullable(to));
			Pageable pageable = PageRequest.of(pageNo - 1, pageSize, Sort.by(Sort.Direction.DESC, sortBy));
			Page<EkWatchoProdContents> page = contentsRepository.getUpdatedEpisodeByIdPageable(id, dateRange[0],
					dateRange[1], pageable);
			Metadata metadata = new Metadata(pageSize, sortBy, "DESC", id);
			UtilMapper.setMetadata(metadata, page);
			PageVO<EkWatchoProdContents> pageVO = new PageVO<>(metadata);
			pageVO.setData(page.getContent());
			return pageVO;
		} catch (Exception e) {
			logger.error("EkWatcho Contents Service - getUpdatedCatalogEpisodePageable : {}", e.getLocalizedMessage());
			return null;
		}
	}

	public PageVO<EkWatchoProdContents> getUpdatedCatalogListByTypePageable(String type, String from, String to,
			int pageNo, int pageSize, String sortBy) {
		try {
			Date[] dateRange = parseDateRange(Optional.ofNullable(from), Optional.ofNullable(to));
			Pageable pageable = PageRequest.of(pageNo - 1, pageSize, Sort.by(Sort.Direction.DESC, sortBy));
			Page<EkWatchoProdContents> page = contentsRepository.getUpdatedCatalogListPageable(type, dateRange[0],
					dateRange[1], pageable);
			Metadata metadata = new Metadata(pageSize, sortBy, "DESC", type);
			UtilMapper.setMetadata(metadata, page);
			PageVO<EkWatchoProdContents> pageVO = new PageVO<>(metadata);
			pageVO.setData(page.getContent());
			return pageVO;
		} catch (Exception e) {
			logger.error("EkWatcho Contents Service - getUpdatedCatalogListByTypePageable : {}",
					e.getLocalizedMessage());
			return null;
		}
	}

	public PageVO<ContentDetails<EkWatchoProdContents>> getUpdatedCatalogListDetailByTypePageable(String type,
			String from, String to, int pageNo, int pageSize, String sortBy) {
		try {
			Date[] dateRange = parseDateRange(Optional.ofNullable(from), Optional.ofNullable(to));
			Pageable pageable = PageRequest.of(pageNo - 1, pageSize, Sort.by(Sort.Direction.DESC, sortBy));
			Page<EkWatchoProdContents> page = contentsRepository.getUpdatedCatalogListPageable(type, dateRange[0],
					dateRange[1], pageable);

			Metadata metadata = new Metadata(pageSize, sortBy, "DESC", type);
			List<ContentDetails<EkWatchoProdContents>> contentDetailsList = page.getContent().parallelStream()
					.map(content -> {
						return switch (type) {
						case "series" -> contentData(content);
						case "movie" -> contentData(content);
						case "channel" -> contentData(content);
						case "video" -> contentData(content);
						case "season" -> contentSeasonData(content);
						case "episode" -> contentEpisodeData(content);
						default -> null;
						};
					}).filter(Objects::nonNull).collect(Collectors.toList());

			UtilMapper.setMetadata(metadata, page);

			PageVO<ContentDetails<EkWatchoProdContents>> pageVO = new PageVO<>(metadata);
			pageVO.setData(contentDetailsList);

			return pageVO;
		} catch (Exception e) {
			logger.error("EkWatcho Contents Service - getUpdatedCatalogListByTypePageable : {}",
					e.getLocalizedMessage());
			return null;
		}
	}

	private ContentDetails<EkWatchoProdContents> contentEpisodeData(EkWatchoProdContents content) {

		ContentDetails<EkWatchoProdContents> contentDetail = new ContentDetails<EkWatchoProdContents>();
		contentDetail.episode = content;
		JsonNode responseBody = mapper.valueToTree(content.getContentObject());
		contentDetail.season = getContentById(responseBody.path("parent_content_id").asText(""));
		if (contentDetail.season == null) {
			return contentDetail;
		}
		JsonNode seasonBody = mapper.valueToTree(contentDetail.season.getContentObject());
		contentDetail.content = getContentById(seasonBody.path("parent_content_id").asText(""));
		return contentDetail;
	}

	private ContentDetails<EkWatchoProdContents> contentSeasonData(EkWatchoProdContents content) {

		ContentDetails<EkWatchoProdContents> contentDetail = new ContentDetails<EkWatchoProdContents>();
		JsonNode responseBody = mapper.valueToTree(content.getContentObject());
		contentDetail.content = getContentById(responseBody.path("parent_content_id").asText(""));
		contentDetail.season = content;
		return contentDetail;
	}

	private ContentDetails<EkWatchoProdContents> contentData(EkWatchoProdContents content) {

		ContentDetails<EkWatchoProdContents> contentDetail = new ContentDetails<EkWatchoProdContents>();
		contentDetail.content = content;
		contentDetail.seasons = getSeasonList(content.getId());
		return contentDetail;
	}

	private List<EkWatchoProdContents> getSeasonList(String id) {
		return contentsRepository.getSeasonList(id);
	}

	private Date[] parseDateRange(Optional<String> from, Optional<String> to) {
		Date start = from.map(this::stringToDate).map(date -> toDate(date.atStartOfDay())).orElse(null);
		Date end = to.map(this::stringToDate).map(date -> toDate(date.atTime(LocalTime.MAX))).orElse(null);
		return new Date[] { start, end };
	}

	public LocalDate stringToDate(String dateString) {
		if (dateString == null || dateString.isEmpty())
			return null;
		try {
			return LocalDate.parse(dateString, DATE_FORMATTER);
		} catch (DateTimeParseException e) {
			logger.error("Error parsing date: {}", dateString, e);
			return null;
		}
	}

	private Date toDate(LocalDateTime localDateTime) {
		return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
	}

	public PageVO<EkWatchoProdContents> getUpdatedCatalogEpisodePageable(String showId, Optional<String> seasonId,
			String from, String to, int pageNo, int pageSize, String sortBy) {

		try {
			int safePageNo = Math.max(pageNo, 1);
			Date[] dateRange = parseDateRange(Optional.ofNullable(from), Optional.ofNullable(to));

			Sort sort = Sort.by(Sort.Direction.DESC, sortBy);
			Pageable pageable = PageRequest.of(safePageNo - 1, pageSize, sort);
			Page<EkWatchoProdContents> page = contentsRepository.getUpdatedEpisodeByIdPageable(showId,
					seasonId.orElse(null), dateRange[0], dateRange[1], pageable);
			String filterKey = showId + (seasonId.orElse(""));
			Metadata metadata = new Metadata(pageSize, sortBy, sort.getOrderFor(sortBy).getDirection().name(),
					filterKey);
			UtilMapper.setMetadata(metadata, page);
			PageVO<EkWatchoProdContents> pageVO = new PageVO<>(metadata);
			pageVO.setData(page.getContent());

			return pageVO;

		} catch (Exception e) {
			logger.error("EkWatcho Contents Service - getUpdatedCatalogEpisodePageable failed: {}", e.getMessage(), e);
			Metadata metadata = new Metadata(pageSize, sortBy, "DESC", showId + seasonId.orElse(""));
			PageVO<EkWatchoProdContents> emptyVO = new PageVO<>(metadata);
			emptyVO.setData(Collections.emptyList());
			return emptyVO;
		}
	}

}
