package tn.itbs.irrigation.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import tn.itbs.irrigation.services.ActionIrrigationService;

@Component
public class ArretAutomatique {

	private static final Logger log = LoggerFactory.getLogger(ArretAutomatique.class);

	@Autowired
	private ActionIrrigationService actionServ;

	// Toutes les 30 secondes
	@Scheduled(fixedDelay = 30000)
	public void verifier() {
		int nombre = actionServ.arreterTropLongs();
		if (nombre > 0) {
			log.warn("{} arrosage(s) arrêté(s) : durée maximale dépassée", nombre);
		}
	}
}