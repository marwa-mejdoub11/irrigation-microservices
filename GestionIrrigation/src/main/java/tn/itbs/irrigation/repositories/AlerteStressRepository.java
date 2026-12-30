package tn.itbs.irrigation.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.itbs.irrigation.entities.AlerteStress;

public interface AlerteStressRepository extends JpaRepository<AlerteStress, Integer> {

	List<AlerteStress> findByParcelleIdOrderByDateAlerteDesc(int parcelleId);
}