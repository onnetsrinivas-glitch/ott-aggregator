package com.onnet.onstream.common.exception;

import com.onnet.onstream.common.util.ResponseCode;

/**
 *
 * @author
 *
 */
public class BaseException extends RuntimeException {

    private ResponseCode responseCode;

    public BaseException(ResponseCode responseCode) {
        super();
        this.responseCode = responseCode;
    }

    public BaseException(ResponseCode responseCode, Throwable throwable) {
        super(throwable);
        this.responseCode = responseCode;
    }

    public BaseException(String message, Throwable cause) {
        super(message, cause);
    }

    public BaseException(String message) {
        super(message);
    }

    public BaseException(String message, ResponseCode responseCode) {
        super(message);
        this.responseCode = responseCode;
    }

	public ResponseCode getResponseCode() {
		return responseCode;
	}

	public void setResponseCode(ResponseCode responseCode) {
		this.responseCode = responseCode;
	}
}
