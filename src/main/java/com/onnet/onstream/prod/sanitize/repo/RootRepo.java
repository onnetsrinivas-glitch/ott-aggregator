package com.onnet.onstream.prod.sanitize.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.onnet.onstream.prod.sanitize.model.Root;

public interface RootRepo extends MongoRepository<Root, String>, CustomRootRepo {

	boolean existsByOnId(String onId);

	Root findByContentTypeAndExternalIdsProviderIdsIdIn(Integer contentType, List<String> ids);

	Root findByContentTypeAndExternalIdsJwdbId(Integer contentType, String id);

	Root findByContentTypeAndExternalIdsImdbId(Integer contentType, String id);

	Root findByContentTypeAndExternalIdsTvdbId(Integer contentType, String id);

	Root findByContentTypeAndExternalIdsTmdbId(Integer contentType, String id);

	Optional<Root> findByOnId(String onId);

	Optional<Root> findByIdOrOnId(String id, String onId);

}
