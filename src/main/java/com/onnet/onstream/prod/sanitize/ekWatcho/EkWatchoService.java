package com.onnet.onstream.prod.sanitize.ekWatcho;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onnet.onstream.prod.fetch.model.ContentDetails;
import com.onnet.onstream.prod.fetch.model.EkWatchoProdContents;
import com.onnet.onstream.prod.fetch.service.EkWatchoProdContentsService;
import com.onnet.onstream.prod.sanitize.model.Root;
import com.onnet.onstream.prod.sanitize.model.Season;
import com.onnet.onstream.util.model.PageVO;

@Service
public class EkWatchoService {

	@Value("${ekWatcho.provider}")
	private String providerId;

	@Value("${catalog.size:200}")
	private int pageSize;

	@Value("${catalog.esize:200}")
	private int pageESize;

	private static final Logger logger = LoggerFactory.getLogger(EkWatchoService.class);

	private final EkWatchoSanitize contentSanitize;

	private final EkWatchoProdContentsService ekWatchoProdContentsService;

	private final ObjectMapper mapper = new ObjectMapper();

	private static final String SOURCE = "EKWATCHO";

	private final List<String> orderedTypes = List.of("movie", "series", "season", "episode", "video", "channel");

	private final Map<String, List<String>> contentTypeMap = Map.of("Show", List.of("series"), "Movie",
			List.of("movie"), "Season", List.of("season"), "Episode", List.of("episode"), "Video", List.of("video"),
			"Channel", List.of("channel"));

	public EkWatchoService(EkWatchoSanitize contentSanitize, EkWatchoProdContentsService ekWatchoProdContentsService) {
		this.ekWatchoProdContentsService = ekWatchoProdContentsService;
		this.contentSanitize = contentSanitize;
	}

	public void sanitizeCatalog() {
		try {
			List<String> types = ekWatchoProdContentsService.getContentTypeList();

			if (types != null && !types.isEmpty()) {
				orderedTypes.stream().filter(types::contains).forEach(this::sanitizeRootData);
			} else {
				logger.warn("No content types found from EkWatchoService");
			}
		} catch (Exception e) {
			logger.error("Failed to fetch content types: ", e);
		}
	}

	public void sanitizeUpdatedCatalog(String from, String to) {
		try {
			List<String> types = ekWatchoProdContentsService.getContentTypeList();

			if (types != null && !types.isEmpty()) {
				orderedTypes.stream().filter(types::contains).forEach(type -> sanitizeRootData(type, from, to));
			} else {
				logger.warn("No content types found from EkWatchoService");
			}
		} catch (Exception e) {
			logger.error("Failed to fetch content types: ", e);
		}
	}

	private void sanitizeRootData(String contentType) {
		switch (contentType) {
		case "series" -> sanitizeData(contentType, "", "", this::sanitizeNewShow);
		case "movie" -> sanitizeData(contentType, "", "", this::sanitizeNewMovie);
//		case "video" -> sanitizeData(contentType, Optional.empty(), Optional.empty(), this::sanitizeNewVideo);
//		case "channel" -> sanitizeData(contentType, Optional.empty(), Optional.empty(), this::sanitizeNewChannel);
		default -> logger.warn("Unsupported content type: {}", contentType);
		}
	}

	private void sanitizeRootData(String contentType, String from, String to) {
		switch (contentType) {
		case "series" -> sanitizeData(contentType, from, to, this::sanitizeShow);
		case "movie" -> sanitizeData(contentType, from, to, this::sanitizeMovie);
		case "season", "episode" -> sanitizeData(contentType, from, to, this::sanitizeEpisode);
		case "video" -> sanitizeData(contentType, from, to, this::sanitizeVideo);
		case "channel" -> sanitizeData(contentType, from, to, this::sanitizeChannel);
		default -> logger.warn("Unsupported content type: {}", contentType);
		}
	}

	private void sanitizeData(String type, String from, String to,
			Consumer<ContentDetails<EkWatchoProdContents>> processor) {
		int pageNo = 1;
		boolean hasNext = false;
		do {
			PageVO<ContentDetails<EkWatchoProdContents>> data = ekWatchoProdContentsService
					.getUpdatedCatalogListDetailByTypePageable(type, from, to, pageNo, pageSize, "updatedDate");
			try {
				if (data != null && data.getData() != null && data.getData().isEmpty()) {

					data.getData().parallelStream().forEach(item -> {
						try {
							processor.accept(item);
						} catch (Exception e) {
							logger.error("Error processing item in {}: {}", type, e.getMessage(), e);
						}
					});

					hasNext = pageNo < data.getMetadata().getTotalPageCount();
					pageNo++;
				} else {
					logger.warn("No data for {} on page {}", type, pageNo);
					hasNext = false;
				}
			} catch (Exception e) {
				logger.error("Error fetching {} data on page {}: {}", type, pageNo, e.getMessage(), e);
				hasNext = false;
			}
		} while (hasNext);
	}

	private Root sanitizeNewMovie(ContentDetails<EkWatchoProdContents> data) {
		return sanitizeNewRoot(data, 0, "Movie");
	}

	private Root sanitizeNewShow(ContentDetails<EkWatchoProdContents> data) {
		Root root = sanitizeNewRoot(data, 1, "Show");
		if (root != null) {
			String showId = data.content.getId();
			List<EkWatchoProdContents> seasons = data.getSeasons();
			if (seasons != null && !seasons.isEmpty()) {
				for (EkWatchoProdContents season : seasons) {
					updateSeason(season, root, showId);
				}
			}
		}
		return root;
	}

	private void updateSeason(EkWatchoProdContents seasonData, Root rootData, String showId) {
		JsonNode contentObject = mapper.valueToTree(seasonData.getContentObject());
		String seasonId = seasonData.getId();
		Date updateDate = seasonData.getUpdatedDate();

		Season season = contentSanitize.ekWatchoToSeason(contentObject, updateDate, seasonId, rootData, providerId,
				SOURCE);
		if (season != null) {
			int pageNo = 1;
			boolean hasNext;
			do {
				JsonNode data = getEpisodeList(showId, seasonId, pageNo);
				hasNext = data != null && data.size() == pageSize;
				if (data != null)
					for (JsonNode content : data) {
						JsonNode eContentObject = content.path("contentObject");
						String episodeId = content.path("id").asText("");
						String eUpdateDate = content.path("updatedDate").asText("");
						contentSanitize.ekWatchoToEpisode(eContentObject, eUpdateDate, episodeId, season, providerId,
								SOURCE);
					}
				pageNo++;
			} while (hasNext);
		}
	}

	private void updateSeasonByEpisode(ContentDetails<EkWatchoProdContents> content, Root rootData, Boolean isSeason) {
		Map<Integer, Season> seasons = new HashMap<>();
		String showId = content;
		int pageNo = 1;
		boolean hasNext;

		do {
			JsonNode data = getEpisodeList(showId, null, pageNo);
			hasNext = data != null && data.size() == pageSize;

			if (data != null) {
				for (JsonNode episode : data) {
					JsonNode contentObject = episode.path("contentObject");
					int seasonNo = contentObject.path("season_details").path(0).path("index").asInt(0);
					if (seasonNo == 0)
						continue;
					Season season = seasons.get(seasonNo);
					if (season == null) {
						String seasonId = "Season" + seasonNo + showId;
						String updateDate = episode.path("updatedDate").asText("");

						season = contentSanitize.ekWatchoToSeason(contentObject, updateDate, seasonId, rootData,
								providerId, SOURCE);
						if (season != null) {
							seasons.put(season.seasonNo, season);
						} else {
							continue;
						}
					}

					String episodeId = episode.path("id").asText("");
					String updateDate = episode.path("updatedDate").asText("");

					contentSanitize.ekWatchoToEpisode(contentObject, updateDate, episodeId, season, providerId, SOURCE);
				}
			}

			pageNo++;
		} while (hasNext);
	}

	private JsonNode getEpisodeList(String showId, String seasonId, int pageNo) {
		String seasonParam = seasonId != null ? "&seasonId=" + seasonId : "";
		String url = String.format("%s%sepisodeList?showId=%s%s&pageSize=%d&pageNo=%d", prefix, catalogApi, showId,
				seasonParam, pageESize, pageNo);
		try {
			ResponseEntity<Object> response = restTemplate.exchange(url, HttpMethod.GET, createJsonRequest(),
					Object.class);
			if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
				return mapper.valueToTree(response.getBody()).path("data");
			}
		} catch (Exception e) {
			logger.error("Failed to fetch episodes for showId={} on page {}: {}", showId, pageNo, e.getMessage(), e);
		}
		return null;
	}

	private Root sanitizeNewChannel(ContentDetails<EkWatchoProdContents> data) {
		return sanitizeNewRoot(data, 2, "Channel");
	}

	private Root sanitizeNewVideo(ContentDetails<EkWatchoProdContents> data) {
		return sanitizeNewRoot(data, 3, "Video");
	}

	private Root sanitizeNewRoot(ContentDetails<EkWatchoProdContents> data, int type, String label) {
		EkWatchoProdContents contentData = data.getContent();
		if (contentData == null)
			return null;

		JsonNode contentObject = mapper.valueToTree(contentData.getContentObject());
		String contentType = contentObject.path("content_type").asText("");

		if (!validateContentType(contentType, label)) {
			logger.error("Content type mismatch: {} is not valid for {}", contentType, label);
			return null;
		}

		Date updateDate = contentData.getUpdatedDate();
		String contentId = contentObject.path("id").asText("");
		return contentSanitize.ekWatchoToRoot(contentObject, updateDate, contentId, type, label, providerId, SOURCE);
	}

	private Root sanitizeMovie(ContentDetails<EkWatchoProdContents> data) {
		return sanitizeRoot(data, 0, "Movie");
	}

	private Root sanitizeShow(ContentDetails<EkWatchoProdContents> data) {
		return sanitizeRoot(data, 1, "Show");
	}

	private Root sanitizeChannel(ContentDetails<EkWatchoProdContents> data) {
		return sanitizeRoot(data, 2, "Channel");
	}

	private Root sanitizeVideo(ContentDetails<EkWatchoProdContents> data) {
		return sanitizeRoot(data, 3, "Video");
	}

	private Root sanitizeRoot(ContentDetails<EkWatchoProdContents> data, int type, String label) {
		EkWatchoProdContents contentData = data.getContent();
		if (contentData == null)
			return null;

		JsonNode contentObject = mapper.valueToTree(contentData.getContentObject());
		String contentType = contentObject.path("asset_type").asInt() + "-"
				+ contentObject.path("asset_subtype").asText("");
		if (!validateContentType(contentType, label)) {
			logger.error("Invalid content type {} for {}", contentType, label);
			return null;
		}

		Date updateDate = contentData.getUpdatedDate();
		String contentId = contentObject.path("id").asText("");
		return contentSanitize.ekWatchoToRoot(contentObject, updateDate, contentId, type, label, providerId, SOURCE);
	}

	private boolean validateContentType(String type, String label) {
		return contentTypeMap.getOrDefault(label, List.of()).contains(type);
	}

	private void sanitizeEpisode(ContentDetails<EkWatchoProdContents> data) {
		Season season = sanitizeSeason(data);
		if (season == null) {
			logger.error("Unable to sanitize episode, season is null");
			return;
		}
		JsonNode episodeData = data.path("episode");
		if (episodeData.isMissingNode())
			return;

		String episodeId = episodeData.path("id").asText("");
		JsonNode contentObject = episodeData.path("contentObject");
		String updateDate = episodeData.path("updatedDate").asText("");
		String contentType = contentObject.path("asset_type").asInt() + "-"
				+ contentObject.path("asset_subtype").asText("");

		if (!validateContentType(contentType, "Episode")) {
			logger.error("Invalid content type {} for Episode", contentType);
			return;
		}

		contentSanitize.ekWatchoToEpisode(contentObject, updateDate, episodeId, season, providerId, SOURCE);
	}

	private Season sanitizeSeason(JsonNode data) {
		JsonNode rootData = data.path("content");

		Root root = sanitizeShow(data);
		if (root == null) {
			logger.error("Unable to sanitize Season, root is null");
			return null;
		}
		JsonNode seasonNode = data.path("season");
		JsonNode episodeNode = data.path("episode");

		JsonNode targetNode = !seasonNode.isMissingNode() ? seasonNode : episodeNode;
		Boolean isEpisode = !seasonNode.isMissingNode() ? false : true;

		if (targetNode.isMissingNode())
			return null;

		JsonNode contentObject = targetNode.path("contentObject");
		if (contentObject.isMissingNode())
			return null;

		String updateDate = targetNode.path("updatedDate").asText("");
		String contentId = contentObject.path("id").asText("");
		String contentType = contentObject.path("asset_type").asInt() + "-"
				+ contentObject.path("asset_subtype").asText("");

		int seasonNo = isEpisode ? getSeasonNo(contentObject.path("season_details"))
				: getSeasonNo(root.title, contentObject.path("episode_number").asInt(0));

		if (isEpisode) {
			contentId = "Season" + seasonNo + rootData.path("id").asText("");
		}

		if (!validateContentType(contentType, "Season")) {
			logger.error("Invalid content type {} for Season", contentType);
			return null;
		}

		return contentSanitize.ekWatchoToSeason(contentObject, updateDate, contentId, root, providerId, SOURCE);
	}

	private int getSeasonNo(JsonNode seasonData) {
		if (seasonData == null || seasonData.isEmpty()) {
			return 0;
		}
		int seasonNo = seasonData.path(0).path("orderid").asInt(0);
		String seasonTitle = seasonData.path(0).path("original_title").asText("");
		return getSeasonNo(seasonTitle, seasonNo);
	}

	private Integer getSeasonNo(String title, int asInt) {
		Matcher matcher = Pattern.compile("(?i)season\\s+(\\d+)").matcher(title);

		if (matcher.find()) {
			return Integer.parseInt(matcher.group(1));
		}

		return asInt;
	}

	private String buildDateQuery(Optional<String> from, Optional<String> to) {
		StringBuilder query = new StringBuilder();
		from.ifPresent(f -> query.append("&from=").append(f));
		to.ifPresent(t -> query.append("&to=").append(t));
		return query.toString();
	}

	private HttpEntity<String> createJsonRequest() {
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		return new HttpEntity<>(headers);
	}
}
