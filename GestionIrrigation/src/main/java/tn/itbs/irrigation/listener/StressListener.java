package tn.itbs.irrigation.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import tn.itbs.irrigation.entities.StressHydriqueEvent;
import tn.itbs.irrigation.services.AlerteService;

@Component
public class StressListener {

	@Autowired
	private AlerteService alerteServ;

	@RabbitListener(queues = "irrigation.stress")
	public void recevoir(StressHydriqueEvent evt) {
		alerteServ.traiter(evt);
	}
}