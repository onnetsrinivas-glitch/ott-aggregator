package com.onnet.onstream.prod.sanitize.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOptions;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import com.onnet.onstream.prod.sanitize.model.Episode;

@Repository
public class EpisodeCustomRepoImpl implements EpisodeCustomRepo {

	@Autowired
	private MongoTemplate mongoTemplate;

	private static final String COLLECTION = "episodeProd";

	private Page<Episode> executePagedQuery(Criteria criteria, Pageable pageable) {
		Aggregation aggregation = Aggregation
				.newAggregation(Aggregation.match(criteria), Aggregation.sort(pageable.getSort()),
						Aggregation.skip(pageable.getOffset()), Aggregation.limit(pageable.getPageSize()))
				.withOptions(AggregationOptions.builder().allowDiskUse(true).build());
		AggregationResults<Episode> results = mongoTemplate.aggregate(aggregation, COLLECTION, Episode.class);
		List<Episode> episodes = results.getMappedResults();
		long total = mongoTemplate.count(Query.query(criteria), COLLECTION);

		return new PageImpl<>(episodes, pageable, total);
	}

	@Override
	public Page<Episode> findByLastUpdatedBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
		Criteria criteria = Criteria.where("lastUpdated").gte(startDate).lte(endDate);
		return executePagedQuery(criteria, pageable);
	}

	@Override
	public Page<Episode> findByLastUpdatedAfter(LocalDateTime startDate, Pageable pageable) {
		Criteria criteria = Criteria.where("lastUpdated").gte(startDate);
		return executePagedQuery(criteria, pageable);
	}

	@Override
	public Page<Episode> findByLastUpdatedBefore(LocalDateTime endDate, Pageable pageable) {
		Criteria criteria = Criteria.where("lastUpdated").lte(endDate);
		return executePagedQuery(criteria, pageable);
	}

	@Override
	public Page<Episode> findByOnSIdAndLastUpdatedBetween(String onSId, LocalDateTime startDate, LocalDateTime endDate,
			Pageable pageable) {
		Criteria criteria = Criteria.where("onSId").is(onSId).and("lastUpdated").gte(startDate).lte(endDate);
		return executePagedQuery(criteria, pageable);
	}

	@Override
	public Page<Episode> findByOnSIdAndLastUpdatedAfter(String onSId, LocalDateTime startDate, Pageable pageable) {
		Criteria criteria = Criteria.where("onSId").is(onSId).and("lastUpdated").gte(startDate);
		return executePagedQuery(criteria, pageable);
	}

	@Override
	public Page<Episode> findByOnSIdAndLastUpdatedBefore(String onSId, LocalDateTime endDate, Pageable pageable) {
		Criteria criteria = Criteria.where("onSId").is(onSId).and("lastUpdated").lte(endDate);
		return executePagedQuery(criteria, pageable);
	}

	@Override
	public Page<Episode> findByOnSId(String onSId, Pageable pageable) {
		Criteria criteria = Criteria.where("onSId").is(onSId);
		return executePagedQuery(criteria, pageable);
	}

	@Override
	public Page<Episode> findAllEpisode(Pageable pageable) {
		Criteria criteria = new Criteria();
		return executePagedQuery(criteria, pageable);
	}
}
