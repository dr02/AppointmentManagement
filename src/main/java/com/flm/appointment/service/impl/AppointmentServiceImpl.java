package com.flm.appointment.service.impl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.flm.appointment.builder.AppointmentBuilder;
import com.flm.appointment.builder.AppointmentDTOBuilder;
import com.flm.appointment.dao.AppointmentRepository;
import com.flm.appointment.dao.DiagnosisRepository;
import com.flm.appointment.dto.AppointmentRequestDTO;
import com.flm.appointment.dto.AppointmentResponseDTO;
import com.flm.appointment.dto.DiagnosisRequestDTO;
import com.flm.appointment.dto.RescheduleAppointmentDTO;
import com.flm.appointment.exception.AppointmentAlreadyExistsException;
import com.flm.appointment.exception.AppointmentNotFoundException;
import com.flm.appointment.model.Appointment;
import com.flm.appointment.model.AppointmentStatus;
import com.flm.appointment.model.Diagnosis;
import com.flm.appointment.service.AppointmentService;
import com.flm.appointment.service.ExternalServiceClients;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentServiceImpl implements AppointmentService {
	private final AppointmentRepository appointmentRepository;
	private final DiagnosisRepository diagnosisRepository;
	private final ExternalServiceClients externalClients;
	private final Executor feignExecutor;

	@Override
	@Transactional(readOnly = true)
	public Page<String> getDoctorsPatient(String doctorId, LocalDate start, LocalDate end, Pageable pageable) {
		log.debug("get doctors patient {} {} {}", doctorId, start, end);
		Page<Appointment> appointmentsOfDoctorId = appointmentRepository.findByDoctorIdAndOptionalDateRange(doctorId,
				start, end, pageable);
		log.debug("Data: {}", appointmentsOfDoctorId);
		return appointmentsOfDoctorId.map((appointment) -> appointment.getPatientId()).map(String::valueOf);
	}

	@Override
	@Transactional
	public AppointmentResponseDTO bookAppointment(AppointmentRequestDTO appointmentRequestDTO) {
		log.debug("Booking appointment: doctor {} for patient {}", appointmentRequestDTO.getDoctorId(),
				appointmentRequestDTO.getPatientId());
		LocalTime startTime = appointmentRequestDTO.getStartTime();
		LocalTime endTime = appointmentRequestDTO.getEndTime();

		validateTimePeriod(startTime, endTime);
		validateDateIsNotPastDate(appointmentRequestDTO.getAppointmentDate());

		List<Appointment> doctorAppointments = appointmentRepository.findAppointmentsByDoctorId(
				appointmentRequestDTO.getDoctorId(), appointmentRequestDTO.getAppointmentDate(), startTime, endTime);

		if (!doctorAppointments.isEmpty()) {
			log.error("Doctor already has an appointment during this time slot. Please choose a different time.");
			throw new AppointmentAlreadyExistsException(
					"Doctor already has an appointment during this time slot. Please choose a different time.");
		}

		boolean patientAvailable = appointmentRepository
				.existsByPatientIdAndAppointmentDateAndStartTimeLessThanAndEndTimeGreaterThan(
						appointmentRequestDTO.getPatientId(), appointmentRequestDTO.getAppointmentDate(), endTime,
						startTime);

		if (patientAvailable) {
			log.error("Patient already has an appointment during this time slot. Please choose a different time.");
			throw new AppointmentAlreadyExistsException(
					"Patient already has an appointment during this time slot. Please choose a different time.");
		}

		Appointment appointment = AppointmentBuilder.buildAppointmentFromAppointmentRequestDTO(appointmentRequestDTO);
		appointmentRepository.save(appointment);

		log.debug("Saved appointment details {}", appointment);

		return AppointmentDTOBuilder.buildAppointmentResponseDTO(appointment);
	}

	@Override
	public Page<AppointmentResponseDTO> getFutureAppointmentsOfDoctor(String doctorId, Pageable pageable) {
		Page<Appointment> futureAppointments = appointmentRepository.getFutureAppointments(doctorId, pageable);
		log.debug("Future Appointments of doctor | Id {} appointments {}", doctorId, futureAppointments.getContent());
		Page<AppointmentResponseDTO> responsePage = futureAppointments
				.map(AppointmentDTOBuilder::buildAppointmentResponseDTO);
		return responsePage.map(appointmentResponse -> {
			CompletableFuture<String> doctorFuture = getFutureOfClient(
					() -> externalClients.getDoctorName(appointmentResponse.getDoctorId()));
			CompletableFuture<String> patientFuture = getFutureOfClient(
					() -> externalClients.getPatientName(appointmentResponse.getPatientId()));
			CompletableFuture.allOf(doctorFuture, patientFuture).join();
			appointmentResponse.setDoctorName(doctorFuture.join());
			appointmentResponse.setPatientName(patientFuture.join());
			return appointmentResponse;
		});
	}

	@Override
	public Page<AppointmentResponseDTO> getAllAppointmentsForAllDoctors(String date, Pageable pageable) {
		LocalDate appointmentDate = LocalDate.parse(date);
		Page<Appointment> allByAppointmentDate = appointmentRepository.findAllByAppointmentDate(appointmentDate,
				pageable);
		log.debug("All appointments for doctor for given date: {} {}", allByAppointmentDate, date);
		Page<AppointmentResponseDTO> responsePage = allByAppointmentDate
				.map(AppointmentDTOBuilder::buildAppointmentResponseDTO);
		return responsePage.map(appointmentResponse -> {
			CompletableFuture<String> doctorFuture = getFutureOfClient(
					() -> externalClients.getDoctorName(appointmentResponse.getDoctorId()));
			CompletableFuture<String> patientFuture = getFutureOfClient(
					() -> externalClients.getPatientName(appointmentResponse.getPatientId()));
			CompletableFuture.allOf(doctorFuture, patientFuture).join();
			appointmentResponse.setDoctorName(doctorFuture.join());
			appointmentResponse.setPatientName(patientFuture.join());
			return appointmentResponse;
		});
	}

	@Override
	@Transactional
	public String cancelAppointment(String appointmentId) {
		Appointment appointment = findAppointmentById(appointmentId);

		if (AppointmentStatus.CANCELLED.equals(appointment.getAppointmentStatus())) {
			log.error("Appointment is already canceled");
			throw new IllegalStateException("Appointment is already cancelled.");
		}

		appointment.setAppointmentStatus(AppointmentStatus.CANCELLED);
		appointmentRepository.save(appointment);
		log.debug("Updated appointment status to CANCELED");
		return "SUCCESS";
	}

	@Override
	@Transactional
	public AppointmentResponseDTO rescheduleAppointment(String appointmentId,
			RescheduleAppointmentDTO rescheduleAppointmentDTO) {
		validateDateIsNotPastDate(rescheduleAppointmentDTO.getNewDate());
		validateTimePeriod(rescheduleAppointmentDTO.getStartTime(), rescheduleAppointmentDTO.getEndTime());

		Appointment appointment = findAppointmentById(appointmentId);

		List<Appointment> doctorAppointments = appointmentRepository.findAppointmentsByDoctorId(
				appointment.getDoctorId(), appointment.getAppointmentDate(), rescheduleAppointmentDTO.getStartTime(),
				rescheduleAppointmentDTO.getEndTime());

		if (!doctorAppointments.isEmpty()) {
			log.error("Doctor already has an appointment during this time slot. Please choose a different time.");
			throw new AppointmentAlreadyExistsException(
					"Doctor already has an appointment during this time slot. Please choose a different time.");
		}

		boolean patientAvailable = appointmentRepository
				.existsByPatientIdAndAppointmentDateAndStartTimeLessThanAndEndTimeGreaterThan(
						appointment.getPatientId(), appointment.getAppointmentDate(),
						rescheduleAppointmentDTO.getEndTime(), rescheduleAppointmentDTO.getStartTime());

		if (patientAvailable) {
			log.error("Patient already has an appointment during this time slot. Please choose a different time.");
			throw new AppointmentAlreadyExistsException(
					"Patient already has an appointment during this time slot. Please choose a different time.");
		}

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

		CompletableFuture<String> doctorFuture = getFutureOfClient(
				() -> externalClients.getDoctorName(appointment.getDoctorId()));
		CompletableFuture<String> patientFuture = getFutureOfClient(
				() -> externalClients.getPatientName(appointment.getPatientId()));
		CompletableFuture.allOf(doctorFuture, patientFuture).join();
		appointmentResponseDTO.setDoctorName(doctorFuture.join());
		appointmentResponseDTO.setPatientName(patientFuture.join());

		return appointmentResponseDTO;
	}

	@Override
	@Transactional(readOnly = true)
	public Page<AppointmentResponseDTO> getAllAppointmentsOfDoctor(String doctorId, String date, Pageable pageable) {
		LocalDate appointmentDate = LocalDate.parse(date);
		Page<Appointment> allAppointments = appointmentRepository.findAllByDoctorIdAndAppointmentDate(doctorId,
				appointmentDate, pageable);
		Page<AppointmentResponseDTO> appointmentsResponseDto = allAppointments
				.map(AppointmentDTOBuilder::buildAppointmentResponseDTO);

		return appointmentsResponseDto.map(response -> {
			CompletableFuture<String> doctorFuture = getFutureOfClient(
					() -> externalClients.getDoctorName(response.getDoctorId()));
			CompletableFuture<String> patientFuture = getFutureOfClient(
					() -> externalClients.getPatientName(response.getPatientId()));
			CompletableFuture.allOf(doctorFuture, patientFuture).join();
			response.setPatientName(doctorFuture.join());
			response.setDoctorName(patientFuture.join());
			return response;
		});
	}

	@Override
	public AppointmentResponseDTO submitDiagnosis(String appointmentId, DiagnosisRequestDTO diagnosisRequest) {
		log.info("Submitting diagnosis for appointment ID: {}", appointmentId);

		Appointment appointment = appointmentRepository.findById(appointmentId)
				.orElseThrow(() -> new AppointmentNotFoundException("Appointment not found with id " + appointmentId));

		Diagnosis diagnosis = diagnosisRepository.findByAppointmentId(appointmentId).orElse(new Diagnosis());

		diagnosis.setAppointmentId(appointmentId);
		diagnosis.setDignosisSummary(diagnosisRequest.diagonsisSummary());
		diagnosis.setPrescription(diagnosisRequest.prescription());
		diagnosis.setMedicines(diagnosisRequest.medicines());
		diagnosis.setNotesForReceptionist(diagnosisRequest.notesForReceptionist());
		diagnosis.setFollowUpSuggestion(diagnosisRequest.followUpSuggestion());

		diagnosisRepository.save(diagnosis);

		appointment.setAppointmentStatus(AppointmentStatus.DIAGNOSED);
		appointmentRepository.save(appointment);

		return getAppointmentDetails(appointment.getId()); 
	}

	private Appointment findAppointmentById(String id) {
		return appointmentRepository.findById(id)
				.orElseThrow(() -> new AppointmentNotFoundException("No appointment with the ID: " + id));
	}

	private void validateTimePeriod(LocalTime startTime, LocalTime endTime) {
		if (!startTime.isBefore(endTime))
			throw new RuntimeException("Start time must be before end time.");
	}

	private void validateDateIsNotPastDate(LocalDate appointmentDate) {
		if (appointmentDate.isBefore(LocalDate.now()))
			throw new RuntimeException("Cannot book appointments for past dates. Please select a future date.");
	}

	private CompletableFuture<String> getFutureOfClient(Supplier<String> externalServiceCall) {
		return CompletableFuture.supplyAsync(externalServiceCall, feignExecutor).orTimeout(2, TimeUnit.SECONDS)
				.exceptionally(ex -> {
					log.warn("Service lookup failed: {}", ex.getMessage());
					return "Unavailable";
				});
	}
}
