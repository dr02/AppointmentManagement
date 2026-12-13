package com.flm.appointment.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "StaffManagement")
public interface StaffsClient {
	@GetMapping("/staff/doctor-name/{doctorId}")
	String getDoctorName(@PathVariable String doctorId);
	
	@GetMapping("/staff/specialization/{doctorId}")
	String getSpecialization(@PathVariable String doctorId);
	
	@GetMapping("/doctor-schedule/is-doctor-available/{id}")
	Boolean checkDoctorAvailabilityOnDate(@PathVariable(name = "id") String staffId, @RequestParam String date);
}
