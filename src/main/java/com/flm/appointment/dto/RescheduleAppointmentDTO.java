package com.flm.appointment.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RescheduleAppointmentDTO {
	@NotNull(message = "New Appointment Date is required") @Future private LocalDate newDate;
	@NotNull(message = "Start time is required") @Future private LocalTime startTime;
	@NotNull(message = "End time is required") @Future private LocalTime endTime;
}
