package com.flm.appointment.service.impl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.flm.appointment.builder.AppointmentBuilder;
import com.flm.appointment.builder.AppointmentDTOBuilder;
import com.flm.appointment.clients.PatiensClient;
import com.flm.appointment.clients.StaffsClient;
import com.flm.appointment.dao.AppointmentRepository;
import com.flm.appointment.dao.DiagnosisRepository;
import com.flm.appointment.dto.AppointmentRequestDTO;
import com.flm.appointment.dto.AppointmentResponseDTO;
import com.flm.appointment.dto.DiagnosisRequestDTO;
import com.flm.appointment.dto.RegisterPatientResponseDTO;
import com.flm.appointment.dto.RescheduleAppointmentDTO;
import com.flm.appointment.exception.AppointmentAlreadyExistsException;
import com.flm.appointment.exception.AppointmentNotFoundException;
import com.flm.appointment.model.Appointment;
import com.flm.appointment.model.AppointmentStatus;
import com.flm.appointment.model.Diagnosis;
import com.flm.appointment.service.AppointmentService;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentServiceImpl implements AppointmentService {
	private final AppointmentRepository appointmentRepository;
	private final DiagnosisRepository diagnosisRepository;
	private final PatiensClient patiensClient;
	private final StaffsClient staffsClient;

	@Override
	public Page<String> getDoctorsPatient(String doctorId, LocalDate start, LocalDate end, Pageable pageable) {
		log.debug("get doctors patient {} {} {}", doctorId, start, end);
		Page<Appointment> appointmentsOfDoctorId = appointmentRepository.findByDoctorIdAndAppointmentDateBetween(doctorId, start, end, pageable);
		log.debug("Data: {}", appointmentsOfDoctorId);
		return appointmentsOfDoctorId.map((appointment) -> appointment.getPatientId()).map(String::valueOf);
	}

	@Override
	public AppointmentResponseDTO bookAppointment(AppointmentRequestDTO appointmentRequestDTO) {
		log.debug("Booking appointment: doctor {} for patient {}", appointmentRequestDTO.getDoctorId(), appointmentRequestDTO.getPatientId());
		LocalTime startTime = appointmentRequestDTO.getStartTime();
		LocalTime endTime = appointmentRequestDTO.getEndTime();
		
		validateTimePeriod(startTime, endTime);
		validateDateIsNotPastDate(appointmentRequestDTO.getAppointmentDate());

		boolean conflict = appointmentRepository.isConflict(appointmentRequestDTO.getDoctorId(), appointmentRequestDTO.getAppointmentDate(), startTime, endTime);

		if (!conflict) {
			log.error("Doctor already has an appointment during this time slot. Please choose a different time.");
			throw new AppointmentAlreadyExistsException("Doctor already has an appointment during this time slot. Please choose a different time.");
		}
		
		boolean patientAvailable = appointmentRepository.existsByPatientIdAndAppointmentDateAndStartTimeLessThanAndEndTimeGreaterThan(appointmentRequestDTO.getPatientId(), appointmentRequestDTO.getAppointmentDate(), endTime, startTime);

		if (patientAvailable) {
			log.error("Patient already has an appointment during this time slot. Please choose a different time.");
			throw new AppointmentAlreadyExistsException("Patient already has an appointment during this time slot. Please choose a different time.");
		}
		
		Appointment appointment = AppointmentBuilder.buildAppointmentFromAppointmentRequestDTO(appointmentRequestDTO);
		appointmentRepository.save(appointment);
		
		log.debug("Saved appointment details {}", appointment);
		
		return AppointmentDTOBuilder.buildAppointmentResponseDTO(appointment);
	}

	@Override
	public List<AppointmentResponseDTO> getFutureAppointmentsOfDoctor(String doctorId) {
		long id = Long.parseLong(doctorId);
		List<Appointment> futureAppointments = appointmentRepository.getFutureAppointments(id);
		log.debug("Future appointments for doctor : {} {}", futureAppointments, doctorId);
		return futureAppointments
				.stream()
				.map(AppointmentDTOBuilder::buildAppointmentResponseDTO)
				.toList();
	}

	@Override
	public List<AppointmentResponseDTO> getAllAppointmentsForAllDoctors(String date) {
		LocalDate appointmentDate = LocalDate.parse(date);
		List<Appointment> allByAppointmentDate = appointmentRepository.findAllByAppointmentDate(appointmentDate);
		log.debug("All appointments for doctor for given date: {} {}", allByAppointmentDate, date);
		return allByAppointmentDate
				.stream()
				.map(AppointmentDTOBuilder::buildAppointmentResponseDTO)
				.toList();
	}

	@Override
	public String cancelAppointment(String appointmentId) {
		Appointment appointment = findAppointmentById(appointmentId);

		if(AppointmentStatus.CANCELLED.equals(appointment.getAppointmentStatus())) {
			log.error("Appointment is already canceled");
			throw new IllegalStateException("Appointment is already cancelled.");
		}
		
		appointment.setAppointmentStatus(AppointmentStatus.CANCELLED);
		appointmentRepository.save(appointment);
		log.debug("Updated appointment status to CANCELED");
		return "SUCCESS";
	}

	@Override
	public AppointmentResponseDTO rescheduleAppointment(String appointmentId,
			RescheduleAppointmentDTO rescheduleAppointmentDTO) {
		Appointment appointment = findAppointmentById(appointmentId);
		
		validateDateIsNotPastDate(rescheduleAppointmentDTO.getNewDate());
		validateTimePeriod(rescheduleAppointmentDTO.getStartTime(), rescheduleAppointmentDTO.getEndTime());
		// conflict case
		
		appointment.setAppointmentDate(rescheduleAppointmentDTO.getNewDate());
		appointment.setStartTime(rescheduleAppointmentDTO.getStartTime());
		appointment.setEndTime(rescheduleAppointmentDTO.getEndTime());
		
		Appointment modifiedAppointment = appointmentRepository.save(appointment);
		log.debug("Rescheduled appointment to new date");
		return AppointmentDTOBuilder.buildAppointmentResponseDTO(modifiedAppointment);
	}
	
	@Override
	public AppointmentResponseDTO getAppointmentDetails(String appointmentId) {
		Appointment appointment = findAppointmentById(appointmentId);
		AppointmentResponseDTO appointmentResponseDTO = AppointmentDTOBuilder.buildAppointmentResponseDTO(appointment);
		
		RegisterPatientResponseDTO patientResponseDTO = patiensClient.getPatientByPatientId(appointmentResponseDTO.getPatientId()).getBody();
		
		appointmentResponseDTO.setPatientName(patientResponseDTO.getPatientName());
		appointmentResponseDTO.setDoctorName(staffsClient.getDoctorName(Long.toString(appointment.getDoctorId())));
		return appointmentResponseDTO;
	}
	
	@Override
	public List<AppointmentResponseDTO> getAllAppointmentsOfDoctor(String doctorId, String date) {
		long id = Long.parseLong(doctorId);
		LocalDate appointmentDate = LocalDate.parse(date);
		List<Appointment> allAppointments = appointmentRepository.findAllByDoctorIdAndAppointmentDate(id, appointmentDate);
		return allAppointments
				.stream()
				.map(AppointmentDTOBuilder::buildAppointmentResponseDTO)
				.toList();
	}
	
	@Override
	public AppointmentResponseDTO submitDiagnosis(String appointmentId, DiagnosisRequestDTO diagnosisRequest) {
		Appointment appointment = appointmentRepository.findById(appointmentId)
				.orElseThrow(()->new AppointmentNotFoundException("no appointment found with the the Id :" + appointmentId));
		Diagnosis diagnosis = diagnosisRepository.findByAppointmentId(appointmentId).orElseGet(() -> null);
		
		AppointmentResponseDTO responseDTO = AppointmentDTOBuilder.buildAppointmentResponseDTO(appointment, diagnosis);
		
		try {
			String doctorName = staffsClient.getDoctorName(Long.toString(appointment.getDoctorId()));
			responseDTO.setDoctorName(doctorName);
		} catch (FeignException fe) {
			log.error("Failed to fetch doctor name: ", fe);
		}
		
		try {
			RegisterPatientResponseDTO patientResponseDTO = patiensClient.getPatientByPatientId(Long.toString(appointment.getPatientId())).getBody();
			responseDTO.setPatientName(patientResponseDTO.getPatientName());
		} catch (FeignException fe) {
			log.error("Failed to fetch patient name: ", fe);
		}
		
		return responseDTO;
	}
	
	private Appointment findAppointmentById(String id) {
		return appointmentRepository.findById(id).orElseThrow(() -> new AppointmentNotFoundException("No appointment with the ID: "+id));
	}
	
	private void validateTimePeriod(LocalTime startTime, LocalTime endTime) {
		if (!startTime.isBefore(endTime)) throw new RuntimeException("Start time must be before end time.");
	}
	
	private void validateDateIsNotPastDate(LocalDate appointmentDate) {
		if (appointmentDate.isBefore(LocalDate.now())) throw new RuntimeException("Cannot book appointments for past dates. Please select a future date.");
	}
}
