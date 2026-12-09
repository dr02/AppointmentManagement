package com.flm.appointment.dto;

import java.time.LocalDateTime;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
		LocalDateTime timestamp, 
		int status, 
		String error, 
		String message, 
		String path, 
		String traceId, 
		Map<String, String> fieldErrors) {

}
