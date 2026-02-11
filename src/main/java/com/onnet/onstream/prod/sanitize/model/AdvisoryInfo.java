package com.onnet.onstream.prod.sanitize.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "mediaAdvisoryType")
public class AdvisoryInfo {

	@Id
	public String id;
	private String name;
	private String slug;
	private String imgUrl;
	@CreatedDate
	public LocalDateTime createdAt;
	@LastModifiedDate
	public LocalDateTime updatedAt;

	public AdvisoryInfo(String id, String name, String slug, String imgUrl, LocalDateTime createdAt,
			LocalDateTime updatedAt) {
		super();
		this.id = id;
		this.name = name;
		this.slug = slug;
		this.imgUrl = imgUrl;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
	}

	public AdvisoryInfo() {
		super();
	}

	@Override
	public String toString() {
		return "AdvisoryInfo [id=" + id + ", name=" + name + ", slug=" + slug + ", imgUrl=" + imgUrl + ", createdAt="
				+ createdAt + ", updatedAt=" + updatedAt + "]";
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getSlug() {
		return slug;
	}

	public void setSlug(String slug) {
		this.slug = slug;
	}

	public String getImgUrl() {
		return imgUrl;
	}

	public void setImgUrl(String imgUrl) {
		this.imgUrl = imgUrl;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

}
