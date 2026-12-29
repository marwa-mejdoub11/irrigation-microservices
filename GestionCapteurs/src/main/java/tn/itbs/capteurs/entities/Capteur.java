package tn.itbs.capteurs.entities;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity
public class Capteur {

	@Id
	private int id;
	@Enumerated(EnumType.STRING)
	private TypeCapteur type;
	private String localisation;
	@Enumerated(EnumType.STRING)
	private EtatCapteur etat;
	private LocalDate dateInstallation;
	private int parcelleId;
}