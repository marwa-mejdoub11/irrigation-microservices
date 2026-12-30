package tn.itbs.irrigation.services;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import tn.itbs.irrigation.entities.ActionIrrigation;
import tn.itbs.irrigation.entities.Decision;
import tn.itbs.irrigation.entities.Parcelle;
import tn.itbs.irrigation.entities.StatutAction;
import tn.itbs.irrigation.repositories.ActionIrrigationRepository;
import tn.itbs.irrigation.repositories.ParcelleRepository;

@Service
public class ActionIrrigationService {

	@Autowired
	private ActionIrrigationRepository actionRepo;
	@Autowired
	private ParcelleService parcelleServ;
	@Autowired
	private ParcelleRepository parcelleRepo;
	// La règle d'hystérésis
	public Decision decider(double humidite, boolean enCours, double min, double max) {
		if (!enCours && humidite < min) {
			return Decision.DEMARRER;
		}
		if (enCours && humidite >= max) {
			return Decision.ARRETER;
		}
		return Decision.CONSERVER;
	}

	@Transactional
	public Decision evaluer(int parcelleId, double humidite) {
		Parcelle p = parcelleServ.findById(parcelleId);
		Optional<ActionIrrigation> enCours = actionRepo
				.findFirstByParcelleIdAndStatut(parcelleId, StatutAction.EN_COURS);

		Decision d = decider(humidite, enCours.isPresent(),
				p.getSeuilHumiditeMin(), p.getSeuilHumiditeMax());

		if (d == Decision.DEMARRER) {
			if (!delaiRespecte(p)) {
				return Decision.CONSERVER;
			}
			demarrer(p, humidite);
		}
		if (d == Decision.ARRETER) {
			arreter(p, enCours.get(), StatutAction.TERMINEE);
		}
		return d;
	}

	public List<ActionIrrigation> historique(int parcelleId) {
		return actionRepo.findByParcelleIdOrderByDateDebutDesc(parcelleId);
	}

	private void demarrer(Parcelle p, double humidite) {
		ActionIrrigation a = new ActionIrrigation();
		a.setParcelleId(p.getId());
		a.setDateDebut(LocalDateTime.now());
		a.setStatut(StatutAction.EN_COURS);
		a.setMotif("Humidité " + humidite + " % sous le seuil min " + p.getSeuilHumiditeMin() + " %");
		actionRepo.save(a);
	}

	private void arreter(Parcelle p, ActionIrrigation a, StatutAction statut) {
		a.setDateFin(LocalDateTime.now());
		double minutes = Duration.between(a.getDateDebut(), a.getDateFin()).getSeconds() / 60.0;
		a.setDuree(minutes);
		a.setVolumeEau(p.getDebit() * minutes / 60);
		a.setStatut(statut);
		actionRepo.save(a);
	}

	// Vrai si le dernier arrosage est fini depuis assez longtemps
	private boolean delaiRespecte(Parcelle p) {
		List<ActionIrrigation> actions = historique(p.getId());
		if (actions.isEmpty()) {
			return true;
		}
		LocalDateTime finDelai = actions.get(0).getDateFin().plusMinutes(p.getDelaiMinEntreArrosages());
		return LocalDateTime.now().isAfter(finDelai);
	}
	// Sécurité : arrête les arrosages qui dépassent la durée maximale
	@Transactional
	public int arreterTropLongs() {
		int nombre = 0;
		for (ActionIrrigation a : actionRepo.findByStatut(StatutAction.EN_COURS)) {
			Optional<Parcelle> p = parcelleRepo.findById(a.getParcelleId());
			if (p.isEmpty()) {
				continue;
			}
			LocalDateTime limite = a.getDateDebut().plusMinutes(p.get().getDureeMaxArrosage());
			if (LocalDateTime.now().isAfter(limite)) {
				a.setMotif(a.getMotif() + ", arrêt après la durée maximale");
				arreter(p.get(), a, StatutAction.INTERROMPUE);
				nombre++;
			}
		}
		return nombre;
	}
}