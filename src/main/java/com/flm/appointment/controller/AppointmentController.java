package com.flm.appointment.controller;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.flm.appointment.dto.AppointmentRequestDTO;
import com.flm.appointment.dto.AppointmentResponseDTO;
import com.flm.appointment.dto.DiagnosisRequestDTO;
import com.flm.appointment.dto.RescheduleAppointmentDTO;
import com.flm.appointment.service.AppointmentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/appointments")
@CrossOrigin(origins = "http://localhost:5173")
public class AppointmentController {
	private final AppointmentService appointmentService;
	
	@GetMapping("/get-doctor-patients/{doctorId}")
	public ResponseEntity<Page<String>> getDoctorPatients(@PathVariable String doctorId, @RequestParam(required = false) LocalDate startDate, @RequestParam(required = false) LocalDate endDate, @PageableDefault(size = 20, sort = "patientId")Pageable pageable) {
		Page<String> doctorsPatient = appointmentService.getDoctorsPatient(doctorId, startDate, endDate, pageable);
		return ResponseEntity.ok(doctorsPatient);
	}
	
	@PostMapping("/book-appointment")
	public ResponseEntity<AppointmentResponseDTO> bookAppointment(@RequestBody @Valid AppointmentRequestDTO appointmentRequestDTO) {
		AppointmentResponseDTO responseDTO = appointmentService.bookAppointment(appointmentRequestDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
	}
	
	@GetMapping("/all-future-appointments/{doctorId}")
	public ResponseEntity<Page<AppointmentResponseDTO>> getFutureAppointmentsOfDcotor(@PathVariable String doctorId, @PageableDefault(size=20, sort = "id") Pageable pageable) {
		Page<AppointmentResponseDTO> futureAppointmentsOfDoctor = appointmentService.getFutureAppointmentsOfDoctor(doctorId, pageable);
		return ResponseEntity.ok(futureAppointmentsOfDoctor); 
	}
	
	@GetMapping("/{date}")
	public ResponseEntity<Page<AppointmentResponseDTO>> getAllAppointmentsForAllDoctors(@PathVariable String date, @PageableDefault(size=20, sort="id") Pageable pageable) {
		Page<AppointmentResponseDTO> allAppointmentsForAllDoctors = appointmentService.getAllAppointmentsForAllDoctors(date, pageable);
		return ResponseEntity.ok(allAppointmentsForAllDoctors);
	}
	
	@DeleteMapping("/{appointmentId}")
	public ResponseEntity<String> cancelAppointment(@PathVariable String appointmentId) {
		String response = appointmentService.cancelAppointment(appointmentId);
		return ResponseEntity.ok(response);
	}
	
	@PutMapping("/reschedule-appointment/{appointmentId}")
	public ResponseEntity<AppointmentResponseDTO> rescheduleAppointment(@PathVariable String appointmentId, @RequestBody @Valid RescheduleAppointmentDTO rescheduleAppointmentDTO) {
		AppointmentResponseDTO appointmentResponseDTO = appointmentService.rescheduleAppointment(appointmentId, rescheduleAppointmentDTO);
		return ResponseEntity.ok(appointmentResponseDTO);
	}
	
	@GetMapping("/get-appointment-details/{appointmentId}")
	public ResponseEntity<AppointmentResponseDTO> getAppointmentDetails(@PathVariable String appointmentId) {
		AppointmentResponseDTO appointmentResponseDTO = appointmentService.getAppointmentDetails(appointmentId);
		return ResponseEntity.ok(appointmentResponseDTO);
	}
	
	@GetMapping("/{doctorId}/{date}")
	public ResponseEntity<Page<AppointmentResponseDTO>> getAllAppointmentsOfDoctor(@PathVariable String doctorId, @PathVariable String date, @PageableDefault(size=20, sort="id") Pageable pageable) {
		Page<AppointmentResponseDTO> allAppointmentsOfDoctor = appointmentService.getAllAppointmentsOfDoctor(doctorId, date, pageable);
		return ResponseEntity.ok(allAppointmentsOfDoctor);
	}
	
	@PostMapping("/submit-diagnosis/{appointmentId}")
	public ResponseEntity<AppointmentResponseDTO> submitDiagnosis(@PathVariable String appointmentId,
			@RequestBody DiagnosisRequestDTO diagnosisRequest) {
		return new ResponseEntity<>(appointmentService.submitDiagnosis(appointmentId, diagnosisRequest), HttpStatus.OK);
	}
	
}
