package tn.itbs.irrigation.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity
public class EvenementTraite {

	@Id
	@Column(length = 36)
	private String eventId;
	private LocalDateTime dateTraitement;
}