package tn.itbs.irrigation.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity
public class ActionIrrigation {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	private int parcelleId;
	private LocalDateTime dateDebut;
	private LocalDateTime dateFin;
	// Durée en minutes, volume en m3
	private double duree;
	private double volumeEau;
	@Enumerated(EnumType.STRING)
	private StatutAction statut;
	private String motif;
}