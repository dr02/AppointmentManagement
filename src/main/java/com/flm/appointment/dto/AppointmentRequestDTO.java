package com.flm.appointment.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppointmentRequestDTO {
	@NotBlank(message = "PatientId is required") private String patientId;
	@NotBlank(message = "DoctorId is required") private String doctorId;
	@NotNull(message = "Appointment Date is required") @Future private LocalDate appointmentDate;
	@NotNull(message = "Appointment start time is required") @Future private LocalTime startTime;
	@NotNull(message = "Appointment end time is required") @Future private LocalTime endTime;
	private String notes;
	private String reasonForVisit;
}
