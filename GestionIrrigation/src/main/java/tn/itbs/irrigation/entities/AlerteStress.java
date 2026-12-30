package tn.itbs.irrigation.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity
public class AlerteStress {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	private int parcelleId;
	private int capteurId;
	private double humidite;
	private LocalDateTime dateAlerte;
	private String message;
}