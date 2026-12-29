package tn.itbs.irrigation.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import tn.itbs.irrigation.entities.ActionIrrigation;
import tn.itbs.irrigation.entities.Decision;
import tn.itbs.irrigation.entities.ResultatEvaluation;
import tn.itbs.irrigation.services.ActionIrrigationService;
import tn.itbs.irrigation.services.EvaluationService;
@RestController
@RequestMapping("/action")
public class ActionIrrigationController {

	@Autowired
	private ActionIrrigationService actionServ;
	@Autowired
	private EvaluationService evaluationServ;
	@PostMapping("/evaluer/{parcelleId}")
	public ResultatEvaluation evaluer(@PathVariable int parcelleId) {
		return evaluationServ.evaluer(parcelleId);
	}

	@GetMapping("/parcelle/{parcelleId}")
	public List<ActionIrrigation> historique(@PathVariable int parcelleId) {
		return actionServ.historique(parcelleId);
	}
}
