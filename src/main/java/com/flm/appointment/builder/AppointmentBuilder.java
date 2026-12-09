package com.flm.appointment.builder;

import com.flm.appointment.dto.AppointmentRequestDTO;
import com.flm.appointment.model.Appointment;
import com.flm.appointment.model.AppointmentStatus;

public class AppointmentBuilder {

	public static Appointment buildAppointmentFromAppointmentRequestDTO(AppointmentRequestDTO appointmentRequestDTO) {
		return Appointment
				.builder()
				.patientId(appointmentRequestDTO.getPatientId())
				.doctorId(appointmentRequestDTO.getDoctorId())
				.appointmentDate(appointmentRequestDTO.getAppointmentDate())
				.startTime(appointmentRequestDTO.getStartTime())
				.endTime(appointmentRequestDTO.getEndTime())
				.reasonForVisit(appointmentRequestDTO.getReasonForVisit())
				.appointmentStatus(AppointmentStatus.SCHEDULED)
				.notes(appointmentRequestDTO.getNotes())
				.build();
	}
}
