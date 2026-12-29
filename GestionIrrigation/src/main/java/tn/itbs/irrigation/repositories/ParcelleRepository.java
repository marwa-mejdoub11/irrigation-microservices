package tn.itbs.irrigation.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.itbs.irrigation.entities.Parcelle;

public interface ParcelleRepository extends JpaRepository<Parcelle, Integer> {
}