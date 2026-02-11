package com.onnet.onstream.common.exception;

public class FileUploadException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  public FileUploadException() {
    super();
  }

  public FileUploadException(String msg) {
    super(msg);
  }
}