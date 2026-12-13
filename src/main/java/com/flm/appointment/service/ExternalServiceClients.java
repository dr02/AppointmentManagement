package com.flm.appointment.service;

import org.springframework.stereotype.Service;

import com.flm.appointment.clients.PatiensClient;
import com.flm.appointment.clients.StaffsClient;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExternalServiceClients {
	private final PatiensClient patiensClient;
	private final StaffsClient staffsClient;
	
	@CircuitBreaker(name = "patientServiceCB", fallbackMethod = "patientNameFallback")
	public String getPatientName(String patientId) {
		return patiensClient.getPatientName(patientId);
	}
	
	public String patientNameFallback(String patientId, Throwable ex) {
		log.warn("CircuitBreaker fallback triggered for PatientManagement (patientId:{})", patientId);
		return "Patient Details Unavailable";
	}
	
	@CircuitBreaker(name = "staffServiceCB", fallbackMethod = "doctorNameFallback")
	public String getDoctorName(String doctorId) {
		return staffsClient.getDoctorName(doctorId);
	}
	
	public String doctorNameFallback(String doctorId, Throwable ex) {
		log.warn("CircuitBreaker fallback triggered for StaffManagement (doctorId: {})", doctorId);
		return "Doctor Details Unavailable";
	}
	
	@CircuitBreaker(name = "staffServiceCB", fallbackMethod = "doctorSpecializationFallback")
	public String getDoctorSpecialization(String doctorId) {
		return staffsClient.getSpecialization(doctorId);
	}
	
	public String doctorSpecializationFallback(String doctorId, Throwable ex) {
		log.warn("CircuitBreaker fallback triggered for StaffManagement (doctorId: {})", doctorId);
		return "Doctor Details Unavailable";
	}
	
	@CircuitBreaker(name = "staffServiceCB", fallbackMethod = "doctorAvailabilityFallback")
	public Boolean checkDoctorAvailabilityOnDate(String doctorId, String date) {
		return staffsClient.checkDoctorAvailabilityOnDate(doctorId, date);
	}
	
	public Boolean doctorAvailabilityFallback(String doctorId, Throwable ex) {
		log.warn("CircuitBreaker fallback triggered for StaffManagement (doctorId: {})", doctorId);
		return false;
	}
	
}
