package tn.itbs.irrigation.services;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import tn.itbs.irrigation.entities.Parcelle;
import tn.itbs.irrigation.repositories.ParcelleRepository;

@Service
public class ParcelleService {

	@Autowired
	private ParcelleRepository parcelleRepo;

	public ResponseEntity<String> create(Parcelle p) {
		verifierSeuils(p);
		parcelleRepo.findById(p.getId())
			.ifPresent(x -> {
				throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "Parcelle existe déjà");
			});
		parcelleRepo.save(p);
		return ResponseEntity.ok("parcelle ajoutée");
	}

	public ResponseEntity<String> update(int id, Parcelle parcelle) {
		verifierSeuils(parcelle);
		Parcelle p = findById(id);
		p.setNom(parcelle.getNom());
		p.setSuperficie(parcelle.getSuperficie());
		p.setSeuilHumiditeMin(parcelle.getSeuilHumiditeMin());
		p.setSeuilHumiditeMax(parcelle.getSeuilHumiditeMax());
		p.setDebit(parcelle.getDebit());
		p.setDureeMaxArrosage(parcelle.getDureeMaxArrosage());
		p.setDelaiMinEntreArrosages(parcelle.getDelaiMinEntreArrosages());
		parcelleRepo.save(p);
		return ResponseEntity.ok("parcelle mise à jour");
	}

	public ResponseEntity<String> delete(int id) {
		parcelleRepo.delete(findById(id));
		return ResponseEntity.ok("parcelle supprimée");
	}

	public Parcelle findById(int id) {
		return parcelleRepo.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parcelle n'existe pas"));
	}

	public List<Parcelle> findAll() {
		return parcelleRepo.findAll();
	}

	// L'hystérésis a besoin d'un écart entre les deux seuils
	private void verifierSeuils(Parcelle p) {
		if (p.getSeuilHumiditeMin() >= p.getSeuilHumiditeMax()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le seuil min doit être inférieur au seuil max");
		}
	}
}
