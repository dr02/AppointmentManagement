package com.flm.appointment.model;

import java.time.LocalDate;
import java.time.LocalTime;

import com.flm.appointment.util.AppointmentEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "appointment")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EntityListeners(AppointmentEntityListener.class)
public class Appointment {
	@Id
	@Column(name = "appointment_id", nullable = false, unique = true)
	private String id;
	
	@Version private Long version;
	
	@Column(name = "patient_id", nullable = false)
	private String patientId;
	
	@Column(name = "doctor_id", nullable = false)
	private String doctorId;
	
	@Column(name = "appointment_date", nullable = false)
	private LocalDate appointmentDate;
	
	@Column(name = "start_time", nullable = false)
	private LocalTime startTime;
	
	@Column(name = "end_time", nullable = false)
	private LocalTime endTime;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "appointment_status", length = 30, nullable = false)
	private AppointmentStatus appointmentStatus;
	
	private String notes;
	
	private String reasonForVisit;

	public Appointment(String patientId, String doctorId, LocalDate appointmentDate, LocalTime startTime, LocalTime endTime,
			AppointmentStatus appointmentStatus, String notes) {
		super();
		this.patientId = patientId;
		this.doctorId = doctorId;
		this.appointmentDate = appointmentDate;
		this.startTime = startTime;
		this.endTime = endTime;
		this.appointmentStatus = appointmentStatus;
		this.notes = notes;
	}
}
