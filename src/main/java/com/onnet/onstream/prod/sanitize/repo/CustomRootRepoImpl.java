package com.onnet.onstream.prod.sanitize.repo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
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

import com.onnet.onstream.prod.sanitize.model.Root;

public class CustomRootRepoImpl implements CustomRootRepo {

	@Autowired
	private MongoTemplate mongoTemplate;

	private static final String COLLECTION = "rootProd";

//	@Override
//	public List<Root> findWithNullSafeDates(Integer contentType, List<String> alternativeTitles, LocalDate releaseDate,
//			String releaseDateStr, Integer year) {
//
//		Criteria criteria = new Criteria().and("contentType").is(contentType).and("alternativeTitle")
//				.in(alternativeTitles).orOperator(
//						new Criteria().andOperator(Criteria.where("releaseDate").exists(true),
//								Criteria.where("releaseDate").ne(null), Criteria.where("releaseDate").is(releaseDate)),
//						new Criteria().andOperator(Criteria.where("releaseDateStr").exists(true),
//								Criteria.where("releaseDateStr").ne(null),
//								Criteria.where("releaseDateStr").is(releaseDateStr)),
//						new Criteria().andOperator(Criteria.where("year").exists(true), Criteria.where("year").ne(null),
//								Criteria.where("year").is(year)));
//
//		return mongoTemplate.find(Query.query(criteria), Root.class);
//	}

	@Override
	public List<Root> findWithNullSafeDates(Integer contentType, List<String> alternativeTitles, LocalDate releaseDate,
			String releaseDateStr, Integer year) {

		if (alternativeTitles == null || alternativeTitles.isEmpty()) {
			return Collections.emptyList();
		}

		Criteria contentTypeCriteria = Criteria.where("contentType").is(contentType);

		Criteria titleMatchCriteria = new Criteria().orOperator(Criteria.where("title").in(alternativeTitles),
				Criteria.where("originalTitle").in(alternativeTitles),
				Criteria.where("alternativeTitle").in(alternativeTitles),
				Criteria.where("titles.value").in(alternativeTitles));

//		// Build the OR conditions for date fields
//		List<Criteria> orConditions = new ArrayList<>();
//
//		// ReleaseDate condition
//		if (releaseDate != null) {
//			orConditions.add(new Criteria().andOperator(Criteria.where("releaseDate").exists(true),
//					Criteria.where("releaseDate").ne(null), Criteria.where("releaseDate").is(releaseDate)));
//		}
//
//		// ReleaseDateStr condition
//		if (releaseDateStr != null) {
//			orConditions.add(new Criteria().andOperator(Criteria.where("releaseDateStr").exists(true),
//					Criteria.where("releaseDateStr").ne(null), Criteria.where("releaseDateStr").is(releaseDateStr)));
//		}
//
//		// Year condition
//		if (year != null) {
//			orConditions.add(new Criteria().andOperator(Criteria.where("year").exists(true),
//					Criteria.where("year").ne(null), Criteria.where("year").is(year)));
//		}
//
//		// Add OR conditions only if we have at least one
//		if (!orConditions.isEmpty()) {
//			criteria.orOperator(orConditions.toArray(new Criteria[0]));
//		} else {
//			// If all date fields are null, we should still match documents
//			// that have at least one of these fields existing but null
//			criteria.orOperator(Criteria.where("releaseDate").exists(true),
//					Criteria.where("releaseDateStr").exists(true), Criteria.where("year").exists(true));
//		}

		Query query = new Query(new Criteria().andOperator(contentTypeCriteria, titleMatchCriteria));

		return mongoTemplate.find(query, Root.class);
	}

	private Page<Root> executePagedQuery(Criteria criteria, Pageable pageable) {
		Aggregation aggregation = Aggregation
				.newAggregation(Aggregation.match(criteria), Aggregation.sort(pageable.getSort()),
						Aggregation.skip(pageable.getOffset()), Aggregation.limit(pageable.getPageSize()))
				.withOptions(AggregationOptions.builder().allowDiskUse(true).build());
		AggregationResults<Root> results = mongoTemplate.aggregate(aggregation, COLLECTION, Root.class);
		List<Root> episodes = results.getMappedResults();
		long total = mongoTemplate.count(Query.query(criteria), COLLECTION);

		return new PageImpl<>(episodes, pageable, total);
	}

	@Override
	public List<Integer> findDistinctContentType() {
		return mongoTemplate.query(Root.class).distinct("contentType").as(Integer.class).all();
	}

	@Override
	public List<Integer> findDistinctContentTypeBetween(LocalDateTime from, LocalDateTime to) {
		Query query = Query.query(Criteria.where("lastUpdated").gte(from).lte(to));
		return mongoTemplate.findDistinct(query, "contentType", Root.class, Integer.class);
	}

	@Override
	public List<Integer> findDistinctContentTypeAfter(LocalDateTime from) {
		Query query = Query.query(Criteria.where("lastUpdated").gte(from));
		return mongoTemplate.findDistinct(query, "contentType", Root.class, Integer.class);
	}

	@Override
	public List<Integer> findDistinctContentTypeBefore(LocalDateTime to) {
		Query query = Query.query(Criteria.where("lastUpdated").lte(to));
		return mongoTemplate.findDistinct(query, "contentType", Root.class, Integer.class);
	}

	@Override
	public Page<Root> findByLevelLessThanAndAtLeastOneNonEmpty(Integer level, Pageable pageable) {
		Criteria criteria = new Criteria().andOperator(Criteria.where("level").lt(level),
				new Criteria().orOperator(Criteria.where("providers").exists(true).ne(Collections.emptyList()),
						Criteria.where("aggregators").exists(true).ne(Collections.emptyList())));
		return executePagedQuery(criteria, pageable);
	}

	@Override
	public Page<Root> findByContentType(Integer contentType, Pageable pageable) {
		Criteria criteria = Criteria.where("contentType").is(contentType);
		return executePagedQuery(criteria, pageable);
	}

	@Override
	public Page<Root> findByContentTypeAndLastUpdatedBetween(Integer contentType, LocalDateTime from, LocalDateTime to,
			Pageable pageable) {
		Criteria criteria = Criteria.where("contentType").is(contentType).and("lastUpdated").gte(from).lte(to);
		return executePagedQuery(criteria, pageable);
	}

	@Override
	public Page<Root> findByContentTypeAndLastUpdatedBefore(Integer contentType, LocalDateTime before,
			Pageable pageable) {
		Criteria criteria = Criteria.where("contentType").is(contentType).and("lastUpdated").lt(before);
		return executePagedQuery(criteria, pageable);
	}

	@Override
	public Page<Root> findByContentTypeAndLastUpdatedAfter(Integer contentType, LocalDateTime after,
			Pageable pageable) {
		Criteria criteria = Criteria.where("contentType").is(contentType).and("lastUpdated").gt(after);
		return executePagedQuery(criteria, pageable);
	}

}
