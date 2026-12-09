package com.flm.appointment.dao;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.flm.appointment.model.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, String>{

	@Query(value = "SELECT appointment_id FROM appointment WHERE appointment_id LIKE CONCAT(?1,'%') ORDER BY appointment_id DESC LIMIT 1", nativeQuery = true)
	String lastUsedAppointmentIdSequence(String currentTimestamp);
	
	@Query("SELECT a FROM Appointment a WHERE a.doctorId = :doctorId AND (:start IS NULL OR a.appointmentDate >= :start) AND (:end IS NULL OR a.appointmentDate <= :end)")
	Page<Appointment> findByDoctorIdAndOptionalDateRange(String doctorId, LocalDate start, LocalDate end, Pageable pageable);
	
	@Query("SELECT a FROM Appointment a WHERE a.doctorId = :doctorId AND a.appointmentDate = :appointmentDate AND a.startTime < :endTime AND a.endTime > :startTime AND a.appointmentStatus != AppointmentStatus.CANCELLED")
	List<Appointment> findAppointmentsByDoctorId(String doctorId, LocalDate appointmentDate, @Param("startTime") LocalTime startTime, @Param("endTime") LocalTime endTime);
	
	boolean existsByPatientIdAndAppointmentDateAndStartTimeLessThanAndEndTimeGreaterThan(String patientId, LocalDate appointmentDate, LocalTime endTime, LocalTime startTime);
	
	@Query("SELECT a FROM Appointment a WHERE a.doctorId = :doctorId AND a.appointmentDate >= CURDATE() AND a.appointmentStatus = AppointmentStatus.SCHEDULED ORDER BY a.appointmentDate ASC")
	Page<Appointment> getFutureAppointments(@Param("doctorId") String doctorId, Pageable pageable);
	
	Page<Appointment> findAllByAppointmentDate(LocalDate appointmentDate, Pageable pageable);
	
	Page<Appointment> findAllByDoctorIdAndAppointmentDate(String doctorId, LocalDate appointmentDate, Pageable pageable);
}
