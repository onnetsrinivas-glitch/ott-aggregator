package com.onnet.onstream.prod.fetch.controller;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import java.util.zip.GZIPInputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onnet.onstream.prod.fetch.model.ContentDetails;
import com.onnet.onstream.prod.fetch.model.EkWatchoProdContents;
import com.onnet.onstream.prod.fetch.service.EkWatchoProdContentsService;
import com.onnet.onstream.util.model.PageVO;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/onstream/EkWatcho/contents")
public class EkWatchoProdContentsController {

	ObjectMapper mapper = new ObjectMapper();

	private Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private EkWatchoProdContentsService contentService;

	@Value("${ekWatcho.api.vendorkey}")
	private String vendorkey;

	@Value("${ekWatcho.api.catalog.prefix}")
	private String apiprefix;

	@Value("${ekWatcho.api.vendorsecret}")
	private String vendorsecret;

	@Value("${updateDateCount:1}")
	Integer updateCount;

	@GetMapping({ "/catalogList/type" })
	public ResponseEntity<List<String>> getAllContentType() {
		return new ResponseEntity<>(contentService.getContentTypeList(), HttpStatus.OK);
	}

	@GetMapping({ "/catalogList" })
	public ResponseEntity<List<String>> getCatalogListIdByType(@RequestParam String type,
			@RequestParam Optional<String> from, @RequestParam Optional<String> to) {
		return new ResponseEntity<>(contentService.getUpdatedCatalogListIdByType(type, from, to), HttpStatus.OK);
	}

	@GetMapping({ "/catalogList/byId" })
	public ResponseEntity<EkWatchoProdContents> getCatalogById(@RequestParam String id) {
		return new ResponseEntity<>(contentService.getContentById(id), HttpStatus.OK);
	}

	@GetMapping({ "/catalogList/season" })
	public ResponseEntity<PageVO<EkWatchoProdContents>> getSeasonCatalogById(@RequestParam String id,
			@RequestParam(defaultValue = "1") int pageNo, @RequestParam(defaultValue = "") String from,
			@RequestParam(defaultValue = "") String to, @RequestParam(defaultValue = "20") int pageSize,
			@RequestParam(defaultValue = "updatedDate") String sortBy) {
		return new ResponseEntity<>(
				contentService.getUpdatedCatalogSeasonPageable(id, pageNo, pageSize, from, to, sortBy), HttpStatus.OK);
	}

	@GetMapping({ "/catalogList/episode" })
	public ResponseEntity<PageVO<EkWatchoProdContents>> getEpisodeCatalogById(@RequestParam String id,

			@RequestParam(defaultValue = "1") int pageNo, @RequestParam(defaultValue = "") String from,
			@RequestParam(defaultValue = "") String to, @RequestParam(defaultValue = "20") int pageSize,
			@RequestParam(defaultValue = "updatedDate") String sortBy) {
		return new ResponseEntity<>(
				contentService.getUpdatedCatalogEpisodePageable(id, pageNo, pageSize, from, to, sortBy), HttpStatus.OK);
	}

	@GetMapping({ "/catalogList/details" })
	public ResponseEntity<PageVO<EkWatchoProdContents>> getUpdatedCatalogListByTypePageable(
			@RequestParam(defaultValue = "1") int pageNo, @RequestParam String type,
			@RequestParam(defaultValue = "") String from, @RequestParam(defaultValue = "") String to,
			@RequestParam(defaultValue = "20") int pageSize,
			@RequestParam(defaultValue = "updatedDate") String sortBy) {
		return new ResponseEntity<>(
				contentService.getUpdatedCatalogListByTypePageable(type, from, to, pageNo, pageSize, sortBy),
				HttpStatus.OK);
	}

	@GetMapping("/catalogList/episodeList")
	public ResponseEntity<PageVO<EkWatchoProdContents>> getEpisodeCatalogById(
			@RequestParam(defaultValue = "1") int pageNo, @RequestParam String showId,
			@RequestParam Optional<String> seasonId, @RequestParam(defaultValue = "") String from,
			@RequestParam(defaultValue = "") String to, @RequestParam(defaultValue = "20") int pageSize,
			@RequestParam(defaultValue = "updatedDate") String sortBy) {
		logger.debug("Fetching Epsiode list by showId: {}, pageNo: {}, pageSize: {}, from: {}, to: {}, sortBy: {}",
				showId, pageNo, pageSize, from, to, sortBy);
		PageVO<EkWatchoProdContents> episodeCatalog = contentService.getUpdatedCatalogEpisodePageable(showId, seasonId,
				from, to, pageNo, pageSize, sortBy);
		if (episodeCatalog == null || episodeCatalog.getData().isEmpty()) {
			logger.warn("No Episode list found for showId: {}", showId);
			return new ResponseEntity<>(HttpStatus.NO_CONTENT);
		}
		logger.info("Successfully fetched Episode list for showId: {}", showId);
		return new ResponseEntity<>(episodeCatalog, HttpStatus.OK);
	}

	@GetMapping({ "/catalogList/allDetails" })
	public ResponseEntity<PageVO<ContentDetails<EkWatchoProdContents>>> getUpdatedCatalogListDetailByTypePageable(
			@RequestParam(defaultValue = "1") int pageNo, @RequestParam String type,
			@RequestParam(defaultValue = "") String from, @RequestParam(defaultValue = "") String to,
			@RequestParam(defaultValue = "20") int pageSize,
			@RequestParam(defaultValue = "updatedDate") String sortBy) {
		return new ResponseEntity<>(
				contentService.getUpdatedCatalogListDetailByTypePageable(type, from, to, pageNo, pageSize, sortBy),
				HttpStatus.OK);

	}

	@GetMapping("/populateCatalog")
	public void populateCatalog() {
		logger.debug("EkWatcho Movies Controller - populateFromCatalog()");
		ArrayList<String> urlList = new ArrayList<>();
		urlList.add(apiprefix + "/service/api/auth/external/catalog?content_type=series&count=");
		urlList.add(apiprefix + "/service/api/auth/external/catalog?content_type=season&count=");
		urlList.add(apiprefix + "/service/api/auth/external/catalog?content_type=episode&count=");
		urlList.add(apiprefix + "/service/api/auth/external/catalog?content_type=channel&count=");
		urlList.add(apiprefix + "/service/api/auth/external/catalog?content_type=movie&count=");
		urlList.add(apiprefix + "/service/api/auth/external/catalog?content_type=video&count=");
		urlList.parallelStream().forEach(urldata -> {
			try {
				getCatalog(urldata);
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}

	@GetMapping("/updateCatalog")
	public void updateCatalog() {
		updateCatalog(updateCount);
	}

	public void updateCatalog(Integer days) {

		logger.debug("Contents Controller - updateCatalog()");

		int daysCount = days + 2;

		for (int minusDays = 0; minusDays < daysCount; minusDays++) {

			LocalDate currentDate = LocalDate.now().minusDays(minusDays);

			LocalDateTime startOfDay = currentDate.atStartOfDay();
			LocalDateTime endOfDay = currentDate.atTime(LocalTime.MAX);
			long startTimeMillis = startOfDay.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
			long endTimeMillis = endOfDay.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();

			logger.debug("Fetching catalog for date: {}", currentDate);

			ArrayList<String> urlList = new ArrayList<>();
			urlList.add(apiprefix + "/service/api/auth/external/catalog?content_type=series" + "&start_time="
					+ startTimeMillis + "&end_time=" + endTimeMillis + "&count=");
			urlList.add(apiprefix + "/service/api/auth/external/catalog?content_type=season" + "&start_time="
					+ startTimeMillis + "&end_time=" + endTimeMillis + "&count=");
			urlList.add(apiprefix + "/service/api/auth/external/catalog?content_type=episode" + "&start_time="
					+ startTimeMillis + "&end_time=" + endTimeMillis + "&count=");
			urlList.add(apiprefix + "/service/api/auth/external/catalog?content_type=channel" + "&start_time="
					+ startTimeMillis + "&end_time=" + endTimeMillis + "&count=");
			urlList.add(apiprefix + "/service/api/auth/external/catalog?content_type=movie" + "&start_time="
					+ startTimeMillis + "&end_time=" + endTimeMillis + "&count=");
			urlList.add(apiprefix + "/service/api/auth/external/catalog?content_type=video" + "&start_time="
					+ startTimeMillis + "&end_time=" + endTimeMillis + "&count=");
			urlList.parallelStream().forEach(urldata -> {
				try {
					getCatalog(urldata);
				} catch (Exception e) {
					e.printStackTrace();
				}
			});
		}
	}

	public void getCatalog(String urldata) throws Exception {

		HttpClient client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();

		boolean message = true;
		int offset = 0;
		int size = 1000;

		while (message) {

			String url = urldata + size + "&offset=" + offset;

			HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).header("api-key", vendorkey)
					.header("api-secret", vendorsecret).header("Accept", "text/plain").header("Accept-Encoding", "gzip")
					.GET().build();

			HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());

			logger.info("Url : {} Status : {}", url, response.statusCode());

			if (response.statusCode() != 200) {
				break;
			}

			try (GZIPInputStream gzip = new GZIPInputStream(response.body())) {

				String json = new String(gzip.readAllBytes(), StandardCharsets.UTF_8);

				JsonNode rootNode = mapper.readTree(json);

				boolean status = rootNode.path("status").asBoolean(false);
				if (!status) {
					logger.warn("API returned status=false. Stopping pagination.");
					break;
				}

				JsonNode responseNode = rootNode.path("response");
				JsonNode dataNode = responseNode.path("response");

				if (dataNode.isMissingNode() || dataNode.isEmpty()) {
					logger.info("No more data found. Ending pagination.");
					break;
				}
				updateContent(dataNode);

				int lastIndex = responseNode.path("last_index").asInt(-1);
				if (lastIndex <= 0) {
					logger.info("Last index reached. Pagination complete.");
					break;
				}

				offset += size;
			} catch (Exception e) {
				logger.error("Error while fetching catalog data. URL: {}", url, e);
				break;
			}
		}
	}

	private void updateContent(JsonNode responseBody) {

		if (responseBody == null || responseBody.isEmpty()) {
			return;
		}
		List<JsonNode> dataObjectList = StreamSupport.stream(responseBody.spliterator(), true)
				.collect(Collectors.toList());
		dataObjectList.parallelStream().forEach(contentObject -> {
			String contentId = contentObject.path("content_id").asText("");
			if (contentId.isEmpty()) {
				return;
			}
			saveData(contentObject, contentId);
		});
	}

	private EkWatchoProdContents saveData(JsonNode dataObject, String contentId) {
		EkWatchoProdContents content = contentService.getContentById(contentId);
		Object convertedData = mapper.convertValue(dataObject, Object.class);
		if (content == null) {
			EkWatchoProdContents newContent = new EkWatchoProdContents();
			newContent.setId(contentId);
			newContent.setIsDeleteFlag(false);
			newContent.setContentObject(convertedData);
			return contentService.createContents(newContent);
		}

		if (!content.getContentObject().equals(convertedData)) {
			content.setContentObject(convertedData);
			return contentService.updateContents(content);
		}

		return null;
	}

}
