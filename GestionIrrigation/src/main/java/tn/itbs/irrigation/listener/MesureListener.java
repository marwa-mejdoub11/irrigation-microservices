package tn.itbs.irrigation.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import tn.itbs.irrigation.entities.MesureEvent;
import tn.itbs.irrigation.services.TraitementMesureService;

@Component
public class MesureListener {

	@Autowired
	private TraitementMesureService traitementServ;

	@RabbitListener(queues = "irrigation.mesures")
	public void recevoir(MesureEvent evt) {
		traitementServ.traiter(evt);
	}
}