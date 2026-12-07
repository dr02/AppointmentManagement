package com.flm.appointment.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatientAddressResponseDTO {
	@NotNull private long patientAddressId;
	private String doorNumber;
	private String landmark;
	private String city;
	private String state;
	private String country;
	private String pincode;
}
