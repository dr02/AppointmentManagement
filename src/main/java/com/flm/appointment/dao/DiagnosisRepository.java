package com.flm.appointment.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.flm.appointment.model.Diagnosis;

public interface DiagnosisRepository extends JpaRepository<Diagnosis, Long> {
	Optional<Diagnosis> findByAppointmentId(String id);
}
