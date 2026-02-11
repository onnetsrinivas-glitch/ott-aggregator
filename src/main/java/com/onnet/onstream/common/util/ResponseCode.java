package com.onnet.onstream.common.util;

import java.util.Map;

import com.google.common.collect.ImmutableMap;

/**
 *
 * @author sridhar
 */
public enum ResponseCode {

	// UNAUTHORIZED_CONTENT_ACCESS(1000, "FAIL", "User is not authorized to access
	// this content."),

	FAIL(500, "FAIL", "Internal Server Error"), NO_TAGS_INFO_PASSED(400, "No tags info passed...", "Bad request"),
	NO_ASSET_INFO_PASSED(400, "No asset info passed...", "Bad request"),
	NO_CATEGORY_INFO_PASSED(400, "No category info passed...", "Bad request"),
	NO_SERIES_INFO_PASSED(400, "No series info passed...", "Bad request"),
	NO_SEASON_INFO_PASSED(400, "No season info passed...", "Bad request"),
	NO_CHANNEL_INFO_PASSED(400, "No channel info passed...", "Bad request"),
	NO_ADMIN_INFO_PASSED(400, "No admin info passed...", "Bad request"),
	NO_SUBSCRIBER_INFO_PASSED(400, "No subscriber info passed...", "Bad request"),
	NO_MENU_INFO_PASSED(400, "No menu info passed...", "Bad request"),
	NO_PROFILE_INFO_PASSED(400, "No profile info passed...", "Bad request"),
	NO_PRESET_INFO_PASSED(400, "No preset info passed...", "Bad request"),
	INVALID_USER_LOGIN(1006, "Invalid credentials", "Invalid credentials"),
	NO_STREAM_APPROVAL_INFO_PASSED(400, "No asset info passed...", "Bad request"),

	// NO_ORDER_ID_PASSED(1039, "No order id passed", "No order id passed"),

	// BAD_REQUEST(1094, "request body missing", "request body missing"),

	SUCCESS(200, "SUCCESS", "Transaction successful!"),

	JSON_PARSER_ERROR(1000, "JsonParseException", "Json Parser Exception"),
	JSON_MAPPING_ERROR(1001, "JsonMappingException", "Json Mapping Exception"),
	IO_EXCEPTION_ERROR(1002, "IOException", "IO Exception"),
	NO_USER_ID_PASSED(1013, "No user id passed", "No user id passed"),
	NO_OTP_PASSED(1014, "No otp passed...", "No otp passed...."),
	NO_GROUP_ID_PASSED(1083, "invalid group id found...", "invalid group id found. group id must be valid"),
	INVALID_DATA_FORMAT(1149, "FAIL", "Please check the data format"),
	INCORRECT_JSON_FORMAT(1001, "Json request seems to be malformed.",
			"Json request seems to be malformed." + "Please give it a try again!"),
	DUPLICATE_TITLE_FOUND(5001, "DuplicateAssetException", "Duplicate asset not allowed"),
	PASSWORD_NOT_FOUND(1082, "Current password does not match", "Password does not match"),
	EXCEPTION_CONFERENCE(1098, "Service exception while execution", "Failure creating new conference"),
	SC_UNAUTHORIZED(1099, "Responding with unauthorized error.",
			"Sorry, You're not authorized to access this resource."),
	UNSUCCESSFULL_SUBSCRIPTION(2001, "Responding with subscription error.", "Sorry, Subscription Unsuccessful"),
	TOKEN_GENRATION(2002, "Responding with token error.", "Sorry, Token invalid"),
	USER_NOT_FOUND(2003, "Responding with user validation error.", "Sorry, User Not Found"),
	Content_Not_Found(2004, "Responding for content List.", "Sorry, Content Not Found"),
	NO_CONTENT_INFO_PASSED(2005, "Responding for content List.", "Sorry, Content ID Not Found"),
	Category_not_found(2006, "Responding for category.", "Sorry, category Not Found");

	public static final Map<String, ResponseCode> FIELD_NULL_ERROR_MAP = createFieldNullErrorMap();
	private final int code;
	private final String desc;
	private final String message;

	ResponseCode(int code, String desc, String message) {

		this.code = code;
		this.desc = desc;
		this.message = message;

	}

	private static Map<String, ResponseCode> createFieldNullErrorMap() {
		return ImmutableMap.<String, ResponseCode>builder().put("userId", NO_USER_ID_PASSED).put("otp", NO_OTP_PASSED)
				.put("groupId", NO_GROUP_ID_PASSED).build();
	}

	public int getCode() {
		return code;
	}

	public String getDesc() {
		return desc;
	}

	public String getMessage() {
		return message;
	}

	/*
	 * public static void main(String args[]) {
	 * System.out.println(ResponseCode.SUCCESS.getMessage()); }
	 */

}
