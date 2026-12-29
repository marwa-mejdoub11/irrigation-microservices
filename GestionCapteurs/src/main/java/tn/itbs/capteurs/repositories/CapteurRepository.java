package tn.itbs.capteurs.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.itbs.capteurs.entities.Capteur;

public interface CapteurRepository extends JpaRepository<Capteur, Integer> {

}
