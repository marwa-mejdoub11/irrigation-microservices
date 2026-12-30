package tn.itbs.irrigation.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

	@Bean
	public TopicExchange mesuresExchange() {
		return new TopicExchange("capteurs.mesures", true, false);
	}

	// Queue principale : un message rejeté part vers irrigation.dlx
	@Bean
	public Queue mesuresQueue() {
		return QueueBuilder.durable("irrigation.mesures")
				.deadLetterExchange("irrigation.dlx")
				.deadLetterRoutingKey("mesures.dlq")
				.build();
	}

	@Bean
	public Binding mesuresBinding() {
		return BindingBuilder.bind(mesuresQueue()).to(mesuresExchange()).with("mesure.humidite.v1");
	}

	@Bean
	public DirectExchange dlx() {
		return new DirectExchange("irrigation.dlx", true, false);
	}

	@Bean
	public Queue mesuresDlq() {
		return QueueBuilder.durable("irrigation.mesures.dlq").build();
	}

	@Bean
	public Binding dlqBinding() {
		return BindingBuilder.bind(mesuresDlq()).to(dlx()).with("mesures.dlq");
	}

	@Bean
	public MessageConverter messageConverter() {
		return new JacksonJsonMessageConverter();
	}
	@Bean
	public Queue stressQueue() {
		return QueueBuilder.durable("irrigation.stress")
				.deadLetterExchange("irrigation.dlx")
				.deadLetterRoutingKey("mesures.dlq")
				.build();
	}

	@Bean
	public Binding stressBinding() {
		return BindingBuilder.bind(stressQueue()).to(mesuresExchange()).with("stress.olivier.v1");
	}
}