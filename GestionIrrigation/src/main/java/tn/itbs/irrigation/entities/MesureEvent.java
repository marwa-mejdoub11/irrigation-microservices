package tn.itbs.irrigation.entities;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Data;

@Data
public class MesureEvent {

	private UUID eventId;
	private String type;
	private int version;
	private LocalDateTime dateEmission;
	private int capteurId;
	private int parcelleId;
	private double valeur;
	private String unite;
	private LocalDateTime dateMesure;
}