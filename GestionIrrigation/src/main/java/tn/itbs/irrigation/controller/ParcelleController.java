package tn.itbs.irrigation.controller;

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

import tn.itbs.irrigation.entities.Parcelle;
import tn.itbs.irrigation.services.ParcelleService;

@RestController
@RequestMapping("/parcelle")
public class ParcelleController {

	@Autowired
	private ParcelleService parcelleServ;

	@PostMapping("/")
	public ResponseEntity<String> create(@RequestBody Parcelle parcelle) {
		return parcelleServ.create(parcelle);
	}

	@PutMapping("/{id}")
	public ResponseEntity<String> update(@PathVariable int id, @RequestBody Parcelle parcelle) {
		return parcelleServ.update(id, parcelle);
	}

	@GetMapping("/{id}")
	public Parcelle get(@PathVariable int id) {
		return parcelleServ.findById(id);
	}

	@GetMapping("/")
	public List<Parcelle> getAll() {
		return parcelleServ.findAll();
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> delete(@PathVariable int id) {
		return parcelleServ.delete(id);
	}
}
