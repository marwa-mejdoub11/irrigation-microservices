package tn.itbs.irrigation.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.itbs.irrigation.entities.ActionIrrigation;
import tn.itbs.irrigation.entities.StatutAction;

public interface ActionIrrigationRepository extends JpaRepository<ActionIrrigation, Integer> {

	Optional<ActionIrrigation> findFirstByParcelleIdAndStatut(int parcelleId, StatutAction statut);

	List<ActionIrrigation> findByParcelleIdOrderByDateDebutDesc(int parcelleId);
	List<ActionIrrigation> findByStatut(StatutAction statut);
}
