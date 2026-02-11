package com.onnet.onstream.prod.sanitize.service;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import java.util.Date;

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
import com.onnet.onstream.prod.sanitize.validate.ValidateContent;
import com.onnet.onstream.prod.sanitize.validate.ValidateExternalIdContent;

@Service
@Transactional
public class ContentUpdation {

	private static final Logger logger = LoggerFactory.getLogger(ContentUpdation.class);

	@Autowired
	private MergeController mergeData;

	@Autowired
	private ContentService contentService;

	@Autowired
	private ValidateContent validate;

	@Autowired
	private ValidateExternalIdContent exValidate;

	@Autowired
	private SantizationLogsService sanitizationlog;

	public synchronized Root addOrUpdateRoot(Root root, Date updatedDate, String contentId, String providerId,
			String source, String type) {
		if (root == null) {
			logger.warn("SZ_V3 ContentUpdation Fail: Content Root is null.");
			sanitizationlog.createLog(contentId, "Sanitization Failed", type, providerId, source);
			return null;
		}

		Root existing = null;

		if (StringUtils.isBlank(root.id) && StringUtils.isBlank(root.onId)) {
			existing = exValidate.validate(root);
			if (existing == null) {
				return validate.validate(root, updatedDate, contentId, providerId, source);
			}
		}

		if (existing == null) {
			existing = contentService.getRootByIdOrOnId(root.id, root.onId);
		}

		if (existing == null) {
			logger.warn("SZ_V3 ContentUpdation Fail: Content NOT FOUND - OnId: {}", root.onId);
			sanitizationlog.createLog(contentId, "Content Not found", root.categoryType, providerId, source);
			return existing;
		}

		if (!shouldMerge(existing.externalIds, updatedDate, contentId, providerId)) {
			Root mergedData = mergeData.merge(existing, root);
			Root updated = contentService.updateRoot(mergedData);
			if (updated == null) {
				logger.error("SZ_V3 ContentUpdation Fail: Root update failed - OnId: {}", root.onId);
				sanitizationlog.createLog(contentId, "Updation - Failed : " + existing.getId(), root.categoryType,
						providerId, source);
				return existing;
			}
			logger.info("SZ_V3 ContentUpdation Success: Content Root ONID: {}", updated.onId);
			sanitizationlog.createLog(contentId, "Updation - Successfull : " + updated.getId(), root.categoryType,
					providerId, source);
			return updated;
		}

		logger.info("SZ_V3 ContentUpdation Existed: Content Root ONID: {}", existing.onId);
		return existing;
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

}
