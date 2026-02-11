package com.onnet.onstream.prod.sanitize.model;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import com.onnet.onstream.prod.sanitize.assets.SourceAssets;

@Document(collection = "providerInfo")
public class ProviderInfo {

	@Id
	public String id;
	public String name;
	public String onId;
	public String slug;
	public String imgUrl;
	public List<SourceAssets> assets;

	@CreatedDate
	public LocalDateTime createdAt;

	@LastModifiedDate
	public LocalDateTime updatedAt;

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

	public String getOnId() {
		return onId;
	}

	public void setOnId(String onId) {
		this.onId = onId;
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

	public List<SourceAssets> getAssets() {
		return assets;
	}

	public void setAssets(List<SourceAssets> assets) {
		this.assets = assets;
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
