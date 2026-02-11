package com.onnet.onstream.common.exception;

import com.onnet.onstream.common.util.ResponseCode;
/**
 *
 * @author
 *
 */
public class UnauthorizedAccessException extends BaseException {

    public UnauthorizedAccessException(ResponseCode responseCode) {
        super(responseCode);
    }

    public UnauthorizedAccessException(String message, ResponseCode responseCode) {
        super(message, responseCode);
    }
}
