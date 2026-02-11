package com.onnet.onstream.prod.sanitize.validate;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.onnet.onstream.prod.dto.ExternalIds.IdInfo;
import com.onnet.onstream.prod.sanitize.model.Episode;
import com.onnet.onstream.prod.sanitize.model.Root;
import com.onnet.onstream.prod.sanitize.model.Season;
import com.onnet.onstream.prod.sanitize.service.ContentService;

@Service
public class ValidateExternalIdContent {

	private static final Logger logger = LoggerFactory.getLogger(ValidateExternalIdContent.class);

	@Autowired
	private ContentService contentService;

	public Root validate(Root data) {
		if (data == null) {
			return null;
		}
		return validateRootExternalIdData(data);
	}

	public Episode validate(Episode data) {
		if (data == null) {
			return null;
		}
		return validateEpisodeExternalIdData(data);
	}

	public Season validate(Season data) {
		if (data == null) {
			return null;
		}
		return validateSeasonExternalIdData(data);
	}

	private Season validateSeasonExternalIdData(Season season) {
		if (season.externalIds == null) {
			return null;
		}

		if (StringUtils.isNotEmpty(season.externalIds.imdbId)) {
			Season foundData = contentService.getBySeasonExIdImdbId(season.externalIds.imdbId);
			if (foundData != null) {
				logger.info("Found matching season by IMDb ID: {}", season.externalIds.imdbId);
				return foundData;
			}
		}
		if (StringUtils.isNotEmpty(season.externalIds.tmdbId)) {
			Season foundData = contentService.getBySeasonExIdTmdbId(season.externalIds.tmdbId);
			if (foundData != null) {
				logger.info("Found matching season by TMDb ID: {}", season.externalIds.tmdbId);
				return foundData;
			}
		}
		if (StringUtils.isNotEmpty(season.externalIds.tvdbId)) {
			Season foundData = contentService.getBySeasonExIdTvdbId(season.externalIds.tvdbId);
			if (foundData != null) {
				logger.info("Found matching season by TVDb ID: {}", season.externalIds.tvdbId);
				return foundData;
			}
		}
		if (StringUtils.isNotEmpty(season.externalIds.jwdbId)) {
			Season foundData = contentService.getBySeasonExIdJwdbId(season.externalIds.jwdbId);
			if (foundData != null) {
				logger.info("Found matching season by JWDb ID: {}", season.externalIds.jwdbId);
				return foundData;
			}
		}
		if (season.externalIds.providerIds != null && !season.externalIds.providerIds.isEmpty()) {
			List<String> ids = season.externalIds.providerIds.stream().filter(Objects::nonNull).map(IdInfo::getId)
					.filter(StringUtils::isNotEmpty).collect(Collectors.toList());
			Season foundData = contentService.getBySeasonExIdProviderId(ids);
			if (foundData != null) {
				logger.info("Found matching season by providerContent ID: {}", ids);
				return foundData;
			}
		}
		return null;
	}

	private Episode validateEpisodeExternalIdData(Episode episode) {
		if (episode.externalIds == null) {
			return null;
		}

		if (StringUtils.isNotEmpty(episode.externalIds.imdbId)) {
			Episode foundData = contentService.getByEpisodeExIdImdbId(episode.externalIds.imdbId);
			if (foundData != null) {
				logger.info("Found matching episode by IMDb ID: {}", episode.externalIds.imdbId);
				return foundData;
			}
		}
		if (StringUtils.isNotEmpty(episode.externalIds.tmdbId)) {
			Episode foundData = contentService.getByEpisodeExIdTmdbId(episode.externalIds.tmdbId);
			if (foundData != null) {
				logger.info("Found matching episode by TMDb ID: {}", episode.externalIds.tmdbId);
				return foundData;
			}
		}
		if (StringUtils.isNotEmpty(episode.externalIds.tvdbId)) {
			Episode foundData = contentService.getByEpisodeExIdTvdbId(episode.externalIds.tvdbId);
			if (foundData != null) {
				logger.info("Found matching episode by TVDb ID: {}", episode.externalIds.tvdbId);
				return foundData;
			}
		}
		if (StringUtils.isNotEmpty(episode.externalIds.jwdbId)) {
			Episode foundData = contentService.getByEpisodeExIdJwdbId(episode.externalIds.jwdbId);
			if (foundData != null) {
				logger.info("Found matching episode by JWDb ID: {}", episode.externalIds.jwdbId);
				return foundData;
			}
		}
		if (episode.externalIds.providerIds != null && !episode.externalIds.providerIds.isEmpty()) {
			List<String> ids = episode.externalIds.providerIds.stream().filter(Objects::nonNull).map(IdInfo::getId)
					.filter(StringUtils::isNotEmpty).collect(Collectors.toList());
			Episode foundData = contentService.getByEpisodeExIdProviderId(ids);
			if (foundData != null) {
				logger.info("Found matching episode by providerContent ID: {}", ids);
				return foundData;
			}
		}
		return null;
	}

	private Root validateRootExternalIdData(Root root) {
		if (root.externalIds == null) {
			return null;
		}

		if (StringUtils.isNotEmpty(root.externalIds.imdbId)) {
			Root foundData = contentService.getByContentTypeAndExIdImdbId(root.contentType, root.externalIds.imdbId);
			if (foundData != null) {
				logger.info("Found matching root by IMDb ID: {}", root.externalIds.imdbId);
				return foundData;
			}
		}
		if (StringUtils.isNotEmpty(root.externalIds.tmdbId)) {
			Root foundData = contentService.getByContentTypeAndExIdTmdbId(root.contentType, root.externalIds.tmdbId);
			if (foundData != null) {
				logger.info("Found matching root by TMDb ID: {}", root.externalIds.tmdbId);
				return foundData;
			}
		}
		if (StringUtils.isNotEmpty(root.externalIds.tvdbId)) {
			Root foundData = contentService.getByContentTypeAndExIdTvdbId(root.contentType, root.externalIds.tvdbId);
			if (foundData != null) {
				logger.info("Found matching root by TVDb ID: {}", root.externalIds.tvdbId);
				return foundData;
			}
		}
		if (StringUtils.isNotEmpty(root.externalIds.jwdbId)) {
			Root foundData = contentService.getByContentTypeAndExIdJwdbId(root.contentType, root.externalIds.jwdbId);
			if (foundData != null) {
				logger.info("Found matching root by JWDb ID: {}", root.externalIds.jwdbId);
				return foundData;
			}
		}
		if (root.externalIds.providerIds != null && !root.externalIds.providerIds.isEmpty()) {
			List<String> ids = root.externalIds.providerIds.stream().filter(Objects::nonNull).map(IdInfo::getId)
					.filter(StringUtils::isNotEmpty).collect(Collectors.toList());
			Root foundData = contentService.getByContentTypeAndExIdProviderId(root.contentType, ids);
			if (foundData != null) {
				logger.info("Found matching root by providerContent ID: {}", ids);
				return foundData;
			}
		}
		return null;
	}
}