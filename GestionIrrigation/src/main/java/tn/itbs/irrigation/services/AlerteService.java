package tn.itbs.irrigation.services;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.itbs.irrigation.entities.AlerteStress;
import tn.itbs.irrigation.entities.EvenementTraite;
import tn.itbs.irrigation.entities.StressHydriqueEvent;
import tn.itbs.irrigation.repositories.AlerteStressRepository;
import tn.itbs.irrigation.repositories.EvenementTraiteRepository;

@Service
public class AlerteService {

	private static final Logger log = LoggerFactory.getLogger(AlerteService.class);

	@Autowired
	private AlerteStressRepository alerteRepo;
	@Autowired
	private EvenementTraiteRepository evenementRepo;
	@Autowired
	private ParcelleService parcelleServ;

	@Transactional
	public void traiter(StressHydriqueEvent evt) {
		String id = evt.getEventId().toString();
		if (evenementRepo.existsById(id)) {
			log.info("Alerte {} déjà traitée, ignorée", id);
			return;
		}
		parcelleServ.findById(evt.getParcelleId());

		AlerteStress a = new AlerteStress();
		a.setParcelleId(evt.getParcelleId());
		a.setCapteurId(evt.getCapteurId());
		a.setHumidite(evt.getHumidite());
		a.setDateAlerte(LocalDateTime.now());
		a.setMessage("Stress hydrique : 3 mesures de suite sous " + evt.getSeuilCritique() + " %");
		alerteRepo.save(a);

		EvenementTraite e = new EvenementTraite();
		e.setEventId(id);
		e.setDateTraitement(LocalDateTime.now());
		evenementRepo.save(e);
		log.warn("Alerte stress hydrique, parcelle {}", evt.getParcelleId());
	}

	public List<AlerteStress> findByParcelle(int parcelleId) {
		return alerteRepo.findByParcelleIdOrderByDateAlerteDesc(parcelleId);
	}
}