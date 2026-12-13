package com.flm.appointment.config;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import feign.Response;
import feign.codec.ErrorDecoder;

public class CustomFeignErrorDecoder implements ErrorDecoder{
	
	private final ErrorDecoder defaultDecoder = new Default(); 

	@Override
	public Exception decode(String methodKey, Response response) {
		HttpStatus status = HttpStatus.resolve(response.status());
		
		if(status == HttpStatus.NOT_FOUND) return new ResponseStatusException(HttpStatus.NOT_FOUND, "Requested resource is not found in the downstream service");
		if(status == HttpStatus.SERVICE_UNAVAILABLE || status == HttpStatus.BAD_GATEWAY) return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Downstream service is temporarily unavailable");
		if(status == HttpStatus.FORBIDDEN || status == HttpStatus.UNAUTHORIZED) return new ResponseStatusException(status, "Unauthorized inter-service request");
		
		return defaultDecoder.decode(methodKey, response);
	}

}
