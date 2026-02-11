package com.onnet.onstream.util.model;

import java.util.List;

public class PageVO<T> {

  private Metadata metadata;

  private List<T> data;

  public Metadata getMetadata() {
    return metadata;
  }

  public void setMetadata(Metadata metadata) {
    this.metadata = metadata;
  }

  public List<T> getData() {
    return data;
  }

  public void setData(List<T> data) {
    this.data = data;
  }

  public PageVO() {
  }

  public PageVO(Metadata metadata) {
    this.metadata = metadata;
  }

}
