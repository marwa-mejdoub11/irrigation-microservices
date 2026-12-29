package tn.itbs.irrigation.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity
public class DerniereMesure {

	@Id
	private int parcelleId;
	private double humidite;
	private LocalDateTime dateMesure;
}