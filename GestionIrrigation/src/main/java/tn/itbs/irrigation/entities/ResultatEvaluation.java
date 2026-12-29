package tn.itbs.irrigation.entities;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ResultatEvaluation {

	private Decision decision;
	private double humidite;
	private LocalDateTime dateMesure;
	private SourceMesure source;
}