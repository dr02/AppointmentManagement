package com.flm.appointment.dto;

import lombok.Builder;

@Builder
public record DiagnosisRequestDTO(
		String diagonsisSummary, 
		String prescription, 
		String medicines, 
		String notesForReceptionist, 
		String followUpSuggestion) { }