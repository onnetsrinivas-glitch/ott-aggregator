package com.onnet.onstream.common.exception;

import com.onnet.onstream.common.util.ResponseCode;
/**
 *
 * @author
 *
 */
public class DataFormatException extends BaseException {

    public DataFormatException(ResponseCode responseCode) {
        super(responseCode);
    }

    public DataFormatException(ResponseCode responseCode, String errorMessage) {
        super(responseCode);
    }

}
