package com.onnet.onstream.common.exception;

import com.onnet.onstream.common.util.ResponseCode;
/**
 *
 * @author
 *
 */
public class NoRecordExistsException extends RuntimeException {

    private ResponseCode responseCode;


    public NoRecordExistsException(ResponseCode responseCode) {
        super();
        this.responseCode = responseCode;
    }

    public NoRecordExistsException(String msg) {
        super(msg);
    }

	public ResponseCode getResponseCode() {
		return responseCode;
	}

	public void setResponseCode(ResponseCode responseCode) {
		this.responseCode = responseCode;
	}
}
