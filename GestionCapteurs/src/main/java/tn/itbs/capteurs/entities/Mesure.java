package tn.itbs.capteurs.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity
public class Mesure {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	private int capteurId;
	private double valeur;
	private String unite;
	private LocalDateTime dateMesure;
}