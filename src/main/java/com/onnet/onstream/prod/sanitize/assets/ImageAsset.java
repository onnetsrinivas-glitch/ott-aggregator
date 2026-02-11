package com.onnet.onstream.prod.sanitize.assets;

public class ImageAsset {

	public String sourceImageId;
	public ImageType imageType;
	public ImageVariant variant;
	public Integer width;
	public Integer height;
	public String url;
	public String lang;
	public String country;
	public Double score;
	public Boolean primary;

	public enum ImageType {
		POSTER, BACKDROP, LOGO
	}

	public enum ImageVariant {
		PORTRAIT, LANDSCAPE, SQUARE, CIRCLE
	}

	private ImageAsset() {
		super();
	}

	private ImageAsset(String sourceImageId, ImageType imageType, ImageVariant variant, Integer width, Integer height,
			String url, String lang, String country, Double score, Boolean primary) {
		super();
		this.sourceImageId = sourceImageId;
		this.imageType = imageType;
		this.variant = variant;
		this.width = width;
		this.height = height;
		this.url = url;
		this.lang = lang;
		this.country = country;
		this.score = score;
		this.primary = primary;
	}

	public String getSourceImageId() {
		return sourceImageId;
	}

	public void setSourceImageId(String sourceImageId) {
		this.sourceImageId = sourceImageId;
	}

	public ImageType getImageType() {
		return imageType;
	}

	public void setImageType(ImageType imageType) {
		this.imageType = imageType;
	}

	public ImageVariant getVariant() {
		return variant;
	}

	public void setVariant(ImageVariant variant) {
		this.variant = variant;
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

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getLang() {
		return lang;
	}

	public void setLang(String lang) {
		this.lang = lang;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public Double getScore() {
		return score;
	}

	public void setScore(Double score) {
		this.score = score;
	}

	public Boolean getPrimary() {
		return primary;
	}

	public void setPrimary(Boolean primary) {
		this.primary = primary;
	}

}
