package tn.itbs.capteurs.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import tn.itbs.capteurs.entities.Capteur;
import tn.itbs.capteurs.repositories.CapteurRepository;

@Service
public class CapteurService {

	@Autowired
	private CapteurRepository capteurRepo;

	public ResponseEntity<String> create(Capteur c) {
		capteurRepo.findById(c.getId())
			.ifPresent(p -> {
				throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "Capteur existe déjà");
			});
		capteurRepo.save(c);
		return ResponseEntity.ok("capteur ajouté");
	}

	public ResponseEntity<String> update(int id, Capteur capteur) {
		Capteur c = findById(id);
		c.setType(capteur.getType());
		c.setLocalisation(capteur.getLocalisation());
		c.setEtat(capteur.getEtat());
		c.setDateInstallation(capteur.getDateInstallation());
		c.setParcelleId(capteur.getParcelleId());
		capteurRepo.save(c);
		return ResponseEntity.ok("capteur mis à jour");
	}

	public ResponseEntity<String> delete(int id) {
		capteurRepo.delete(findById(id));
		return ResponseEntity.ok("capteur supprimé");
	}

	public Capteur findById(int id) {
		return capteurRepo.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Capteur n'existe pas"));
	}

	public List<Capteur> findAll() {
		return capteurRepo.findAll();
	}
}