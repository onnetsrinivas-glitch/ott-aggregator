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

import com.onnet.onstream.prod.sanitize.model.Season;

@Repository
public class SeasonCustomRepoImpl implements SeasonCustomRepo {

	@Autowired
	private MongoTemplate mongoTemplate;

	private static final String COLLECTION = "seasonProd";

	private Page<Season> executePagedQuery(Criteria criteria, Pageable pageable) {
		Aggregation aggregation = Aggregation
				.newAggregation(Aggregation.match(criteria), Aggregation.sort(pageable.getSort()),
						Aggregation.skip(pageable.getOffset()), Aggregation.limit(pageable.getPageSize()))
				.withOptions(AggregationOptions.builder().allowDiskUse(true).build());

		AggregationResults<Season> results = mongoTemplate.aggregate(aggregation, COLLECTION, Season.class);
		List<Season> seasons = results.getMappedResults();
		long total = mongoTemplate.count(Query.query(criteria), COLLECTION);

		return new PageImpl<>(seasons, pageable, total);
	}

	@Override
	public Page<Season> findByOnIdAndLastUpdatedBetween(String onId, LocalDateTime startDate, LocalDateTime endDate,
			Pageable pageable) {
		Criteria criteria = Criteria.where("onId").is(onId).and("lastUpdated").gte(startDate).lte(endDate);
		return executePagedQuery(criteria, pageable);
	}

	@Override
	public Page<Season> findByOnIdAndLastUpdatedAfter(String onId, LocalDateTime startDate, Pageable pageable) {
		Criteria criteria = Criteria.where("onId").is(onId).and("lastUpdated").gt(startDate);
		return executePagedQuery(criteria, pageable);
	}

	@Override
	public Page<Season> findByOnIdAndLastUpdatedBefore(String onId, LocalDateTime endDate, Pageable pageable) {
		Criteria criteria = Criteria.where("onId").is(onId).and("lastUpdated").lt(endDate);
		return executePagedQuery(criteria, pageable);
	}

	@Override
	public Page<Season> findByOnId(String onId, Pageable pageable) {
		Criteria criteria = Criteria.where("onId").is(onId);
		return executePagedQuery(criteria, pageable);
	}

	@Override
	public Page<Season> findByLastUpdatedBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
		Criteria criteria = Criteria.where("lastUpdated").gte(startDate).lte(endDate);
		return executePagedQuery(criteria, pageable);
	}

	@Override
	public Page<Season> findByLastUpdatedAfter(LocalDateTime startDate, Pageable pageable) {
		Criteria criteria = Criteria.where("lastUpdated").gt(startDate);
		return executePagedQuery(criteria, pageable);
	}

	@Override
	public Page<Season> findByLastUpdatedBefore(LocalDateTime endDate, Pageable pageable) {
		Criteria criteria = Criteria.where("lastUpdated").lt(endDate);
		return executePagedQuery(criteria, pageable);
	}
}
