package com.onnet.onstream.common.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.onnet.onstream.common.util.ResponseCode;

/**
 *
 * @author
 *
 */
public class InvalidFieldException extends BaseException {

    /**
	 *
	 */
	private Logger log = LoggerFactory.getLogger(InvalidFieldException.class);
	private static final long serialVersionUID = 1L;

	public InvalidFieldException(ResponseCode responseCode) {
		super(responseCode);
        log.debug("In InvalidFieldException() ",  responseCode);
    }

    public InvalidFieldException(String msg) {
        super(msg);
    }

    public InvalidFieldException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
