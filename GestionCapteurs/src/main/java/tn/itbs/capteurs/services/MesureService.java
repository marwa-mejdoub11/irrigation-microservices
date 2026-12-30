package tn.itbs.capteurs.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import tn.itbs.capteurs.entities.Capteur;
import tn.itbs.capteurs.entities.EtatCapteur;
import tn.itbs.capteurs.entities.Mesure;
import tn.itbs.capteurs.entities.MesureEvent;
import tn.itbs.capteurs.entities.TypeCapteur;
import tn.itbs.capteurs.repositories.CapteurRepository;
import tn.itbs.capteurs.repositories.MesureRepository;

@Service
public class MesureService {

	private static final Logger log = LoggerFactory.getLogger(MesureService.class);

	@Autowired
	private MesureRepository mesureRepo;
	@Autowired
	private CapteurRepository capteurRepo;
	@Autowired
	private CapteurService capteurServ;
	@Autowired
	private RabbitTemplate rabbitTemp;
	@Autowired
	private StressService stressServ;
	public ResponseEntity<String> create(Mesure m) {
		// Erreur 404 si le capteur n'existe pas
		Capteur c = capteurServ.findById(m.getCapteurId());
		if (m.getDateMesure() == null) {
			m.setDateMesure(LocalDateTime.now());
		}
		mesureRepo.save(m);
		// Seule l'humidité d'un capteur actif sert à décider l'arrosage
		if (c.getType() == TypeCapteur.HUMIDITE && c.getEtat() == EtatCapteur.ACTIF) {
			publier(m, c);
			stressServ.verifier(c);
		}
		return ResponseEntity.ok("mesure ajoutée");
	}

	private void publier(Mesure m, Capteur c) {
		MesureEvent evt = new MesureEvent();
		evt.setEventId(UUID.randomUUID());
		evt.setType("MesureEnregistree");
		evt.setVersion(1);
		evt.setDateEmission(LocalDateTime.now());
		evt.setCapteurId(c.getId());
		evt.setParcelleId(c.getParcelleId());
		evt.setValeur(m.getValeur());
		evt.setUnite(m.getUnite());
		evt.setDateMesure(m.getDateMesure());
		try {
			rabbitTemp.convertAndSend("capteurs.mesures", "mesure.humidite.v1", evt);
			log.info("Mesure publiée : {}", evt);
		} catch (AmqpException e) {
			// La mesure reste en base, même si RabbitMQ est arrêté
			log.error("RabbitMQ indisponible, mesure non publiée : {}", e.getMessage());
		}
	}

	// Dernière mesure de chaque capteur d'humidité actif de la parcelle
	public List<Mesure> findDernieres(int parcelleId) {
		List<Mesure> dernieres = new ArrayList<>();
		List<Capteur> capteurs = capteurRepo.findByParcelleIdAndTypeAndEtat(
				parcelleId, TypeCapteur.HUMIDITE, EtatCapteur.ACTIF);
		for (Capteur c : capteurs) {
			mesureRepo.findFirstByCapteurIdOrderByDateMesureDesc(c.getId())
				.ifPresent(m -> dernieres.add(m));
		}
		return dernieres;
	}
}