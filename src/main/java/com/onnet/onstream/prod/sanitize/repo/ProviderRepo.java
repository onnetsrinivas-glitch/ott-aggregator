package com.onnet.onstream.prod.sanitize.repo;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.onnet.onstream.prod.sanitize.model.ProviderInfo;

@Repository
public interface ProviderRepo extends MongoRepository<ProviderInfo, String> {

	Optional<ProviderInfo> findByNameOrSlug(String name, String slug);

	Optional<ProviderInfo> findByExternalIdsTmdbId(String id);

	Optional<ProviderInfo> findByOnId(String onId);

	Optional<ProviderInfo> findByExternalIdsJwdbId(String id);
}
