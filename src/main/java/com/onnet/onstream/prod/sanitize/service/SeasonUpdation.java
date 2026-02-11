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
import com.onnet.onstream.prod.sanitize.model.Root;
import com.onnet.onstream.prod.sanitize.model.Season;
import com.onnet.onstream.prod.sanitize.validate.ValidateExternalIdContent;

@Service
@Transactional
public class SeasonUpdation {

	private static final Logger logger = LoggerFactory.getLogger(SeasonUpdation.class);

	@Autowired
	private MergeController mergeData;

	@Autowired
	private ContentService contentService;

	@Autowired
	private ValidateExternalIdContent exValidate;

	@Autowired
	private SantizationLogsService sanitizationlog;

	public synchronized Season addOrUpdateSeason(Root root, Season season, String updatedDate, String contentId,
			String providerId, String source) {

		if (root == null) {
			logger.warn("SZ_V3 ContentUpdation Fail: Season is null.");
			sanitizationlog.createLog(contentId, "Sanitization Failed", "Season", providerId, source);
			return null;
		}

		if (!isRootValid(root) || season == null) {
			logger.warn("SZ_V3 ContentUpdation Fail: Season or Root is invalid.");
			sanitizationlog.createLog(contentId, "Root - null", "Season", providerId, source);
			return null;
		}

		Season existingSeason = null;

		if (StringUtils.isBlank(season.id)) {
			existingSeason = exValidate.validate(season);
			if (existingSeason == null) {
				existingSeason = contentService.getSeasonBySeasonDetails(root.onId, season.seasonNo);
			}
		} else {
			existingSeason = contentService.getSeasonById(season.id);
		}

		if (existingSeason == null) {
			Season savedData = contentService.createSeason(season, root);
			sanitizationlog.createLog(contentId, "Created - Successfull : " + savedData.getId(), "Season", providerId,
					source);
			return savedData;
		}

		if (!shouldMerge(existingSeason.externalIds, updatedDate, contentId, providerId)) {
			mergeData.mergeSeason(existingSeason, season, root);
			Season updated = contentService.updateSeason(existingSeason);
			if (updated == null) {
				logger.error("SZ_V3 ContentUpdation Fail: Season update failed - OnId: {}", existingSeason.onId);
				sanitizationlog.createLog(contentId, "Updated - failed : " + existingSeason.getId(), "Season",
						providerId, source);
				return updated;
			}
			logger.info("SZ_V3 ContentUpdation Success: Season ONID: {}", updated.onId);
			sanitizationlog.createLog(contentId, "Updated - Successfull : " + updated.getId(), "Season", providerId,
					source);
			return updated;
		}

		logger.info("SZ_V3 ContentUpdation Existed: Season id: {}", existingSeason.id);
		return existingSeason;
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

	private boolean isRootValid(Root root) {
		boolean isValid = root != null && StringUtils.isNotBlank(root.id) && StringUtils.isNotBlank(root.onId);
		if (!isValid) {
			logger.warn("SZ_V3 ContentUpdation Fail: Invalid Root - OnId: {}", root != null ? root.onId : "null");
		}
		return isValid;
	}

}
