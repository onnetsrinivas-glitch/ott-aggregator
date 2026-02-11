package com.onnet.onstream.prod.dto;

import org.springframework.data.mongodb.core.mapping.DBRef;

import com.onnet.onstream.prod.sanitize.model.PersonInfo;

public class ContributorVo {

	@DBRef(lazy = true)
	public PersonInfo info;
	public String url;
	public String name;
	public String role;
	public Integer order;

	public ContributorVo() {
		super();
	}

	public ContributorVo(PersonInfo info, String url, String name, String role, Integer order) {
		super();
		this.info = info;
		this.url = url;
		this.name = name;
		this.role = role;
		this.order = order;
	}

	@Override
	public String toString() {
		return "ContributorVo [info=" + info + ", url=" + url + ", name=" + name + ", role=" + role + ", order=" + order
				+ "]";
	}

	public PersonInfo getInfo() {
		return info;
	}

	public void setInfo(PersonInfo info) {
		this.info = info;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public Integer getOrder() {
		return order;
	}

	public void setOrder(Integer order) {
		this.order = order;
	}

}
