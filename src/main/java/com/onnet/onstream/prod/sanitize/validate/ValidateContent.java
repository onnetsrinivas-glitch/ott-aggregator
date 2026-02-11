package com.onnet.onstream.prod.sanitize.validate;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.mongodb.DuplicateKeyException;
import com.onnet.onstream.prod.dto.ContributorVo;
import com.onnet.onstream.prod.dto.ExternalIds;
import com.onnet.onstream.prod.dto.ProvidersVo;
import com.onnet.onstream.prod.logs.SantizationLogsService;
import com.onnet.onstream.prod.sanitize.merge.MergeController;
import com.onnet.onstream.prod.sanitize.model.Episode;
import com.onnet.onstream.prod.sanitize.model.ProviderInfo;
import com.onnet.onstream.prod.sanitize.model.Root;
import com.onnet.onstream.prod.sanitize.model.Season;
import com.onnet.onstream.prod.sanitize.service.ContentService;

@Controller
public class ValidateContent {

	private static final Logger logger = LoggerFactory.getLogger(ValidateContent.class);

	@Autowired
	private ContentService contentService;

	@Autowired
	private SantizationLogsService sanitizationlog;

	@Autowired
	private MergeController merge;

	private static final int MATCH_THRESHOLD = 70;

	public enum ExternalIdType {
		IMDB(ExternalIds::getImdbId), TMDB(ExternalIds::getTmdbId), TVDB(ExternalIds::getTvdbId),
		JWDB(ExternalIds::getJwdbId);

		private final Function<ExternalIds, String> extractor;

		ExternalIdType(Function<ExternalIds, String> extractor) {
			this.extractor = extractor;
		}

		public String extract(ExternalIds ids) {
			return extractor.apply(ids);
		}
	}

	/** ================= PUBLIC ENTRY POINT ================== */
	public Root validate(Root root, Date updatedDate, String contentId, String providerId, String source) {
		if (root == null) {
			logger.warn("Attempted to validate null root object");
			return null;
		}

		logger.debug("Validating root content with contentType: {}", root.contentType);
		return root.externalIds == null ? validateByContentInfo(root, contentId, providerId, source)
				: validateByExternalId(root, updatedDate, contentId, providerId, source);
	}

	/** ================= EXTERNAL ID VALIDATION ================== */
	private Root validateByExternalId(Root root, Date updatedDate, String contentId, String providerId, String source) {
		if (root == null)
			return null;

		// 1. Provider-based lookup
		if (StringUtils.isNotEmpty(contentId) && StringUtils.isNotEmpty(providerId)) {
			String targetId = providerId + "::" + contentId;
			Root existing = contentService.getByContentTypeAndExIdProviderId(root.contentType, List.of(targetId));

			if (existing != null) {
				if (!shouldMerge(existing.externalIds, updatedDate, contentId, providerId)) {
					Root mergeddata = merge.merge(existing, root);
					Root savedData = contentService.updateRoot(mergeddata);
					sanitizationlog.createLog(contentId, "Updation - Successfull : " + savedData.getId(),
							root.categoryType, providerId, source);
				}
				return existing;
			}
		}

		// 2. Check external IDs dynamically
		ExternalIds ids = root.getExternalIds();
		if (ids == null)
			return validateByContentInfo(root, contentId, providerId, source);

		for (ExternalIdType type : ExternalIdType.values()) {
			String id = type.extract(ids);
			if (StringUtils.isNotEmpty(id)) {
				Root found = getRootByExternalId(root.contentType, type, id);
				if (found != null) {
					Root mergeddata = merge.merge(found, root);
					Root savedData = contentService.updateRoot(mergeddata);
					sanitizationlog.createLog(contentId, "Updation - Successfull : " + savedData.getId(),
							root.categoryType, providerId, source);
				}
			}
		}

		logger.debug("No matching content found by external IDs, falling back to content info validation");
		return validateByContentInfo(root, contentId, providerId, source);
	}

	private Root getRootByExternalId(Integer contentType, ExternalIdType type, String id) {
		switch (type) {
		case IMDB:
			return contentService.getByContentTypeAndExIdImdbId(contentType, id);
		case TMDB:
			return contentService.getByContentTypeAndExIdTmdbId(contentType, id);
		case TVDB:
			return contentService.getByContentTypeAndExIdTvdbId(contentType, id);
		case JWDB:
			return contentService.getByContentTypeAndExIdJwdbId(contentType, id);
		default:
			return null;
		}
	}

	private boolean shouldMerge(ExternalIds externalIds, Date updatedDate, String contentId, String providerId) {
		if (updatedDate == null) {
			return false;
		}
		if (StringUtils.isEmpty(contentId) || StringUtils.isEmpty(providerId)) {
			return false;
		}

		if (externalIds == null || externalIds.getProviderIds() == null) {
			return false;
		}

		Instant incomingUpdatedAt = updatedDate.toInstant();
		String targetId = providerId + "::" + contentId;

		return externalIds.getProviderIds().stream().filter(Objects::nonNull).filter(p -> targetId.equals(p.id))
				.filter(p -> p.updatedAt != null).anyMatch(p -> {
					Instant existingUpdatedAt = p.updatedAt.atZone(ZoneOffset.UTC).toInstant();

					long hoursDiff = Duration.between(existingUpdatedAt, incomingUpdatedAt).toHours();

					return hoursDiff > 24;
				});
	}

	/** ================= CONTENT INFO VALIDATION ================== */
	private Root validateByContentInfo(Root root, String contentId, String providerId, String source) {
		try {
			logger.debug("Validating by content info for contentType: {}", root.contentType);
			List<Root> found = contentService.getListContentByContentInfo(root);

			if (found == null || found.isEmpty()) {
				root.isFound = false;
				Root savedData = contentService.createRoot(root);
				sanitizationlog.createLog(contentId, "Creation - Successfull : " + savedData.getId(), root.categoryType,
						providerId, source);
				return savedData;

			}

			Root best = pickBestMatch(root, found);
			if (best != null) {
				Root mergeddata = merge.merge(best, root);
				Root savedData = contentService.updateRoot(mergeddata);
				sanitizationlog.createLog(contentId, "Updation - Successfull : " + savedData.getId(), root.categoryType,
						providerId, source);
				return savedData;
			}
			root.isFound = true;
			Root savedData = contentService.createRoot(root);
			sanitizationlog.createLog(contentId, "Creation - Successfull : " + savedData.getId(), root.categoryType,
					providerId, source);
			return savedData;
		} catch (DuplicateKeyException e) {
			logger.warn("Duplicate key exception while saving Root: {}", e.getMessage());
			return validateByContentInfo(root, contentId, providerId, source); // retry
		} catch (Exception e) {
			return null;
		}
	}

	private Root pickBestMatch(Root root, List<Root> candidates) {
		return candidates.stream().max(Comparator.comparingInt(c -> calculateSimilarity(root, c)))
				.filter(c -> calculateSimilarity(root, c) >= MATCH_THRESHOLD).orElse(null);
	}

	/** ================= SIMILARITY SCORING ================== */
	private int calculateSimilarity(Root r1, Root r2) {
		int score = 0;

		if (r1.year != null && r2.year != null && Objects.equals(r1.year, r2.year))
			score += 10;
		if (StringUtils.isNotEmpty(r2.releaseDateStr) && StringUtils.isNotEmpty(r1.releaseDateStr)
				&& StringUtils.equals(r1.releaseDateStr, r2.releaseDateStr))
			score += 40;
		if (isNameSimilar(r1, r2))
			score += 50;
		if (isConSimilar(r1.cast, r2.cast))
			score += 10;
		if (isConSimilar(r1.director, r2.director))
			score += 30;
		if (isAggregatorProviderSimilar(r1, r2))
			score += 20;
		return score;
	}

	private boolean isAggregatorProviderSimilar(Root r1, Root r2) {
		if (r1 == null || r2 == null || r1.getAggregators() == null || r1.getAggregators().isEmpty()
				|| r2.getProviders() == null || r2.getProviders().isEmpty()) {
			return false;
		}
		Set<String> r2ProviderIds = r2.getProviders().stream().map(ProvidersVo::getProviderInfo)
				.filter(Objects::nonNull).map(ProviderInfo::getId).filter(StringUtils::isNotEmpty)
				.collect(Collectors.toSet());

		if (r2ProviderIds.isEmpty()) {
			return false;
		}

		boolean value = r1.getAggregators().stream().flatMap(agg -> agg.getProviders().stream())
				.map(ProvidersVo::getProviderInfo).filter(Objects::nonNull).map(ProviderInfo::getId)
				.filter(StringUtils::isNotEmpty).anyMatch(r2ProviderIds::contains);

		if (value)
			return value;

		if (r2.getAggregators() == null || r2.getAggregators().isEmpty()) {
			return false;
		}
		Set<String> r2AggreProviderIds = r2.getAggregators().stream().flatMap(agg -> agg.getProviders().stream())
				.map(ProvidersVo::getProviderInfo).filter(Objects::nonNull).map(ProviderInfo::getId)
				.filter(StringUtils::isNotEmpty).filter(StringUtils::isNotEmpty).collect(Collectors.toSet());

		return r1.getAggregators().stream().flatMap(agg -> agg.getProviders().stream())
				.map(ProvidersVo::getProviderInfo).filter(Objects::nonNull).map(ProviderInfo::getId)
				.anyMatch(r2AggreProviderIds::contains);

	}

	private boolean isNameSimilar(Root r1, Root r2) {
		if (StringUtils.isNotEmpty(r2.title) && StringUtils.isNotEmpty(r1.title)
				&& StringUtils.equalsIgnoreCase(r1.title, r2.title))
			return true;
		if (r1.alternativeTitle == null || r2.alternativeTitle == null)
			return false;

		return r1.alternativeTitle.stream().filter(StringUtils::isNotEmpty).anyMatch(name -> r2.alternativeTitle
				.stream().filter(StringUtils::isNotEmpty).anyMatch(name2 -> name.equalsIgnoreCase(name2)));
	}

	private boolean isConSimilar(List<ContributorVo> r1, List<ContributorVo> r2) {
		if (r1 == null || r2 == null)
			return false;
		return r1.stream().filter(c -> StringUtils.isNotEmpty(c.name)).anyMatch(c -> r2.stream()
				.filter(c2 -> StringUtils.isNotEmpty(c2.name)).anyMatch(c2 -> c2.name.equalsIgnoreCase(c.name)));
	}

	/** ================= SEASON & EPISODE ================== */
	public Season validateSeason(Season seasonNew, Root root) {
		Map<Integer, String> seasons = Optional.ofNullable(root.seasons).orElse(new HashMap<>());
		String seasonId = seasons.get(seasonNew.seasonNo);

		Season found = seasonId != null ? contentService.getSeasonById(seasonId)
				: contentService.getSeasonBySeasonDetails(root.onId, seasonNew.seasonNo);

		return (found == null) ? contentService.createSeason(seasonNew, root)
				: merge.mergeSeason(found, seasonNew, root);
	}

	public Episode validateEpisode(Episode episode, Season season, Root root) {
		Episode found = contentService.getEpisodeByEpisodeDetails(root.onId, season.id, episode.epNo);
		return (found == null) ? contentService.createEpisode(episode) : merge.mergeEpisode(found, episode);
	}

}
