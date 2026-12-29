package tn.itbs.irrigation.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import tn.itbs.irrigation.entities.Decision;
import tn.itbs.irrigation.entities.Mesure;
import tn.itbs.irrigation.feign.CapteurFeign;

@Service
public class EvaluationService {

	@Autowired
	private CapteurFeign capteurFeign;
	@Autowired
	private ActionIrrigationService actionServ;

	public Decision evaluer(int parcelleId) {
		List<Mesure> mesures = capteurFeign.getDernieres(parcelleId);
		if (mesures.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucune mesure pour cette parcelle");
		}
		// Moyenne des capteurs de la parcelle
		double somme = 0;
		for (Mesure m : mesures) {
			somme = somme + m.getValeur();
		}
		return actionServ.evaluer(parcelleId, somme / mesures.size());
	}
}
