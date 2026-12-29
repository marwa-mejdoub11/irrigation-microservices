package tn.itbs.capteurs.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import tn.itbs.capteurs.entities.Capteur;
import tn.itbs.capteurs.entities.EtatCapteur;
import tn.itbs.capteurs.entities.Mesure;
import tn.itbs.capteurs.entities.TypeCapteur;
import tn.itbs.capteurs.repositories.CapteurRepository;
import tn.itbs.capteurs.repositories.MesureRepository;

@Service
public class MesureService {

	@Autowired
	private MesureRepository mesureRepo;
	@Autowired
	private CapteurRepository capteurRepo;
	@Autowired
	private CapteurService capteurServ;

	public ResponseEntity<String> create(Mesure m) {
		// Erreur 404 si le capteur n'existe pas
		capteurServ.findById(m.getCapteurId());
		if (m.getDateMesure() == null) {
			m.setDateMesure(LocalDateTime.now());
		}
		mesureRepo.save(m);
		return ResponseEntity.ok("mesure ajoutée");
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
