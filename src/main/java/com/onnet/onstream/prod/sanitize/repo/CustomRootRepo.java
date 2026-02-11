package com.onnet.onstream.prod.sanitize.repo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Query;

import com.onnet.onstream.prod.sanitize.model.Root;

public interface CustomRootRepo {

	List<Root> findWithNullSafeDates(Integer contentType, List<String> alternativeTitles, LocalDate releaseDate,
			String releaseDateStr, Integer year);

	List<Integer> findDistinctContentType();

	List<Integer> findDistinctContentTypeBetween(LocalDateTime from, LocalDateTime to);

	List<Integer> findDistinctContentTypeAfter(LocalDateTime from);

	List<Integer> findDistinctContentTypeBefore(LocalDateTime to);

	@Query("{'level': { $lt: ?0 }, $or: [  { 'providers': { $exists: true, $ne: [] } }, { 'aggregators': { $exists: true, $ne: [] } }]}")
	Page<Root> findByLevelLessThanAndAtLeastOneNonEmpty(Integer level, Pageable pageable);

	Page<Root> findByContentType(Integer contentType, Pageable pageable);

	Page<Root> findByContentTypeAndLastUpdatedBetween(Integer contentType, LocalDateTime from, LocalDateTime to,
			Pageable pageable);

	Page<Root> findByContentTypeAndLastUpdatedBefore(Integer contentType, LocalDateTime before, Pageable pageable);

	Page<Root> findByContentTypeAndLastUpdatedAfter(Integer contentType, LocalDateTime after, Pageable pageable);

}
