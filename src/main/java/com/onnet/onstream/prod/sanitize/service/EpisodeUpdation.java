package com.onnet.onstream.prod.sanitize.service;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.onnet.onstream.prod.dto.ExternalIds;
import com.onnet.onstream.prod.dto.ExternalIds.IdInfo;
import com.onnet.onstream.prod.logs.SantizationLogsService;
import com.onnet.onstream.prod.sanitize.merge.MergeController;
import com.onnet.onstream.prod.sanitize.model.Episode;
import com.onnet.onstream.prod.sanitize.model.Season;
import com.onnet.onstream.prod.sanitize.validate.ValidateExternalIdContent;

@Service
@Transactional
public class EpisodeUpdation {

	private static final Logger logger = LoggerFactory.getLogger(EpisodeUpdation.class);

	@Autowired
	private MergeController mergeData;

	@Autowired
	private ContentService contentService;

	@Autowired
	private ValidateExternalIdContent exValidate;

	@Autowired
	private SantizationLogsService sanitizationlog;

	public synchronized Episode addOrUpdateSeasonAndEpisode(Season season, Episode episode, String updatedDate,
			String contentId, String providerId, String source) {

		if (episode == null) {
			logger.warn("SZ_V3 ContentUpdation Fail: EPISODE is null.");
			sanitizationlog.createLog(contentId, "Sanitization Failed", "Episode", providerId, source);
			return null;
		}

		if (!isSeasonValid(season)) {
			logger.warn("SZ_V3 ContentUpdation Fail: Episode, Season, or Root is invalid.");
			sanitizationlog.createLog(contentId, "Season null", "Episode", providerId, source);
			return null;
		}

		Episode existingEpisode = null;

		if (StringUtils.isBlank(episode.id)) {
			existingEpisode = exValidate.validate(episode);
			if (existingEpisode == null) {
				existingEpisode = contentService.getEpisodeByEpisodeDetails(season.onId, season.id, episode.epNo);
			}
		} else {
			existingEpisode = contentService.getEpisodeById(episode.id);
		}

		if (existingEpisode == null) {

			Episode savedData = contentService.createEpisode(episode);
			sanitizationlog.createLog(contentId, "Created - Successfull : " + savedData.getId(), "Episode", providerId,
					source);
			return savedData;
		}

		if (!shouldMerge(existingEpisode.externalIds, updatedDate, contentId, providerId)) {
			mergeData.mergeEpisode(existingEpisode, episode);
			Episode updated = contentService.updateEpisode(existingEpisode);
			if (updated == null) {
				logger.error("SZ_V3 ContentUpdation Fail: Episode update failed - id: {}", existingEpisode.id);
				sanitizationlog.createLog(contentId, "Updated - failed : " + existingEpisode.getId(), "Episode",
						providerId, source);
				return updated;
			}
			logger.info("SZ_V3 ContentUpdation Success: Episode ONID: {}", updated.onId);
			sanitizationlog.createLog(contentId, "Updated - Successfull : " + updated.getId(), "Episode", providerId,
					source);
			return updated;
		}

		logger.info("SZ_V3 ContentUpdation Existed: Episode id: {}", existingEpisode.id);
		return existingEpisode;
	}

	// ----------------- Helper Methods -----------------

	private boolean shouldMerge(ExternalIds externalIds, String updatedDate, String contentId, String providerId) {
		if (StringUtils.isBlank(updatedDate)) {
			logger.debug("Cannot verify update date: null or empty value provided.");
			return false;
		}

		if (StringUtils.isBlank(contentId) || StringUtils.isBlank(providerId)) {
			logger.debug("Cannot verify content/provider IDs: null or empty value provided.");
			return false;
		}

		try {
			OffsetDateTime updateDateTime = OffsetDateTime.parse(updatedDate);

			if (externalIds == null || externalIds.providerIds == null || externalIds.providerIds.isEmpty()) {
				return false;
			}

			String targetId = providerId + "::" + contentId;

			for (IdInfo provider : externalIds.providerIds) {
				if (provider != null && targetId.equals(provider.id) && provider.updatedAt != null) {
					ZonedDateTime providerUpdatedAt = provider.updatedAt.atZone(ZoneOffset.UTC);

					long hoursSinceUpdate = Duration.between(providerUpdatedAt, updateDateTime).toHours();
					return hoursSinceUpdate < 1;
				}
			}

		} catch (DateTimeParseException e) {
			logger.warn("Invalid date format: {}. Expected ISO_OFFSET_DATE_TIME.", updatedDate);
		}

		return false;
	}

	private boolean isSeasonValid(Season season) {
		boolean isValid = season != null && StringUtils.isNotBlank(season.id) && StringUtils.isNotBlank(season.onId)
				&& season.seasonNo != null && season.seasonNo > 0;

		if (!isValid) {
			logger.warn("SZ_V3 ContentUpdation Fail: Invalid Season - OnId: {}", season != null ? season.onId : "null");
		}

		return isValid;
	}
}
