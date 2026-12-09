package com.flm.appointment.service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.flm.appointment.dto.AppointmentRequestDTO;
import com.flm.appointment.dto.AppointmentResponseDTO;
import com.flm.appointment.dto.DiagnosisRequestDTO;
import com.flm.appointment.dto.RescheduleAppointmentDTO;

public interface AppointmentService {
	Page<String> getDoctorsPatient(String doctorId, LocalDate start, LocalDate end, Pageable pageable);
	AppointmentResponseDTO bookAppointment(AppointmentRequestDTO appointmentRequestDTO);
	Page<AppointmentResponseDTO> getFutureAppointmentsOfDoctor(String doctorId, Pageable pageable);
	Page<AppointmentResponseDTO> getAllAppointmentsForAllDoctors(String date, Pageable pageable);
	String cancelAppointment(String appointmentId);
	AppointmentResponseDTO rescheduleAppointment(String appointmentId, RescheduleAppointmentDTO rescheduleAppointmentDTO);
	AppointmentResponseDTO getAppointmentDetails(String appointmentId);
	Page<AppointmentResponseDTO> getAllAppointmentsOfDoctor(String doctorId, String date, Pageable pageable);
	AppointmentResponseDTO submitDiagnosis(String appointmentId, DiagnosisRequestDTO diagnosisRequest);
}
