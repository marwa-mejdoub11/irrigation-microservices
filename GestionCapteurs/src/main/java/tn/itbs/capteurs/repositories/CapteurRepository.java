package tn.itbs.capteurs.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.itbs.capteurs.entities.Capteur;
import tn.itbs.capteurs.entities.EtatCapteur;
import tn.itbs.capteurs.entities.TypeCapteur;

public interface CapteurRepository extends JpaRepository<Capteur, Integer> {
	List<Capteur> findByParcelleIdAndTypeAndEtat(int parcelleId, TypeCapteur type, EtatCapteur etat);
}
