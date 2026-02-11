package com.onnet.onstream.util.model;

public class Metadata {

  private int pageNumber;

  private int pageSize;

  private int pageElementCount;

  private long totalElementCount;

  private int totalPageCount;

  private String sortBy;

  private String sortOrder;

  private String searchKeyword;

  public int getPageNumber() {
    return pageNumber;
  }

  public void setPageNumber(int pageNumber) {
    this.pageNumber = pageNumber;
  }

  public int getPageSize() {
    return pageSize;
  }

  public void setPageSize(int pageSize) {
    this.pageSize = pageSize;
  }

  public int getPageElementCount() {
    return pageElementCount;
  }

  public void setPageElementCount(int pageElementCount) {
    this.pageElementCount = pageElementCount;
  }

  public long getTotalElementCount() {
    return totalElementCount;
  }

  public void setTotalElementCount(long totalElementCount) {
    this.totalElementCount = totalElementCount;
  }

  public int getTotalPageCount() {
    return totalPageCount;
  }

  public void setTotalPageCount(int totalPageCount) {
    this.totalPageCount = totalPageCount;
  }

  public String getSortBy() {
    return sortBy;
  }

  public void setSortBy(String sortBy) {
    this.sortBy = sortBy;
  }

  public String getSortOrder() {
    return sortOrder;
  }

  public void setSortOrder(String sortOrder) {
    this.sortOrder = sortOrder;
  }

  public String getSearchKeyword() {
    return searchKeyword;
  }

  public void setSearchKeyword(String searchKeyword) {
    this.searchKeyword = searchKeyword;
  }

  public Metadata() {
  }

  public Metadata(int pageSize, String sortBy, String sortOrder) {
    this.pageSize = pageSize;
    this.sortBy = sortBy;
    this.sortOrder = sortOrder;
  }

  public Metadata(int pageSize, String sortBy, String sortOrder, String searchKeyword) {
    this.pageSize = pageSize;
    this.sortBy = sortBy;
    this.sortOrder = sortOrder;
    this.searchKeyword = searchKeyword;
  }

}