package com.flm.appointment.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "PatientManagement")
public interface PatiensClient {
	@GetMapping("/patients/patient-name/{id}")
	String getPatientName(@PathVariable("id") String patientId);
}
