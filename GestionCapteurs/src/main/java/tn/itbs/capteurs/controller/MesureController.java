package tn.itbs.capteurs.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.itbs.capteurs.entities.Mesure;
import tn.itbs.capteurs.services.MesureService;

@RestController
@RequestMapping("/mesure")
public class MesureController {

	@Autowired
	private MesureService mesureServ;

	@PostMapping("/")
	public ResponseEntity<String> create(@RequestBody Mesure mesure) {
		return mesureServ.create(mesure);
	}

	@GetMapping("/parcelle/{parcelleId}")
	public List<Mesure> getDernieres(@PathVariable int parcelleId) {
		return mesureServ.findDernieres(parcelleId);
	}
}
