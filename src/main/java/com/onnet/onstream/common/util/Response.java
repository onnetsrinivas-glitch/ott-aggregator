package com.onnet.onstream.common.util;

import java.io.Serializable;
/**
 *
 * @author sridhar
 *
 * @param <T>
 */

public class Response<T> implements Serializable {

    /**
	 *
	 */
	private static final long serialVersionUID = 1L;

	private String status;

    private int statusCode;

    private String message;

    private String desc;

    private String debug;

    private String exception;

    private T data;

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public int getStatusCode() {
		return statusCode;
	}

	public void setStatusCode(int statusCode) {
		this.statusCode = statusCode;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public String getDesc() {
		return desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
	}

	public String getDebug() {
		return debug;
	}

	public void setDebug(String debug) {
		this.debug = debug;
	}

	public String getException() {
		return exception;
	}

	public void setException(String exception) {
		this.exception = exception;
	}

	public T getData() {
		return data;
	}

	public void setData(T data) {
		this.data = data;
	}
}
