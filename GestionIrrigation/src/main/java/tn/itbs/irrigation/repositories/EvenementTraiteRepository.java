package tn.itbs.irrigation.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.itbs.irrigation.entities.EvenementTraite;

public interface EvenementTraiteRepository extends JpaRepository<EvenementTraite, String> {
}