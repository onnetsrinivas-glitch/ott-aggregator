package com.onnet.onstream.prod.sanitize.ekWatcho;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.onnet.onstream.prod.dto.AggregatorsVo;
import com.onnet.onstream.prod.dto.ContentAssets;
import com.onnet.onstream.prod.dto.ContributorVo;
import com.onnet.onstream.prod.dto.ExternalIds;
import com.onnet.onstream.prod.dto.ExternalIds.IdInfo;
import com.onnet.onstream.prod.dto.ImageVo;
import com.onnet.onstream.prod.dto.MoreInfoVo;
import com.onnet.onstream.prod.dto.ProviderLinks;
import com.onnet.onstream.prod.dto.ProvidersVo;
import com.onnet.onstream.prod.sanitize.model.Episode;
import com.onnet.onstream.prod.sanitize.model.ProviderInfo;
import com.onnet.onstream.prod.sanitize.model.Root;
import com.onnet.onstream.prod.sanitize.model.Season;
import com.onnet.onstream.prod.sanitize.service.AssetVerifyService;
import com.onnet.onstream.prod.sanitize.service.ContentUpdation;
import com.onnet.onstream.prod.sanitize.service.EpisodeUpdation;
import com.onnet.onstream.prod.sanitize.service.ProviderService;
import com.onnet.onstream.prod.sanitize.service.SeasonUpdation;
import com.onnet.onstream.prod.sanitize.validate.ImageValidate;
import com.onnet.onstream.prod.sanitize.validate.ValidateLevel;

@Service
public class EkWatchoSanitize {

	@Autowired
	private ProviderService provider;

	@Autowired
	private ImageValidate imageValidate;

	@Autowired
	private ValidateLevel level;

	@Autowired
	private ContentUpdation contentUpdate;

	@Autowired
	private SeasonUpdation seasonUpdate;

	@Autowired
	private EpisodeUpdation episodeUpdate;

	@Autowired
	private AssetVerifyService verify;

	private static final Map<String, String> providerIdMap = createProviderIdMap();

	private static Map<String, String> createProviderIdMap() {
		Map<String, String> map = new HashMap<>();
		map.put("Aao Nxt".toLowerCase(), "6878ab7bccd40521135d9313");
		map.put("Hungama".toLowerCase(), "6858f472212ff947b7fecb7b");
		map.put("Raj Tv".toLowerCase(), "6878af12b8976839cd441531");
		map.put("Shemaroo me".toLowerCase(), "6858f473212ff947b7fecb80");
		map.put("ShortsTv".toLowerCase(), "6878ab7eccd40521135d9329");
		map.put("Sony Liv".toLowerCase(), "6858f472212ff947b7fecb76");
		map.put("STAGE".toLowerCase(), "6878ab7eccd40521135d9326");
		map.put("Zee5".toLowerCase(), "6858f471212ff947b7fecb72");
		map.put("Sun NXT".toLowerCase(), "6858f472212ff947b7fecb7a");
		map.put("FanCode".toLowerCase(), "6858f476212ff947b7fecb9c");
		map.put("Discovery".toLowerCase(), "6858f473212ff947b7fecb83");
		map.put("Sanskar".toLowerCase(), "6878ab7dccd40521135d9322");
		map.put("Watcho".toLowerCase(), "687dd7f9c294075166e304a6");
		map.put("Tarang Plus".toLowerCase(), "687dd7f9c294075166e304a2");
		return map;
	}

	public String getProviderId(String providerName) {
		if (providerName == null)
			return null;
		return providerIdMap.get(providerName.trim().toLowerCase());
	}

	public ContentAssets getContentAssets(JsonNode contentObject) {

		ContentAssets data = new ContentAssets();
		data.images = new ArrayList<>();

		if (contentObject == null || contentObject.isEmpty()) {
			return data;
		}

		JsonNode imagesNode = contentObject.path("images");

		ImageVo banner = imageValidate.validateImage("banner", imagesNode.path("banner").asText(""), "");
		if (banner != null) {
			data.images.add(banner);
			data.banner = banner.getUrl();
		}

		ImageVo logo = imageValidate.validateImage("banner", imagesNode.path("logo").asText(""), "");
		if (logo != null && (banner == null || !logo.getUrl().equals(banner.getUrl()))) {
			data.images.add(logo);
		}

		ImageVo poster = imageValidate.validateImage("poster", imagesNode.path("thumbnail").asText(""), "");
		if (poster != null) {
			data.images.add(poster);
			data.poster = poster.getUrl();
		}

		return data;
	}

	private Integer getAgeLimit(String code) {
		Map<String, Integer> ageLimit = new HashMap<>();
		ageLimit.put("A", 18);
		ageLimit.put("U", 0);
		ageLimit.put("U/A", 3);
		ageLimit.put("U/A 13+", 13);
		ageLimit.put("U/A 16+", 16);
		ageLimit.put("U/A 7+", 7);
		return ageLimit.getOrDefault(code, 0);
	}

	private String getAgeRating(String code) {
		if (code == null || code.trim().isEmpty()) {
			return "U";
		}

		code = code.trim().toUpperCase();

		Map<String, String> ageRating = new HashMap<>();
		ageRating.put("A", "A");
		ageRating.put("A-18+", "A");
		ageRating.put("18+", "A");
		ageRating.put("18", "A");
		ageRating.put("U", "U");
		ageRating.put("U 7+", "U/A 7+");
		ageRating.put("U ALL AGES", "U");
		ageRating.put("U/A", "U/A");
		ageRating.put("U/A 13+", "U/A 13+");
		ageRating.put("U/A 16+", "U/A 16+");
		ageRating.put("U/A 7+", "U/A 7+");
		ageRating.put("U/A 1U 7++", "U/A 7+"); // guess, likely malformed
		ageRating.put("UA", "U/A");
		ageRating.put("UA 13+", "U/A 13+");
		ageRating.put("UA 16+", "U/A 16+");
		ageRating.put("UA(13+)", "U/A 13+");
		ageRating.put("UA-16+", "U/A 16+");
		ageRating.put("NR", "U"); // Not Rated
		ageRating.put("ALL", "U");
		ageRating.put("ALL AGES", "U");
		ageRating.put("PG 16", "U/A 16+");
		ageRating.put("V/U", "U");
		ageRating.put("V/UA", "U/A");
		ageRating.put("V/UA 16+", "U/A 16+");
		ageRating.put("U/A 1U 7++", "U/A 7+"); // Probably a typo in data
		ageRating.put("U/A 13+", "U/A 13+");
		ageRating.put("U/A 16+", "U/A 16+");
		ageRating.put("U/A 7+", "U/A 7+");
		ageRating.put("U/A", "U/A");
		ageRating.put("U", "U");
		ageRating.put("A", "A");
		ageRating.put("U/A 13+", "U/A 13+");
		ageRating.put("U/A 16+", "U/A 16+");
		ageRating.put("U/A 7+", "U/A 7+");
		ageRating.put("U/A", "U/A");
		ageRating.put("U", "U");
		ageRating.put("A", "A");
		ageRating.put("3+", "U/A 7+");
		ageRating.put("5+", "U/A 7+");
		ageRating.put("7", "U/A 7+");
		ageRating.put("7+", "U/A 7+");
		ageRating.put("12+", "U/A 13+");
		ageRating.put("13+", "U/A 13+");
		ageRating.put("13+,UA", "U/A 13+");
		ageRating.put("15+", "U/A 16+");
		ageRating.put("16+", "U/A 16+");
		ageRating.put("6.7/10", "U"); // Not a rating
		ageRating.put("7.3", "U"); // Not a rating
		ageRating.put("GB", "U"); // Country code
		ageRating.put("US", "U"); // Country code
		ageRating.put("INDIA", "U"); // Country name
		ageRating.put("ALL", "U");
		ageRating.put("ALL AGES", "U");
		ageRating.put("A-18+", "A");
		ageRating.put("U/A 13+", "U/A 13+");
		ageRating.put("U/A 16+", "U/A 16+");
		ageRating.put("U/A 7+", "U/A 7+");
		ageRating.put("U/A", "U/A");
		ageRating.put("U", "U");
		ageRating.put("A", "A");
		ageRating.put("U/A 1U 7++", "U/A 7+");
		ageRating.put("U/A 16+", "U/A 16+");
		ageRating.put("U/A 13+", "U/A 13+");
		ageRating.put("A", "A");
		ageRating.put("U", "U");
		ageRating.put("U/A 13+", "U/A 13+");
		ageRating.put("U/A 16+", "U/A 16+");
		ageRating.put("U/A 7+", "U/A 7+");
		ageRating.put("U/A", "U/A");
		ageRating.put("U 7+", "U/A 7+");
		ageRating.put("U ALL AGES", "U");
		ageRating.put("U/A 1U 7++", "U/A 7+");
		ageRating.put("U/A 13+", "U/A 13+");
		ageRating.put("U", "U");
		ageRating.put("U/A 13+", "U/A 13+");
		ageRating.put("U/A 16+", "U/A 16+");
		ageRating.put("U/A 7+", "U/A 7+");
		ageRating.put("U/A", "U/A");
		ageRating.put("U 7+", "U/A 7+");
		ageRating.put("A", "A");
		ageRating.put("A-18+", "A");
		ageRating.put("U/A 13+", "U/A 13+");
		ageRating.put("U/A 16+", "U/A 16+");
		ageRating.put("U/A 7+", "U/A 7+");
		ageRating.put("U/A 13+", "U/A 13+");
		ageRating.put("U/A 16+", "U/A 16+");
		ageRating.put("U/A 7+", "U/A 7+");
		ageRating.put("U/A", "U/A");
		ageRating.put("U", "U");
		ageRating.put("A", "A");
		ageRating.put("A,18+", "A");
		ageRating.put("ALL", "U");
		ageRating.put("U,ALL", "U/A");
		ageRating.put("U/A,13+", "U/A 16+");
		ageRating.put("U/A,7+", "U/A 7+");
		ageRating.put("UA,13+", "U/A 13+");
		ageRating.put("V/U,ALL", "U");
		ageRating.put("V/UA,13+", "U/A 13+");
		ageRating.put("V/UA,16+", "U/A 16+");

		return ageRating.getOrDefault(code, "U");
	}

	public Root ekWatchoToRoot(JsonNode contentObject, Date updateDate, String contentId, int type, String label,
			String providerId, String source) {

		Root root = new Root();
		String title = contentObject.path("title").asText("ENG");
		root.title = verifyTitle(title);
		if (root.title == null || root.title.isEmpty()) {
			return null;
		}
		root.desc = contentObject.path("description").asText("");
		root.alternativeTitle = getAlternateTitle(contentObject.path("title"));
		root.contentType = type;
		root.categoryType = label;
		root.releaseDate = extractReleaseDate(contentObject.path("release_date").asLong(0));
		root.releaseDateStr = extractReleaseDateStr(root.releaseDate);
		root.year = root.releaseDate == null ? 0 : root.releaseDate.getYear();

		root.genre = getNamesString(contentObject.path("genres"));
		root.cast = getCon(contentObject.path("credits"), 0);
		root.director = getCon(contentObject.path("credits"), 1);
		root.crew = getCon(contentObject.path("credits"), 2);
		root.aggregators = getAggregator(contentObject, providerId);

		if (root.aggregators == null || root.aggregators.isEmpty()) {
			contentUpdate.addOrUpdateRoot(null, updateDate, contentId, providerId, source, label);
			return null;
		}

		root.contentAssets = getContentAssets(contentObject);

		root.moreInfo = new MoreInfoVo();
		root.duration = getDuration(contentObject.path("duration"));
		root.ageRating = getAgeRating(contentObject.path("certification").path("IN").asText(""));
		root.ageLimit = getAgeLimit(root.ageRating);
		root.adultContent = root.ageLimit >= 18;
		root.removedContent = false;
		root.comingSoon = false;
		root.level = level.getLevel(root);
		root.isActive = level.isActive(root);
		root.inProcess = false;
		root.firstUpdated = LocalDateTime.now();
		root.externalIds = getExternalIds(contentObject.path("content_id").asText(""), providerId);
		root.lastUpdated = LocalDateTime.now();
		root = contentUpdate.addOrUpdateRoot(root, updateDate, contentId, providerId, source, label);
		if (root == null) {
			return null;
		}
		return root;
	}

	private String extractReleaseDateStr(LocalDate releaseDate) {
		if (releaseDate == null) {
			return null;
		}
		return releaseDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
	}

	private LocalDate extractReleaseDate(Long input) {
		if (input == null || input <= 0) {
			return null;
		}

		return Instant.ofEpochMilli(input).atZone(ZoneId.systemDefault()).toLocalDate();
	}

	private String verifyTitle(String title) {
		if (title == null || title.isEmpty()) {
			return title;
		}

		Set<String> langs = verify.getAllLanguages();
		String languagePattern = String.join("|", langs);
		String pattern = "\\s*[-\\s(]+\\s*(?i)((" + languagePattern
				+ ")\\s*(dub|dubbed)?|dub|Season|dubbed|\\d{4})\\s*[)]?\\s*$";

		return title.replaceAll(pattern, "").trim();
	}

	private ExternalIds getExternalIds(String contentId, String providerId) {

		if (contentId.isEmpty()) {
			return new ExternalIds();
		}

		ExternalIds ids = new ExternalIds();
		if (!contentId.isEmpty())
			ids.providerIds = List.of(new IdInfo(providerId + "::" + contentId, LocalDateTime.now()));
		return ids;
	}

	private List<String> getAlternateTitle(JsonNode titles) {
		List<String> result = new ArrayList<>();

		if (titles != null && titles.isArray()) {
			titles.forEach(node -> {
				JsonNode valueNode = node.get("value");
				if (valueNode != null && !valueNode.isNull()) {
					addIfValid(valueNode.asText(), result);
				}
			});
		}
		return result;
	}

	private void addIfValid(String value, List<String> list) {
		if (value != null && !value.trim().isEmpty() && !list.contains(value)) {
			list.add(value);
		}
	}

	public Integer extractYear(Integer input) {
		if (input == null || input == 0) {
			return null;
		}

		String str = input.toString();
		Pattern pattern = Pattern.compile("\\b(1\\d{3}|2\\d{3})\\b");
		Matcher matcher = pattern.matcher(str);

		if (matcher.find()) {
			try {
				return Integer.parseInt(matcher.group());
			} catch (NumberFormatException e) {
				return null;
			}
		}

		return null;
	}

	private Integer getDuration(JsonNode data) {
		if (data == null || data.isNull()) {
			return null;
		}
		int duration;
		if (data.isInt() || data.isLong()) {
			duration = data.asInt();
		} else if (data.isTextual()) {
			try {
				duration = Integer.parseInt(data.asText());
			} catch (NumberFormatException e) {
				return null;
			}
		} else {
			return null;
		}
		if (duration > 1800) {
			return (int) Math.round(duration / 60.0);
		} else {
			return duration;
		}
	}

	private List<String> getNamesString(JsonNode genres) {
		List<String> returnValue = new ArrayList<>();

		if (genres == null || !genres.isArray()) {
			return returnValue;
		}

		for (JsonNode value : genres) {
			String valueInfo = value.asText("").trim();
			if (!valueInfo.isEmpty() && !returnValue.contains(valueInfo)) {
				returnValue.add(valueInfo);
			}
		}

		return returnValue;
	}

	private List<ContributorVo> getCon(JsonNode path, int i) {
		List<ContributorVo> listCast = new ArrayList<>();

		if (path == null || !path.isArray() || path.isEmpty()) {
			return listCast;
		}
		if (i == 1 && path.size() == 1) {
			JsonNode value = path.get(0);
			String name = value.path("name").asText("").trim();
			listCast.add(new ContributorVo(null, name, null, null));
			return listCast;
		}
		for (JsonNode value : path) {
			String name = value.path("name").asText("").trim();
			listCast.add(new ContributorVo(null, name, null, null));
		}

		return listCast;
	}

	private List<AggregatorsVo> getAggregator(JsonNode contentObject, String providerId) {
		AggregatorsVo aggregator = new AggregatorsVo();

		ProviderInfo providerInfo = provider.getProvider(providerId);
		if (providerInfo == null) {
			return null;
		}
		aggregator.aggregatorInfo = providerInfo;
		aggregator.providers = getProviderInfo(contentObject, contentObject.path("id").asText(""));
		if (aggregator.providers == null || aggregator.providers.isEmpty()) {
			return null;
		}
		return List.of(aggregator);
	}

	private List<ProvidersVo> getProviderInfo(JsonNode contentObject, String contentId) {
		List<ProvidersVo> providers = new ArrayList<>();
		ProvidersVo result = new ProvidersVo();

		JsonNode providerNames = contentObject.path("providerName");
		if (providerNames == null || providerNames.isEmpty()) {
			return null;
		}
		for (JsonNode providerName : providerNames) {
			String providerId = getProviderId(providerName.asText(""));
			if (providerId == null || providerId.isEmpty()) {
				continue;
			}
			ProviderInfo providerInfo = provider.getProvider(providerId);
			if (providerInfo == null) {
				continue;
			}

			result.providerInfo = providerInfo;
			result.contentId = contentId;
			result.free = false;
			result.rent = false;
			result.buy = false;
			result.audioLangs = getLangList(contentObject.path("original_language"));
			result.ccLangs = getLangList(contentObject.path("subtitle_lang"));
			result.promoted = false;
			result.audioTech = Collections.emptyList();
			result.videoTech = Collections.emptyList();
			result.videoType = Collections.emptyList();
			result.ccInfo = Collections.emptyList();
			result.freeCountries = Collections.emptyList();
			result.blockedCountries = Collections.emptyList();
			result.original = false;
			result.advertising = false;
			result.ending = null;
			result.links = new ProviderLinks();
			result.createdAt = LocalDateTime.now();
			result.updatedAt = LocalDateTime.now();
			result.deleted = result.ending != null ? result.ending.isAfter(LocalDate.now()) : false;
			providers.add(result);
		}
		return providers.isEmpty() ? null : providers;
	}

	private List<String> getLangList(JsonNode audios1) {
		Set<String> languages = new LinkedHashSet<>();
		if (audios1 != null) {
			if (audios1.isArray()) {
				processAudioArray(audios1, languages);
			} else if (audios1.isTextual() && !audios1.asText().isEmpty()) {
				processAudioText(audios1.asText(), languages);
			}
		}

		return new ArrayList<>(languages);
	}

	private void processAudioArray(JsonNode audioArray, Set<String> languages) {
		if (audioArray == null || !audioArray.isArray())
			return;

		for (JsonNode data : audioArray) {
			if (data != null && !data.isNull()) {
				String value = data.asText().trim();
				if (!value.isEmpty()) {
					languages.add(value);
				}
			}
		}
	}

	private void processAudioText(String audioText, Set<String> languages) {
		String[] langs = audioText.split("\\s*,\\s*");
		for (String value : langs) {
			if (!value.isEmpty() || !value.isBlank()) {
				languages.add(value.trim());
			}
		}
	}

	public Episode ekWatchoToEpisode(JsonNode contentObject, Season season, Root root, String providerId) {
		// TODO Auto-generated method stub
		return null;
	}

	public Season ekWatchoToSeason(JsonNode contentObject, Root root, String providerId) {
		// TODO Auto-generated method stub
		return null;
	}

}
