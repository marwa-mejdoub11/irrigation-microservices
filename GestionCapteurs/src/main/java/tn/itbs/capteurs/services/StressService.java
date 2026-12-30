package tn.itbs.capteurs.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import tn.itbs.capteurs.entities.Capteur;
import tn.itbs.capteurs.entities.Mesure;
import tn.itbs.capteurs.entities.StressHydriqueEvent;
import tn.itbs.capteurs.repositories.MesureRepository;

@Service
public class StressService {

	private static final Logger log = LoggerFactory.getLogger(StressService.class);

	@Autowired
	private MesureRepository mesureRepo;
	@Autowired
	private RabbitTemplate rabbitTemp;

	@Value("${filiere.seuil-critique}")
	private double seuilCritique;

	public void verifier(Capteur c) {
		List<Mesure> m = mesureRepo.findTop4ByCapteurIdOrderByDateMesureDescIdDesc(c.getId());
		if (m.size() < 3) {
			return;
		}
		boolean troisSousSeuil = m.get(0).getValeur() < seuilCritique
				&& m.get(1).getValeur() < seuilCritique
				&& m.get(2).getValeur() < seuilCritique;
		// La 4e évite de renvoyer la même alerte à chaque nouvelle mesure
		boolean dejaSignale = m.size() == 4 && m.get(3).getValeur() < seuilCritique;

		if (troisSousSeuil && !dejaSignale) {
			publier(c, m.get(0).getValeur());
		}
	}

	private void publier(Capteur c, double humidite) {
		StressHydriqueEvent evt = new StressHydriqueEvent();
		evt.setEventId(UUID.randomUUID());
		evt.setType("StressHydriqueOlivier");
		evt.setVersion(1);
		evt.setDateEmission(LocalDateTime.now());
		evt.setCapteurId(c.getId());
		evt.setParcelleId(c.getParcelleId());
		evt.setHumidite(humidite);
		evt.setSeuilCritique(seuilCritique);
		try {
			rabbitTemp.convertAndSend("capteurs.mesures", "stress.olivier.v1", evt);
			log.warn("Stress hydrique publié : {}", evt);
		} catch (AmqpException e) {
			log.error("RabbitMQ indisponible, alerte non publiée : {}", e.getMessage());
		}
	}
}