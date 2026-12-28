package tn.itbs.gateway.filters;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class JournalisationFilter implements GlobalFilter {

	private static final Logger log = LoggerFactory.getLogger(JournalisationFilter.class);

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		String id = UUID.randomUUID().toString();
		ServerHttpRequest request = exchange.getRequest().mutate()
				.header("X-Correlation-Id", id)
				.build();
		log.info("[{}] {} {}", id, request.getMethod(), request.getURI().getPath());
		return chain.filter(exchange.mutate().request(request).build());
	}
}