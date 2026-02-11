package com.onnet.onstream.security;

import java.util.Optional;

public class ContentRequest {
	private int pageNo;
	private Optional<String> sortOrder = Optional.empty();
	private Optional<String> sortBy = Optional.empty();
	private Optional<Integer> pageSize = Optional.empty();
	private Optional<String> title = Optional.empty();

	public int getPageNo() {
		return pageNo;
	}

	public void setPageNo(int pageNo) {
		this.pageNo = pageNo;
	}

	public Optional<String> getSortOrder() {
		return sortOrder;
	}

	public void setSortOrder(Optional<String> sortOrder) {
		this.sortOrder = sortOrder;
	}

	public Optional<String> getSortBy() {
		return sortBy;
	}

	public void setSortBy(Optional<String> sortBy) {
		this.sortBy = sortBy;
	}

	public Optional<Integer> getPageSize() {
		return pageSize;
	}

	public void setPageSize(Optional<Integer> pageSize) {
		this.pageSize = pageSize;
	}

	public Optional<String> getTitle() {
		return title;
	}

	public void setTitle(Optional<String> title) {
		this.title = title;
	}

}
