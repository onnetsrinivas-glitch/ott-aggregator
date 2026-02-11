package com.onnet.onstream.prod.sanitize.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import com.onnet.onstream.prod.dto.AggregatorsVo;
import com.onnet.onstream.prod.dto.ContributorVo;
import com.onnet.onstream.prod.dto.DescVo;
import com.onnet.onstream.prod.dto.MoreInfo;
import com.onnet.onstream.prod.dto.ProvidersVo;
import com.onnet.onstream.prod.sanitize.assets.SourceAssets;

@Document(collection = "prodRoot")
public class Root {

	@Id
	public String id; // level1
	@Indexed(unique = true)
	public String onId; // level1
	public String title; // level1
	public String originalTitle; // level1
	public String desc; // level1
	public List<String> alternativeTitle;
	public List<DescVo> titles;
	public String primaryLanguage; // level2
	public Integer contentType; // level1
	public String categoryType; // level1
	public String releaseDateStr; // level2
	public LocalDate releaseDate; // level2
	public Integer year; // level1
	public List<SourceAssets> asstes; // level3

	@DBRef(lazy = true)
	public List<GenreInfo> genre; // level1

	@DBRef(lazy = true)
	public List<AdvisoryInfo> advisoryTags; // level2

	public List<DescVo> longDesc; // level2
	public List<DescVo> shortDesc; // level2
	public List<String> searchTags; // level3
	public List<DescVo> tagLines; // level3
	public List<ContributorVo> cast; // level2 - 5 Max || level3 all
	public List<ContributorVo> director; // level2 - 1 Max || level3 all
	public List<ContributorVo> crew; // level3
	public List<String> country; // level2
	public List<ProvidersVo> providers;
	public List<AggregatorsVo> aggregators;
	public MoreInfo moreInfo; // level3
	public Integer duration; // level2
	public String ageRating; // level1
	public Integer ageLimit; // level1
	public Boolean isActive;
	public LocalDateTime firstUpdated; // backendUse
	public LocalDateTime lastUpdated; // backendUse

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

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getOriginalTitle() {
		return originalTitle;
	}

	public void setOriginalTitle(String originalTitle) {
		this.originalTitle = originalTitle;
	}

	public String getDesc() {
		return desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
	}

	public List<String> getAlternativeTitle() {
		return alternativeTitle;
	}

	public void setAlternativeTitle(List<String> alternativeTitle) {
		this.alternativeTitle = alternativeTitle;
	}

	public List<DescVo> getTitles() {
		return titles;
	}

	public void setTitles(List<DescVo> titles) {
		this.titles = titles;
	}

	public String getPrimaryLanguage() {
		return primaryLanguage;
	}

	public void setPrimaryLanguage(String primaryLanguage) {
		this.primaryLanguage = primaryLanguage;
	}

	public Integer getContentType() {
		return contentType;
	}

	public void setContentType(Integer contentType) {
		this.contentType = contentType;
	}

	public String getCategoryType() {
		return categoryType;
	}

	public void setCategoryType(String categoryType) {
		this.categoryType = categoryType;
	}

	public String getReleaseDateStr() {
		return releaseDateStr;
	}

	public void setReleaseDateStr(String releaseDateStr) {
		this.releaseDateStr = releaseDateStr;
	}

	public LocalDate getReleaseDate() {
		return releaseDate;
	}

	public void setReleaseDate(LocalDate releaseDate) {
		this.releaseDate = releaseDate;
	}

	public Integer getYear() {
		return year;
	}

	public void setYear(Integer year) {
		this.year = year;
	}

	public List<SourceAssets> getAsstes() {
		return asstes;
	}

	public void setAsstes(List<SourceAssets> asstes) {
		this.asstes = asstes;
	}

	public List<GenreInfo> getGenre() {
		return genre;
	}

	public void setGenre(List<GenreInfo> genre) {
		this.genre = genre;
	}

	public List<AdvisoryInfo> getAdvisoryTags() {
		return advisoryTags;
	}

	public void setAdvisoryTags(List<AdvisoryInfo> advisoryTags) {
		this.advisoryTags = advisoryTags;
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

	public List<String> getSearchTags() {
		return searchTags;
	}

	public void setSearchTags(List<String> searchTags) {
		this.searchTags = searchTags;
	}

	public List<DescVo> getTagLines() {
		return tagLines;
	}

	public void setTagLines(List<DescVo> tagLines) {
		this.tagLines = tagLines;
	}

	public List<ContributorVo> getCast() {
		return cast;
	}

	public void setCast(List<ContributorVo> cast) {
		this.cast = cast;
	}

	public List<ContributorVo> getDirector() {
		return director;
	}

	public void setDirector(List<ContributorVo> director) {
		this.director = director;
	}

	public List<ContributorVo> getCrew() {
		return crew;
	}

	public void setCrew(List<ContributorVo> crew) {
		this.crew = crew;
	}

	public List<String> getCountry() {
		return country;
	}

	public void setCountry(List<String> country) {
		this.country = country;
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

	public Integer getDuration() {
		return duration;
	}

	public void setDuration(Integer duration) {
		this.duration = duration;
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

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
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
