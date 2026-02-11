package com.onnet.onstream.prod.sanitize.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.onnet.onstream.prod.sanitize.model.Season;

public interface SeasonRepo extends MongoRepository<Season, String>, SeasonCustomRepo {

	Optional<Season> findByOnIdAndSeasonNo(String onId, int seasonNo);

	Season findByExternalIdsImdbId(String imdbId);

	Season findByExternalIdsTmdbId(String tmdbId);

	Season findByExternalIdsTvdbId(String tvdbId);

	Season findByExternalIdsJwdbId(String jwdbId);

	Season findByExternalIdsProviderIdsIdIn(List<String> ids);

}
