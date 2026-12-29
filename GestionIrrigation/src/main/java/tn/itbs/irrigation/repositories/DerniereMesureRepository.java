package tn.itbs.irrigation.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.itbs.irrigation.entities.DerniereMesure;

public interface DerniereMesureRepository extends JpaRepository<DerniereMesure, Integer> {
}