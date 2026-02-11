package com.onnet.onstream.prod.fetch.repo.EkWatcho;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.onnet.onstream.prod.fetch.model.EkWatchoProdContents;

public interface EkWatchoCustomRepository {

	List<String> getDistinctContentObject();

	List<String> getUpdatedDistinctIdByContentObject(String type, Date startDate, Date endDate);

	Page<EkWatchoProdContents> getUpdatedSeasonByIdPageable(String id, Date start, Date end, Pageable pageable);

	Page<EkWatchoProdContents> getUpdatedEpisodeByIdPageable(String id, Date start, Date end, Pageable pageable);

	Page<EkWatchoProdContents> getUpdatedCatalogListPageable(String type, Date start, Date end, Pageable pageable);

	Page<EkWatchoProdContents> getUpdatedEpisodeByIdPageable(String showId, String seasonId, Date start, Date end,
			Pageable pageable);

	List<EkWatchoProdContents> getSeasonList(String id);

}
