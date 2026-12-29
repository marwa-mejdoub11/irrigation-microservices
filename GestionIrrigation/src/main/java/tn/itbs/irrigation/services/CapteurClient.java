package tn.itbs.irrigation.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import tn.itbs.irrigation.entities.Mesure;
import tn.itbs.irrigation.entities.ResultatEvaluation;
import tn.itbs.irrigation.entities.SourceMesure;
import tn.itbs.irrigation.feign.CapteurFeign;
import tn.itbs.irrigation.repositories.DerniereMesureRepository;

@Service
public class CapteurClient {

	@Autowired
	private CapteurFeign capteurFeign;
	@Autowired
	private DerniereMesureRepository derniereRepo;

	@Retry(name = "capteurs", fallbackMethod = "secours")
	@CircuitBreaker(name = "capteurs")
	public ResultatEvaluation lire(int parcelleId) {
		List<Mesure> mesures = capteurFeign.getDernieres(parcelleId);
		ResultatEvaluation r = new ResultatEvaluation();
		if (mesures.isEmpty()) {
			r.setSource(SourceMesure.AUCUNE);
			return r;
		}
		double somme = 0;
		LocalDateTime date = mesures.get(0).getDateMesure();
		for (Mesure m : mesures) {
			somme = somme + m.getValeur();
			if (m.getDateMesure().isAfter(date)) {
				date = m.getDateMesure();
			}
		}
		r.setHumidite(somme / mesures.size());
		r.setDateMesure(date);
		r.setSource(SourceMesure.RECENTE);
		return r;
	}

	// Fallback : Capteurs ne répond pas, on prend la dernière mesure connue
	public ResultatEvaluation secours(int parcelleId, Throwable t) {
		ResultatEvaluation r = new ResultatEvaluation();
		r.setSource(SourceMesure.AUCUNE);
		derniereRepo.findById(parcelleId).ifPresent(d -> {
			r.setHumidite(d.getHumidite());
			r.setDateMesure(d.getDateMesure());
			r.setSource(SourceMesure.SECOURS);
		});
		return r;
	}
}