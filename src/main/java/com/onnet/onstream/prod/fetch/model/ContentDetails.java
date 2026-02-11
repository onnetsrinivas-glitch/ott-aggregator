package com.onnet.onstream.prod.fetch.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ContentDetails<T> {

	public T content;
	public T season;
	public List<T> seasons;
	public T episode;

	public T getContent() {
		return content;
	}

	public void setContent(T content) {
		this.content = content;
	}

	public T getSeason() {
		return season;
	}

	public List<T> getSeasons() {
		return seasons;
	}

	public void setSeasons(List<T> seasons) {
		this.seasons = seasons;
	}

	public void setSeason(T season) {
		this.season = season;
	}

	public T getEpisode() {
		return episode;
	}

	public void setEpisode(T episode) {
		this.episode = episode;
	}

}
