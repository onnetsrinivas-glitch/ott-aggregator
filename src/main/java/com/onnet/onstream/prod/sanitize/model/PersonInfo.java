package com.onnet.onstream.prod.sanitize.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import com.onnet.onstream.prod.sanitize.assets.PersonMore;

@Document(collection = "mediaPersonInfo")
public class PersonInfo {

	@Id
	public String id;
	public String name;
	public Integer gender;
	public String slug;
	public String imgUrl;
	public PersonMore moreInfo;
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

	public Integer getGender() {
		return gender;
	}

	public void setGender(Integer gender) {
		this.gender = gender;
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

	public PersonMore getMoreInfo() {
		return moreInfo;
	}

	public void setMoreInfo(PersonMore moreInfo) {
		this.moreInfo = moreInfo;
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
