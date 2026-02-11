package com.onnet.onstream.common.exception;

import com.onnet.onstream.common.util.ResponseCode;

public class PasswordNotFoundException extends BaseException {

	public PasswordNotFoundException(ResponseCode responseCode) {
        super(responseCode);
    }

    public PasswordNotFoundException(ResponseCode responseCode, String errorMessage) {
        super(responseCode);
    }

}
