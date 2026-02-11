package com.onnet.onstream.prod.fetch.repo.EkWatcho;

import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.support.PageableExecutionUtils;

import com.onnet.onstream.prod.fetch.model.EkWatchoProdContents;

public class EkWatchoCustomRepositoryImpl implements EkWatchoCustomRepository {

	@Autowired
	MongoTemplate mongoTemplate;

	@Override
	public List<String> getDistinctContentObject() {
		return mongoTemplate.query(EkWatchoProdContents.class).distinct("contentObject.content_type").as(String.class)
				.all();

	}

	@Override
	public List<String> getUpdatedDistinctIdByContentObject(String type, Date startDate, Date endDate) {
		Query query = new Query();
		query.addCriteria(Criteria.where("contentObject.content_type").is(type));
		addDateRangeCriteria(query, startDate, endDate);
		return mongoTemplate.query(EkWatchoProdContents.class).distinct("_id").matching(query).as(String.class).all();
	}

	@Override
	public Page<EkWatchoProdContents> getUpdatedSeasonByIdPageable(String id, Date startDate, Date endDate,
			Pageable pageable) {

		Query query = new Query();
		query.addCriteria(Criteria.where("contentObject.parent_content_id").is(id).and("contentObject.content_type")
				.is("season"));
		addDateRangeCriteria(query, startDate, endDate);
		return executeQuery(query, pageable);
	}

	@Override
	public Page<EkWatchoProdContents> getUpdatedEpisodeByIdPageable(String id, Date startDate, Date endDate,
			Pageable pageable) {

		Query query = new Query();
		query.addCriteria(Criteria.where("contentObject.parent_content_id").is(id).and("contentObject.content_type")
				.is("episode"));
		addDateRangeCriteria(query, startDate, endDate);
		return executeQuery(query, pageable);
	}

	@Override
	public Page<EkWatchoProdContents> getUpdatedCatalogListPageable(String type, Date startDate, Date endDate,
			Pageable pageable) {

		Query query = new Query();
		query.addCriteria(Criteria.where("contentObject.content_type").is(type));
		addDateRangeCriteria(query, startDate, endDate);
		return executeQuery(query, pageable);
	}

	private void addDateRangeCriteria(Query query, Date startDate, Date endDate) {
		if (startDate != null && endDate != null) {
			query.addCriteria(Criteria.where("updatedDate").gte(startDate).lte(endDate));
		} else if (startDate != null) {
			query.addCriteria(Criteria.where("updatedDate").gte(startDate));
		} else if (endDate != null) {
			query.addCriteria(Criteria.where("updatedDate").lte(endDate));
		}
	}

	private Page<EkWatchoProdContents> executeQuery(Query query, Pageable pageable) {
		long count = mongoTemplate.count(Query.of(query).limit(-1), EkWatchoProdContents.class);
		query.with(pageable).allowDiskUse(true);
		List<EkWatchoProdContents> results = mongoTemplate.find(query, EkWatchoProdContents.class);
		return PageableExecutionUtils.getPage(results, pageable, () -> count);
	}

	@Override
	public Page<EkWatchoProdContents> getUpdatedEpisodeByIdPageable(String showId, String seasonId, Date startDate,
			Date endDate, Pageable pageable) {

		if ((showId == null || showId.isEmpty()) && (seasonId == null || seasonId.isEmpty())) {
			return new PageImpl<>(Collections.emptyList(), pageable, 0);
		}

		Query query = new Query();
		Criteria criteria = Criteria.where("contentObject.content_type").is("episode");
		if (showId != null && !showId.isEmpty() && seasonId != null && !seasonId.isEmpty()) {
			criteria = criteria.and("contentObject.parent_content_id").is(showId).and("contentObject.parent_content_id")
					.is(seasonId);
		} else if (showId != null && !showId.isEmpty()) {
			criteria = criteria.and("contentObject.parent_content_id").is(showId);
		} else if (seasonId != null && !seasonId.isEmpty()) {
			criteria = criteria.and("contentObject.parent_content_id").is(seasonId);
		}

		query.addCriteria(criteria);
		addDateRangeCriteria(query, startDate, endDate);

		return executeQuery(query, pageable);
	}

	@Override
	public List<EkWatchoProdContents> getSeasonList(String id) {

		Query query = new Query();
		query.addCriteria(Criteria.where("contentObject.parent_content_id").is(id).and("contentObject.content_type")
				.is("season"));
		return mongoTemplate.find(query, EkWatchoProdContents.class);
	}

}
