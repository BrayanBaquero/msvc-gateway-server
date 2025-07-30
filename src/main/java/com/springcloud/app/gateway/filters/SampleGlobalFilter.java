package com.springcloud.app.gateway.filters;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Optional;


@Component
public class SampleGlobalFilter implements GlobalFilter, Ordered {
    private final Logger logger = LoggerFactory.getLogger(SampleGlobalFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        logger.info("Ejcutando el filtro antes del request");

        exchange.getRequest().mutate().headers(h -> h.add("token","asdf")).build();
        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate().headers(h -> h.add("token","asdf")).build();
        ServerWebExchange newExchange = exchange.mutate().request(mutatedRequest).build();
        return chain.filter(newExchange).then(Mono.fromRunnable(() -> {
            logger.info("Ejecutando filtro POST response");
            String token  = newExchange.getRequest().getHeaders().getFirst("token");
            logger.info("token: "+ token);

            Optional.ofNullable(newExchange.getRequest().getHeaders().getFirst("token")).ifPresent(value->{
                logger.info("token2:{}",value);
                exchange.getResponse().getHeaders().add("token",value);
            });


            newExchange.getResponse().getCookies().add("color", ResponseCookie.from("color","red").build());
           // newExchange.getResponse().getHeaders().setContentType(MediaType.TEXT_PLAIN);
        }));
    }

    @Override
    public int getOrder() {
        return 100;
    }
}
