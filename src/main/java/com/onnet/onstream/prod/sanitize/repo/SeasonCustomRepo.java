package com.onnet.onstream.prod.sanitize.repo;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.onnet.onstream.prod.sanitize.model.Season;

public interface SeasonCustomRepo {

	Page<Season> findByOnIdAndLastUpdatedBetween(String onId, LocalDateTime startDate, LocalDateTime endDate,
			Pageable pageable);

	Page<Season> findByOnIdAndLastUpdatedAfter(String onId, LocalDateTime startDate, Pageable pageable);

	Page<Season> findByOnIdAndLastUpdatedBefore(String onId, LocalDateTime endDate, Pageable pageable);

	Page<Season> findByOnId(String onId, Pageable pageable);

	Page<Season> findByLastUpdatedBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

	Page<Season> findByLastUpdatedAfter(LocalDateTime startDate, Pageable pageable);

	Page<Season> findByLastUpdatedBefore(LocalDateTime endDate, Pageable pageable);

}
