package com.onnet.onstream.prod.sanitize.model;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.onnet.onstream.prod.dto.AggregatorsVo;
import com.onnet.onstream.prod.dto.MoreInfo;
import com.onnet.onstream.prod.dto.ProvidersVo;
import com.onnet.onstream.prod.sanitize.assets.SourceAssets;

@Document(collection = "prodSeason")
public class Season {
	@Id
	public String id;
	public String onId;
	public String showId;
	public String showTitle;
	public String title;
	public Integer seasonNo;
	public String primaryLanguage;
	public List<SourceAssets> asstes;
	public List<ProvidersVo> providers;
	public List<AggregatorsVo> aggregators;
	public MoreInfo moreInfo;
	public LocalDateTime firstUpdated;
	public LocalDateTime lastUpdated;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getOnId() {
		return onId;
	}

	public void setOnId(String onId) {
		this.onId = onId;
	}

	public String getShowId() {
		return showId;
	}

	public void setShowId(String showId) {
		this.showId = showId;
	}

	public String getShowTitle() {
		return showTitle;
	}

	public void setShowTitle(String showTitle) {
		this.showTitle = showTitle;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public Integer getSeasonNo() {
		return seasonNo;
	}

	public void setSeasonNo(Integer seasonNo) {
		this.seasonNo = seasonNo;
	}

	public String getPrimaryLanguage() {
		return primaryLanguage;
	}

	public void setPrimaryLanguage(String primaryLanguage) {
		this.primaryLanguage = primaryLanguage;
	}

	public List<SourceAssets> getAsstes() {
		return asstes;
	}

	public void setAsstes(List<SourceAssets> asstes) {
		this.asstes = asstes;
	}

	public List<ProvidersVo> getProviders() {
		return providers;
	}

	public void setProviders(List<ProvidersVo> providers) {
		this.providers = providers;
	}

	public List<AggregatorsVo> getAggregators() {
		return aggregators;
	}

	public void setAggregators(List<AggregatorsVo> aggregators) {
		this.aggregators = aggregators;
	}

	public MoreInfo getMoreInfo() {
		return moreInfo;
	}

	public void setMoreInfo(MoreInfo moreInfo) {
		this.moreInfo = moreInfo;
	}

	public LocalDateTime getFirstUpdated() {
		return firstUpdated;
	}

	public void setFirstUpdated(LocalDateTime firstUpdated) {
		this.firstUpdated = firstUpdated;
	}

	public LocalDateTime getLastUpdated() {
		return lastUpdated;
	}

	public void setLastUpdated(LocalDateTime lastUpdated) {
		this.lastUpdated = lastUpdated;
	}

}
