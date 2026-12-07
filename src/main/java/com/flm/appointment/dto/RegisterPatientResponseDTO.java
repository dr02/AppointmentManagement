package com.flm.appointment.dto;

import java.time.LocalDate;

import com.flm.appointment.constants.Gender;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegisterPatientResponseDTO {
	@NotBlank(message = "PatientId is required") private String patientId;
	private String patientName;
	private Gender gender;
	@NotBlank(message = "Patient Email is required") private String patientEmail;
	private String patientPhoneNumber;
	private LocalDate dateOfBirth;
	@Valid private PatientAddressResponseDTO patientAddress;
}
