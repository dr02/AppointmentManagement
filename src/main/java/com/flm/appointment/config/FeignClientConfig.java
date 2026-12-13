package com.flm.appointment.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import jakarta.servlet.http.HttpServletRequest;

@Configuration
public class FeignClientConfig {

	@Bean
	public RequestInterceptor jwtForwardingInterceptor() {
		return requestTemplate -> {
			ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
			if (attributes != null) {
				HttpServletRequest request = attributes.getRequest();
				String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
				if (authHeader != null && !authHeader.isBlank()) {
					requestTemplate.header(HttpHeaders.AUTHORIZATION,  authHeader);
				}
			}
		};
	}
	
	@Bean
	public ErrorDecoder errorDecoder() {
		return new CustomFeignErrorDecoder();
	}
}
