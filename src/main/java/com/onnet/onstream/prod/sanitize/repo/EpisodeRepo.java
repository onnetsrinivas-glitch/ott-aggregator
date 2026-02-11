package com.onnet.onstream.prod.sanitize.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.onnet.onstream.prod.sanitize.model.Episode;

public interface EpisodeRepo extends MongoRepository<Episode, String>, EpisodeCustomRepo {

	Optional<Episode> findByOnIdAndOnSIdAndEpNo(String onId, String onSId, Integer epNo);

	Episode findByExternalIdsImdbId(String imdbId);

	Episode findByExternalIdsTmdbId(String tmdbId);

	Episode findByExternalIdsTvdbId(String tvdbId);

	Episode findByExternalIdsJwdbId(String jwdbId);

	Episode findByExternalIdsProviderIdsIdIn(List<String> ids);

}
