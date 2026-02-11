package com.onnet.onstream.prod.sanitize.repo;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.onnet.onstream.prod.sanitize.model.Episode;

public interface EpisodeCustomRepo {

	Page<Episode> findByLastUpdatedBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

	Page<Episode> findByLastUpdatedAfter(LocalDateTime startDate, Pageable pageable);

	Page<Episode> findByLastUpdatedBefore(LocalDateTime endDate, Pageable pageable);

	Page<Episode> findByOnSIdAndLastUpdatedBetween(String onSId, LocalDateTime startDate, LocalDateTime endDate,
			Pageable pageable);

	Page<Episode> findByOnSIdAndLastUpdatedAfter(String onSId, LocalDateTime startDate, Pageable pageable);

	Page<Episode> findByOnSIdAndLastUpdatedBefore(String onSId, LocalDateTime endDate, Pageable pageable);

	Page<Episode> findByOnSId(String onSId, Pageable pageable);

	Page<Episode> findAllEpisode(Pageable pageable);

}
