package com.flm.appointment.builder;

import com.flm.appointment.dto.AppointmentResponseDTO;
import com.flm.appointment.model.Appointment;
import com.flm.appointment.model.Diagnosis;

public class AppointmentDTOBuilder {

	public static AppointmentResponseDTO buildAppointmentResponseDTO(Appointment appointment) {
		return buildAppointmentResponseDTO(appointment, null);
	}
	
	public static AppointmentResponseDTO buildAppointmentResponseDTO(Appointment appointment, Diagnosis diagonsis) {
		return AppointmentResponseDTO
				.builder()
				.appointmentId(String.valueOf(appointment.getId()))
				.patientId(String.valueOf(appointment.getPatientId()))
				.doctorId(String.valueOf(appointment.getDoctorId()))
				.appointmentDate(appointment.getAppointmentDate())
				.startTime(appointment.getStartTime())
				.endTime(appointment.getEndTime())
				.status(appointment.getAppointmentStatus().toString())
				.notes(appointment.getNotes())
				.reasonForVisit(appointment.getReasonForVisit())
				.diagonsisSummary(diagonsis != null ? diagonsis.getDignosisSummary() : null)
				.prescription(diagonsis != null ? diagonsis.getPrescription() : null)
				.medicines(diagonsis != null ? diagonsis.getMedicines() : null)
				.notesForReceptionist(diagonsis != null ? diagonsis.getNotesForReceptionist() : null)
				.followUpSuggestion(diagonsis != null ? diagonsis.getFollowUpSuggestion() : null)
				.dietPlan(diagonsis != null ? diagonsis.getDietPlan() : null)
				.build();
	}
}
