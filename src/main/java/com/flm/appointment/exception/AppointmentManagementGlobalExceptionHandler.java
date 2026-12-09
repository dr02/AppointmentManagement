package com.flm.appointment.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.flm.appointment.dto.ErrorResponse;

import feign.FeignException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class AppointmentManagementGlobalExceptionHandler {
	// use trace class from Micrometer here to get traceId
	
	@ExceptionHandler(AppointmentNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleAppointmentNotFoundException(AppointmentNotFoundException ex, HttpServletRequest request) {
		log.warn("Appointment Not Found Exception | path:{} message:{}", request.getRequestURI(),ex.getMessage());
		return buildResponse(HttpStatus.NOT_FOUND, "Given appointment is not found", request, null);
	}
	
	@ExceptionHandler(AppointmentAlreadyExistsException.class)
	public ResponseEntity<ErrorResponse> handleAppointmentAlreadyExistsException(AppointmentAlreadyExistsException ex, HttpServletRequest request) {
		log.warn("Appointment Already Exists Exception | path {}, message {}", request.getRequestURI(),ex.getMessage());
		return buildResponse(HttpStatus.CONFLICT, "Appointment is already present", request, null);
	}
	
	@ExceptionHandler(DoctorUnavailableException.class)
	public ResponseEntity<ErrorResponse> handleDoctorUnavailableException(DoctorUnavailableException ex, HttpServletRequest request) {
		log.warn("Appointment Service: Doctor Unavailable Exception | path {}, message {}", request.getRequestURI(),ex.getMessage());
		return buildResponse(HttpStatus.NOT_FOUND, "Doctor is unavailable for the given time", request, null);
	}
	
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex, HttpServletRequest request) {
		log.warn("Appointment Service: Illegal Argument Exception | path {}, message {}", request.getRequestURI(), ex.getMessage());
		return buildResponse(HttpStatus.BAD_REQUEST, "Bad Request: "+ex.getMessage(), request, null);
	}
	
	@ExceptionHandler(IllegalStateException.class)
	public ResponseEntity<ErrorResponse> handleIllegalStateException(IllegalStateException ex, HttpServletRequest request) {
		log.warn("Appointment Service: Illegal State Exception | path {}, message {}", request.getRequestURI(),ex.getMessage());
		return buildResponse(HttpStatus.CONFLICT, ex.getMessage(), request, null);
	}
	
	@ExceptionHandler(RuntimeException.class)
	public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException ex, HttpServletRequest request) {
		log.error("Appointment Service: Runtime Exception | path{}, message {}", request.getRequestURI(), ex.getMessage());
		return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected internal error occurred", request, null);
	}
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex, HttpServletRequest request) {
		Map<String, String> errors = new HashMap<>();
		ex.getBindingResult().getFieldErrors().forEach(err -> errors.put(err.getField(), err.getDefaultMessage()));
		log.warn("Appointment Service: Input request validations failed : path:{} errors:{}", request.getRequestURI() ,errors);
		return buildResponse(HttpStatus.BAD_REQUEST, "Input validation failed", request, errors);
	}
	
	@ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateKey(
            DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Database constraint violation | path={}, cause={}",
                request.getRequestURI(), ex.getMostSpecificCause().getMessage());
        return buildResponse(HttpStatus.CONFLICT, "Duplicate record or invalid data reference", request, null);
    }
	
	@ExceptionHandler(FeignException.class)
    public ResponseEntity<ErrorResponse> handleFeignException(FeignException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.resolve(ex.status());
        if (status == null) { status = HttpStatus.BAD_GATEWAY; }
        log.error("Downstream microservice call failed | path={}, upstreamStatus={}", request.getRequestURI(), ex.status(), ex);
        return buildResponse(status, "Downstream service error: " + ex.getMessage(), request, null);
    }
	
	
	
	private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String message, HttpServletRequest request, Map<String, String> fieldErrors) {
		// add trace id logic here
		ErrorResponse response = new ErrorResponse(
				LocalDateTime.now(),
				status.value(),
				status.getReasonPhrase(),
				message,
				request.getRequestURI(),
				null, // trace id yet to add
				fieldErrors
				);
		
		return ResponseEntity.status(status).body(response);
	}
}
