package tn.itbs.irrigation.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity
public class Parcelle {

	@Id
	private int id;
	private String nom;
	private double superficie;
	private double seuilHumiditeMin;
	private double seuilHumiditeMax;
	// Débit de l'arrosage en m3 par heure
	private double debit;
	// Durées en minutes
	private int dureeMaxArrosage;
	private int delaiMinEntreArrosages;
}