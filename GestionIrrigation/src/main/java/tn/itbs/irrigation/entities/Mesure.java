package tn.itbs.irrigation.entities;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class Mesure {

	private int id;
	private int capteurId;
	private double valeur;
	private String unite;
	private LocalDateTime dateMesure;
}