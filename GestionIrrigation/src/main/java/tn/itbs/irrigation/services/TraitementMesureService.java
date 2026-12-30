package tn.itbs.irrigation.services;

import java.time.LocalDateTime;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.itbs.irrigation.entities.Decision;
import tn.itbs.irrigation.entities.DerniereMesure;
import tn.itbs.irrigation.entities.EvenementTraite;
import tn.itbs.irrigation.entities.MesureEvent;
import tn.itbs.irrigation.repositories.DerniereMesureRepository;
import tn.itbs.irrigation.repositories.EvenementTraiteRepository;

@Service
public class TraitementMesureService {

	private static final Logger log = LoggerFactory.getLogger(TraitementMesureService.class);

	@Autowired
	private EvenementTraiteRepository evenementRepo;
	@Autowired
	private DerniereMesureRepository derniereRepo;
	@Autowired
	private ParcelleService parcelleServ;
	@Autowired
	private ActionIrrigationService actionServ;

	@Value("${irrigation.validite-mesure-minutes}")
	private int validite;

	// Tout est enregistré ensemble, ou rien
	@Transactional
	public void traiter(MesureEvent evt) {
		String id = evt.getEventId().toString();
		if (evenementRepo.existsById(id)) {
			log.info("Evénement {} déjà traité, ignoré", id);
			return;
		}
		// Parcelle inconnue : erreur, puis retry, puis DLQ
		parcelleServ.findById(evt.getParcelleId());

		if (estUtilisable(evt)) {
			memoriser(evt);
			Decision d = actionServ.evaluer(evt.getParcelleId(), evt.getValeur());
			log.info("Parcelle {} : humidité {} %, décision {}", evt.getParcelleId(), evt.getValeur(), d);
		} else {
			log.info("Mesure trop ancienne ou en retard, aucune décision");
		}

		EvenementTraite e = new EvenementTraite();
		e.setEventId(id);
		e.setDateTraitement(LocalDateTime.now());
		evenementRepo.save(e);
	}

	private boolean estUtilisable(MesureEvent evt) {
		if (evt.getDateMesure().isBefore(LocalDateTime.now().minusMinutes(validite))) {
			return false;
		}
		Optional<DerniereMesure> d = derniereRepo.findById(evt.getParcelleId());
		return d.isEmpty() || !evt.getDateMesure().isBefore(d.get().getDateMesure());
	}

	private void memoriser(MesureEvent evt) {
		DerniereMesure d = new DerniereMesure();
		d.setParcelleId(evt.getParcelleId());
		d.setHumidite(evt.getValeur());
		d.setDateMesure(evt.getDateMesure());
		derniereRepo.save(d);
	}
}