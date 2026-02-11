package com.onnet.onstream.prod.sanitize.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import com.onnet.onstream.prod.dto.AggregatorsVo;
import com.onnet.onstream.prod.dto.DescVo;
import com.onnet.onstream.prod.dto.MoreInfo;
import com.onnet.onstream.prod.dto.ProvidersVo;
import com.onnet.onstream.prod.sanitize.assets.SourceAssets;

@Document(collection = "prodEpisode")
@CompoundIndexes({
		@CompoundIndex(name = "unique_onSid_onId_epNo", def = "{'onSId': 1, 'onId': 1, 'epNo': 1}", unique = true) })
public class Episode {
	@Id
	public String id;
	public String onId;
	public String showTitle;
	public String title;
	public String primaryLanguage;
	public String desc;
	public Integer epNo;
	public Integer seasonNo;
	public List<DescVo> longDesc;
	public List<DescVo> shortDesc;
	public LocalDate releaseDate;
	public String releaseDateStr;
	public Integer year;
	public String ageRating;
	public Integer ageLimit;
	public Boolean adultContent;
	public Integer duration;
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

	public String getPrimaryLanguage() {
		return primaryLanguage;
	}

	public void setPrimaryLanguage(String primaryLanguage) {
		this.primaryLanguage = primaryLanguage;
	}

	public String getDesc() {
		return desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
	}

	public Integer getEpNo() {
		return epNo;
	}

	public void setEpNo(Integer epNo) {
		this.epNo = epNo;
	}

	public Integer getSeasonNo() {
		return seasonNo;
	}

	public void setSeasonNo(Integer seasonNo) {
		this.seasonNo = seasonNo;
	}

	public List<DescVo> getLongDesc() {
		return longDesc;
	}

	public void setLongDesc(List<DescVo> longDesc) {
		this.longDesc = longDesc;
	}

	public List<DescVo> getShortDesc() {
		return shortDesc;
	}

	public void setShortDesc(List<DescVo> shortDesc) {
		this.shortDesc = shortDesc;
	}

	public LocalDate getReleaseDate() {
		return releaseDate;
	}

	public void setReleaseDate(LocalDate releaseDate) {
		this.releaseDate = releaseDate;
	}

	public String getReleaseDateStr() {
		return releaseDateStr;
	}

	public void setReleaseDateStr(String releaseDateStr) {
		this.releaseDateStr = releaseDateStr;
	}

	public Integer getYear() {
		return year;
	}

	public void setYear(Integer year) {
		this.year = year;
	}

	public String getAgeRating() {
		return ageRating;
	}

	public void setAgeRating(String ageRating) {
		this.ageRating = ageRating;
	}

	public Integer getAgeLimit() {
		return ageLimit;
	}

	public void setAgeLimit(Integer ageLimit) {
		this.ageLimit = ageLimit;
	}

	public Boolean getAdultContent() {
		return adultContent;
	}

	public void setAdultContent(Boolean adultContent) {
		this.adultContent = adultContent;
	}

	public Integer getDuration() {
		return duration;
	}

	public void setDuration(Integer duration) {
		this.duration = duration;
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
