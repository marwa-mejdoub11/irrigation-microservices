package tn.itbs.capteurs.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.itbs.capteurs.entities.Mesure;

public interface MesureRepository extends JpaRepository<Mesure, Integer> {

	Optional<Mesure> findFirstByCapteurIdOrderByDateMesureDesc(int capteurId);
	List<Mesure> findTop4ByCapteurIdOrderByDateMesureDescIdDesc(int capteurId);
}
