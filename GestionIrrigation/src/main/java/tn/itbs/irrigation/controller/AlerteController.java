package tn.itbs.irrigation.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.itbs.irrigation.entities.AlerteStress;
import tn.itbs.irrigation.services.AlerteService;

@RestController
@RequestMapping("/alerte")
public class AlerteController {

	@Autowired
	private AlerteService alerteServ;

	@GetMapping("/parcelle/{parcelleId}")
	public List<AlerteStress> get(@PathVariable int parcelleId) {
		return alerteServ.findByParcelle(parcelleId);
	}
}