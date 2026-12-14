package com.flm.appointment.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import com.flm.appointment.dao.AppointmentRepository;

@Component
public class AppointmentIdGenerator {
	private final AppointmentRepository appointmentRepository;
	
	public AppointmentIdGenerator(@Lazy AppointmentRepository appointmentRepository) {
		this.appointmentRepository = appointmentRepository;
	}
	
	public String generateNextAppointmentId() {
		String currentTimestamp = (LocalDateTime.now()).format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
		String lastUsedIdSequence = appointmentRepository.lastUsedAppointmentIdSequence(currentTimestamp);
		
		int nextNumber = 1;
		
		if (lastUsedIdSequence != null && lastUsedIdSequence.length() >= 19) {
		String lastUsedIdTimestamp = lastUsedIdSequence.substring(14);
		
		if(lastUsedIdTimestamp.equals(currentTimestamp)) {
			String idSuffix = lastUsedIdSequence.substring(14);
			nextNumber = (Integer.parseInt(idSuffix))+1;
			return currentTimestamp+String.format("%05d", nextNumber);
			} else {
				int firstAppointment = 1;
				return currentTimestamp+String.format("%05d", firstAppointment);
			}
		}
		
		return currentTimestamp+nextNumber;
	}
}
