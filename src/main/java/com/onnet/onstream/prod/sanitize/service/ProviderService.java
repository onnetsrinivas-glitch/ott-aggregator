package com.onnet.onstream.prod.sanitize.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mongodb.DuplicateKeyException;
import com.onnet.onstream.prod.dto.ExternalIds;
import com.onnet.onstream.prod.sanitize.model.ProviderInfo;
import com.onnet.onstream.prod.sanitize.repo.ProviderRepo;
import com.onnet.onstream.util.helpers.SlugUtil;

@Service
public class ProviderService {

	private static final Logger logger = LoggerFactory.getLogger(ProviderService.class);

	private static final ObjectMapper mapper = new ObjectMapper();

	@Autowired
	private ProviderRepo providerRepo;

	@Autowired
	private RestTemplate restTemplate;

	public ProviderInfo saveProvider(ProviderInfo data) {
		try {
			logger.debug("Creating ProviderInfo for name: {}", data.getName());
			data.setCreatedAt(LocalDateTime.now());
			data.setUpdatedAt(LocalDateTime.now());
			ProviderInfo updated = providerRepo.save(data);
			logger.info("Created ProviderInfo for name: {}, id: {}", data.getName(), updated.getId());
			return updated;
		} catch (DuplicateKeyException e) {
			logger.warn("Duplicate advisory detected (race condition): {}", e.getMessage());
			return providerRepo.findByNameOrSlug(data.getName(), data.getSlug())
					.orElseThrow(() -> new RuntimeException("Failed to handle duplicate advisory"));
		}
	}

	public ProviderInfo getProvider(String id) {
		logger.debug("Fetching Provider with id: {}", id);
		return providerRepo.findById(id).map(Provider -> {
			logger.debug("Found Provider with id: {}", id);
			return Provider;
		}).orElseGet(() -> {
			logger.warn("Provider not found with id: {}", id);
			return null;
		});
	}

	public ProviderInfo updateProvider(String id, ProviderInfo data) {
		logger.info("Updating Provider with id: {}, new name: {}", id, data.getName());
		return providerRepo.findById(id).map(Provider -> {
			data.setUpdatedAt(LocalDateTime.now());
			ProviderInfo updated = providerRepo.save(data);
			logger.info("Updated Provider with id: {}", id);
			return updated;
		}).orElseGet(() -> {
			logger.warn("Provider not found for update with id: {}", id);
			return null;
		});
	}

	public void deleteProvider(String id) {
		logger.info("Deleting Provider with id: {}", id);
		providerRepo.findById(id).ifPresentOrElse(Provider -> {
			providerRepo.deleteById(id);
			logger.info("Deleted Provider with id: {}", id);
		}, () -> logger.warn("Provider not found for deletion with id: {}", id));
	}

	public Optional<ProviderInfo> getById(String id) {
		return providerRepo.findById(id);
	}

	public Optional<ProviderInfo> findByNameOrSlug(String name, String slug) {
		return providerRepo.findByNameOrSlug(name, slug);
	}

	public ProviderInfo getProviderByJwdbId(String id) {
		return providerRepo.findByExternalIdsJwdbId(id).orElse(null);
	}

	public ProviderInfo getProviderByTmdbId(String id) {
		return providerRepo.findByExternalIdsTmdbId(id).orElse(null);
	}

	public ProviderInfo getPrviderByOnnetId(String id) {
		return providerRepo.findByOnId(id).orElse(null);
	}

	public ProviderInfo createNewProvider(String name, String slug, String id, String sourceName, String url) {
		ProviderInfo provider = new ProviderInfo();
		provider.name = name;
		provider.slug = slug;

		if (id != null && !id.isEmpty()) {
			switch (sourceName) {
			case "onnet":
				provider.onUrl = url;
				provider.onId = id;
				break;
			case "jwdb":
				provider.externalIds = provider.externalIds == null ? new ExternalIds() : provider.externalIds;
				provider.externalIds.jwdbId = id;
				provider.imgUrl = url;
				provider.externalIds.jwdbUpdatedAt = LocalDateTime.now();
				break;
			case "tmdb":
				provider.externalIds = provider.externalIds == null ? new ExternalIds() : provider.externalIds;
				provider.externalIds.tmdbId = id;
				provider.imgUrl = url;
				provider.externalIds.tmdbUpdatedAt = LocalDateTime.now();
				break;
			default:
				break;
			}
		}
		return saveProvider(provider);
	}

	public ProviderInfo updateProvider(ProviderInfo provider, String id, String sourceName, String url) {
		if (id != null && !id.isEmpty()) {
			switch (sourceName) {
			case "onnet":
				provider.onId = id;
				provider.onUrl = verifyString(provider.onUrl, url);
				return updateProvider(provider.id, provider);
			case "jwdb":
				provider.externalIds = provider.externalIds == null ? new ExternalIds() : provider.externalIds;
				provider.externalIds.jwdbId = id;
				provider.externalIds.jwdbUpdatedAt = LocalDateTime.now();
				return updateProvider(provider.id, provider);
			case "tmdb":
				provider.externalIds = provider.externalIds == null ? new ExternalIds() : provider.externalIds;
				provider.externalIds.tmdbId = id;
				provider.externalIds.tmdbUpdatedAt = LocalDateTime.now();
				provider.imgUrl = verifyString(provider.imgUrl, url);
				return updateProvider(provider.id, provider);
			default:
				return provider;
			}
		}
		return provider;
	}

	private String verifyString(String existing, String newValue) {
		if (existing == null || existing.trim().isEmpty() || existing.startsWith("http://image.tmdb.org/t/p/")) {
			return newValue;
		}
		return existing;
	}

	public List<ProviderInfo> updateProviderByOnnet() {
		final String url = "https://sacms.onnetsystems.dev/sacms/providers/list";
		try {
			ResponseEntity<Object> response = restTemplate.getForEntity(url, Object.class);
			if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
				logger.warn("Non-successful response from URL {}: {}", url, response.getStatusCode());
				return Collections.emptyList();
			}
			return updateProvider(response.getBody());
		} catch (HttpClientErrorException | HttpServerErrorException e) {
			logger.error("HTTP error for URL {}: {}", url, e.getStatusCode(), e);
		} catch (Exception e) {
			logger.error("Unexpected error for URL {}: {}", url, e.getMessage(), e);
		}
		return Collections.emptyList();
	}

	private List<ProviderInfo> updateProvider(Object body) {
		JsonNode root = mapper.valueToTree(body);
		JsonNode data = root.path("data");

		if (data.isMissingNode() || !data.isArray()) {
			logger.warn("Missing or invalid 'data' node in response");
			return Collections.emptyList();
		}

		List<ProviderInfo> result = new ArrayList<>();
		for (JsonNode providerNode : data) {
			String id = providerNode.path("id").asText();
			String name = providerNode.path("providerName").asText();
			String logoUrl = providerNode.path("logoPath").asText();

			if (id.isEmpty() || name.isEmpty() || logoUrl.isEmpty()) {
				continue; // Skip incomplete records
			}

			String slug = SlugUtil.getSlug(name);
			ProviderInfo provider = getPrviderByOnnetId(id);
			if (provider == null) {
				provider = providerRepo.findByNameOrSlug(name, slug).orElse(null);
			}
			if (provider == null) {
				provider = createNewProvider(name, slug, id, "onnet", logoUrl);
			} else {
				provider.onId = id;
				provider.onUrl = logoUrl;
				provider = updateProvider(provider.id, provider);
			}

			if (provider != null) {
				result.add(provider);
			}
		}
		return result;
	}

}
