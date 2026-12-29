package tn.itbs.irrigation.feign;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import tn.itbs.irrigation.entities.Mesure;

@FeignClient(name = "CAPTEURS-SERVICE")
public interface CapteurFeign {

	@GetMapping("/mesure/parcelle/{parcelleId}")
	public List<Mesure> getDernieres(@PathVariable("parcelleId") int parcelleId);
}
