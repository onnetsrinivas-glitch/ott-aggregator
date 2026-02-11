package com.onnet.onstream.prod.sanitize.assets;

public class VideoAsset {

	public String sourceVideoId;
	public VideoType type;
	public String url;
	public String thumbnailUrl;
	public Integer duration;
	public Integer width;
	public Integer height;
	public String language;
	public String country;
	public Boolean official;
	public Boolean primary;

	public enum VideoType {
		TRAILER, CLIP, TEASER, FEATURETTE
	}

	private VideoAsset() {
		super();
	}

	private VideoAsset(String sourceVideoId, VideoType type, String url, String thumbnailUrl, Integer duration,
			Integer width, Integer height, String language, String country, Boolean official, Boolean primary) {
		super();
		this.sourceVideoId = sourceVideoId;
		this.type = type;
		this.url = url;
		this.thumbnailUrl = thumbnailUrl;
		this.duration = duration;
		this.width = width;
		this.height = height;
		this.language = language;
		this.country = country;
		this.official = official;
		this.primary = primary;
	}

	public String getSourceVideoId() {
		return sourceVideoId;
	}

	public void setSourceVideoId(String sourceVideoId) {
		this.sourceVideoId = sourceVideoId;
	}

	public VideoType getType() {
		return type;
	}

	public void setType(VideoType type) {
		this.type = type;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getThumbnailUrl() {
		return thumbnailUrl;
	}

	public void setThumbnailUrl(String thumbnailUrl) {
		this.thumbnailUrl = thumbnailUrl;
	}

	public Integer getDuration() {
		return duration;
	}

	public void setDuration(Integer duration) {
		this.duration = duration;
	}

	public Integer getWidth() {
		return width;
	}

	public void setWidth(Integer width) {
		this.width = width;
	}

	public Integer getHeight() {
		return height;
	}

	public void setHeight(Integer height) {
		this.height = height;
	}

	public String getLanguage() {
		return language;
	}

	public void setLanguage(String language) {
		this.language = language;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public Boolean getOfficial() {
		return official;
	}

	public void setOfficial(Boolean official) {
		this.official = official;
	}

	public Boolean getPrimary() {
		return primary;
	}

	public void setPrimary(Boolean primary) {
		this.primary = primary;
	}

}
