package com.onnet.onstream.security;

import static com.onnet.onstream.common.util.ResponseHelper.getSuccessResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.onnet.onstream.common.util.Response;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/onstream/auth")
public class AuthController {
	private Logger log = LoggerFactory.getLogger(this.getClass());

	@PostMapping("/login.on")
	public Response<Map<String, Object>> authenticateUser(@RequestBody String loginRequest, HttpServletRequest request)
			throws JsonParseException, JsonMappingException, IOException, JSONException {
		log.info("AuthController - authenticateUser");
		Response<Map<String, Object>> response = null;
		Map<String, Object> modelData = new HashMap<>();

		response = getSuccessResponse(modelData);
		return response;
	}

}