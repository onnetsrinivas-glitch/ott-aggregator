package com.onnet.onstream.common.exception;

import com.onnet.onstream.common.util.ResponseCode;
/**
 *
 * @author
 *
 */
public class ExternalServiceException extends RuntimeException {

    private ResponseCode responseCode;

    public ExternalServiceException(ResponseCode responseCode, Exception e) {
        super(e);
        this.responseCode = responseCode;
    }

    public ExternalServiceException(String errorMsg) {
        super(errorMsg);
        this.responseCode = ResponseCode.EXCEPTION_CONFERENCE;
    }

    public ExternalServiceException(ResponseCode responseCode) {
        super();
        this.responseCode = responseCode;
    }

	public ResponseCode getResponseCode() {
		return responseCode;
	}

	public void setResponseCode(ResponseCode responseCode) {
		this.responseCode = responseCode;
	}
}
