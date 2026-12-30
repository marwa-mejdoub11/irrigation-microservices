package tn.itbs.irrigation.services;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import tn.itbs.irrigation.entities.Decision;

class HysteresisTest {

	private final ActionIrrigationService service = new ActionIrrigationService();

	// Seuils de l'olivier : min 25 %, max 45 %
	private Decision decider(double humidite, boolean enCours) {
		return service.decider(humidite, enCours, 25, 45);
	}

	@Test
	void demarreSousLeSeuilMin() {
		assertEquals(Decision.DEMARRER, decider(20, false));
	}

	@Test
	void neDemarrePasAuSeuilMinExact() {
		assertEquals(Decision.CONSERVER, decider(25, false));
	}

	@Test
	void resteArreteEntreLesSeuils() {
		assertEquals(Decision.CONSERVER, decider(35, false));
	}

	@Test
	void continueEntreLesSeuils() {
		assertEquals(Decision.CONSERVER, decider(35, true));
	}

	@Test
	void sArreteAuSeuilMaxExact() {
		assertEquals(Decision.ARRETER, decider(45, true));
	}

	@Test
	void resteArreteAuDessusDuSeuilMax() {
		assertEquals(Decision.CONSERVER, decider(60, false));
	}
}