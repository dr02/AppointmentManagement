package com.flm.appointment.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "diagonsis")
public class Diagonsis {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	private String appointmentId;
	
	private String dignosisSummary;
	
	private String prescription;
	
	private String medicines;
	
	private String notesForReceptionist;
	
	private String followUpSuggestion;
	
	@Column(columnDefinition = "TEXT")
	private String dietPlan;
}
