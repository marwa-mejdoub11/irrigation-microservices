package tn.itbs.capteurs.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.itbs.capteurs.entities.Capteur;
import tn.itbs.capteurs.services.CapteurService;

@RestController
@RequestMapping("/capteur")
public class CapteurController {

	@Autowired
	private CapteurService capteurServ;

	@PostMapping("/")
	public ResponseEntity<String> create(@RequestBody Capteur capteur) {
		return capteurServ.create(capteur);
	}

	@PutMapping("/{id}")
	public ResponseEntity<String> update(@PathVariable int id, @RequestBody Capteur capteur) {
		return capteurServ.update(id, capteur);
	}

	@GetMapping("/{id}")
	public Capteur get(@PathVariable int id) {
		return capteurServ.findById(id);
	}

	@GetMapping("/")
	public List<Capteur> getAll() {
		return capteurServ.findAll();
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> delete(@PathVariable int id) {
		return capteurServ.delete(id);
	}
}