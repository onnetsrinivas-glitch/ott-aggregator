package com.onnet.onstream.prod.dto;

import java.util.List;
import java.util.Map;

import org.springframework.data.mongodb.core.mapping.DBRef;

import com.onnet.onstream.prod.sanitize.assets.AwardAsset;
import com.onnet.onstream.prod.sanitize.model.NetworkInfo;
import com.onnet.onstream.prod.sanitize.model.StudioInfo;

public class MoreInfo {

	public Integer runtimeMinutes;
	public Integer episodeRuntimeMinutes;
	public Map<Integer, String> seasons;
	public Integer numberOfSeasons;
	public Integer numberOfEpisodes;
	public Double budget;
	public Double revenue;
	public String currency;
	public List<AwardAsset> awards;
	public Double imdbRating;
	public Double tmdbRating;
	public Integer rottenTomatoesScore;
	public Integer metacriticScore;
	public Double popularity;
	public List<String> trivia;
	public List<String> goofs;
	public List<String> quotes;
	public List<DescVo> taglines;
	public Map<String, String> certifications;
	@DBRef(lazy = true)
	public List<StudioInfo> studio;
	@DBRef(lazy = true)
	public List<StudioInfo> productionCompanies;
	@DBRef(lazy = true)
	public List<NetworkInfo> networks;
	public List<String> filmingLocations;
	public Map<String, String> externalIds;

	public Integer getRuntimeMinutes() {
		return runtimeMinutes;
	}

	public void setRuntimeMinutes(Integer runtimeMinutes) {
		this.runtimeMinutes = runtimeMinutes;
	}

	public Integer getEpisodeRuntimeMinutes() {
		return episodeRuntimeMinutes;
	}

	public void setEpisodeRuntimeMinutes(Integer episodeRuntimeMinutes) {
		this.episodeRuntimeMinutes = episodeRuntimeMinutes;
	}

	public Map<Integer, String> getSeasons() {
		return seasons;
	}

	public void setSeasons(Map<Integer, String> seasons) {
		this.seasons = seasons;
	}

	public Integer getNumberOfSeasons() {
		return numberOfSeasons;
	}

	public void setNumberOfSeasons(Integer numberOfSeasons) {
		this.numberOfSeasons = numberOfSeasons;
	}

	public Integer getNumberOfEpisodes() {
		return numberOfEpisodes;
	}

	public void setNumberOfEpisodes(Integer numberOfEpisodes) {
		this.numberOfEpisodes = numberOfEpisodes;
	}

	public Double getBudget() {
		return budget;
	}

	public void setBudget(Double budget) {
		this.budget = budget;
	}

	public Double getRevenue() {
		return revenue;
	}

	public void setRevenue(Double revenue) {
		this.revenue = revenue;
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

	public List<AwardAsset> getAwards() {
		return awards;
	}

	public void setAwards(List<AwardAsset> awards) {
		this.awards = awards;
	}

	public Double getImdbRating() {
		return imdbRating;
	}

	public void setImdbRating(Double imdbRating) {
		this.imdbRating = imdbRating;
	}

	public Double getTmdbRating() {
		return tmdbRating;
	}

	public void setTmdbRating(Double tmdbRating) {
		this.tmdbRating = tmdbRating;
	}

	public Integer getRottenTomatoesScore() {
		return rottenTomatoesScore;
	}

	public void setRottenTomatoesScore(Integer rottenTomatoesScore) {
		this.rottenTomatoesScore = rottenTomatoesScore;
	}

	public Integer getMetacriticScore() {
		return metacriticScore;
	}

	public void setMetacriticScore(Integer metacriticScore) {
		this.metacriticScore = metacriticScore;
	}

	public Double getPopularity() {
		return popularity;
	}

	public void setPopularity(Double popularity) {
		this.popularity = popularity;
	}

	public List<String> getTrivia() {
		return trivia;
	}

	public void setTrivia(List<String> trivia) {
		this.trivia = trivia;
	}

	public List<String> getGoofs() {
		return goofs;
	}

	public void setGoofs(List<String> goofs) {
		this.goofs = goofs;
	}

	public List<String> getQuotes() {
		return quotes;
	}

	public void setQuotes(List<String> quotes) {
		this.quotes = quotes;
	}

	public List<DescVo> getTaglines() {
		return taglines;
	}

	public void setTaglines(List<DescVo> taglines) {
		this.taglines = taglines;
	}

	public Map<String, String> getCertifications() {
		return certifications;
	}

	public void setCertifications(Map<String, String> certifications) {
		this.certifications = certifications;
	}

	public List<StudioInfo> getStudio() {
		return studio;
	}

	public void setStudio(List<StudioInfo> studio) {
		this.studio = studio;
	}

	public List<StudioInfo> getProductionCompanies() {
		return productionCompanies;
	}

	public void setProductionCompanies(List<StudioInfo> productionCompanies) {
		this.productionCompanies = productionCompanies;
	}

	public List<NetworkInfo> getNetworks() {
		return networks;
	}

	public void setNetworks(List<NetworkInfo> networks) {
		this.networks = networks;
	}

	public List<String> getFilmingLocations() {
		return filmingLocations;
	}

	public void setFilmingLocations(List<String> filmingLocations) {
		this.filmingLocations = filmingLocations;
	}

	public Map<String, String> getExternalIds() {
		return externalIds;
	}

	public void setExternalIds(Map<String, String> externalIds) {
		this.externalIds = externalIds;
	}

}
