package tn.itbs.irrigation.services;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import tn.itbs.irrigation.entities.Decision;
import tn.itbs.irrigation.entities.DerniereMesure;
import tn.itbs.irrigation.entities.ResultatEvaluation;
import tn.itbs.irrigation.entities.SourceMesure;
import tn.itbs.irrigation.repositories.DerniereMesureRepository;

@Service
public class EvaluationService {

	@Autowired
	private CapteurClient capteurClient;
	@Autowired
	private ActionIrrigationService actionServ;
	@Autowired
	private DerniereMesureRepository derniereRepo;

	@Value("${irrigation.validite-mesure-minutes}")
	private int validite;

	public ResultatEvaluation evaluer(int parcelleId) {
		ResultatEvaluation r = capteurClient.lire(parcelleId);
		r.setDecision(Decision.CONSERVER);

		if (r.getSource() == SourceMesure.AUCUNE) {
			return r;
		}
		if (r.getSource() == SourceMesure.RECENTE) {
			memoriser(parcelleId, r);
		}
		// Mesure trop ancienne : on ne prend aucune décision
		if (r.getDateMesure().isBefore(LocalDateTime.now().minusMinutes(validite))) {
			r.setSource(SourceMesure.EXPIREE);
			return r;
		}
		r.setDecision(actionServ.evaluer(parcelleId, r.getHumidite()));
		return r;
	}

	private void memoriser(int parcelleId, ResultatEvaluation r) {
		DerniereMesure d = new DerniereMesure();
		d.setParcelleId(parcelleId);
		d.setHumidite(r.getHumidite());
		d.setDateMesure(r.getDateMesure());
		derniereRepo.save(d);
	}
}