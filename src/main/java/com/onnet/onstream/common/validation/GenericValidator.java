package com.onnet.onstream.common.validation;

import static java.util.Objects.isNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.onnet.onstream.common.exception.InvalidFieldException;
import com.onnet.onstream.common.util.ResponseCode;

@Component
public class GenericValidator {

	private static Logger log = LoggerFactory.getLogger(GenericValidator.class);
   // private static final String PHONE_NUMBER_REGEX = "^([0-9\\(\\)\\/\\+]*)$";

    public static void validateNotNull(Object object, ResponseCode responseCode) {
    	//log.info("validateNotNull method called.......");
    	log.debug("Input object in validator ", object, responseCode);
        if (isNull(object)) {
        	// if (object != null) {
        	//log.debug("  if (isNull(object)).................. ");
            throw new InvalidFieldException(responseCode);
        }
    }

	/*
	 * public static void validateAuthorizedContentAccess(@NotNull User user, long
	 * userReferenceId) { if (!Objects.equals(user.getUserId(), userReferenceId)) {
	 * throw new
	 * UnauthorizedAccessException(ResponseCode.UNAUTHORIZED_CONTENT_ACCESS); } }
	 *
	 * public static void validateAuthorizedParticipantContentAccess(@NotNull User
	 * user, long userReferenceId) { if (!Objects.equals(user.getUserId(),
	 * userReferenceId)) { throw new
	 * UnauthorizedAccessException(ResponseCode.UNAUTHORIZED_CONTENT_ACCESS); } }
	 */

    public static void validateIllegalFieldState(boolean state, ResponseCode responseCode) {
        if (!state) {
            throw new InvalidFieldException(responseCode);
        }
    }

	/*
	 * public void validatePhoneNumber(@NotNull String phoneNumber) { String
	 * trimmedPhoneNumber = phoneNumber.trim(); if
	 * (trimmedPhoneNumber.startsWith("+")) { trimmedPhoneNumber =
	 * trimmedPhoneNumber.substring(1); } if
	 * (StringUtils.isEmpty(trimmedPhoneNumber) ||
	 * !trimmedPhoneNumber.matches(PHONE_NUMBER_REGEX)) { throw new
	 * InvalidPhoneNumberException(ResponseCode.INVALID_PHONE); } }
	 */

}
