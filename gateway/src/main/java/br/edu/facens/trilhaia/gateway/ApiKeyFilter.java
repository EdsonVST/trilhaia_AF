package br.edu.facens.trilhaia.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/** Preocupações transversais centralizadas: autenticação por chave e ID de correlação. */
@Component
public class ApiKeyFilter implements GlobalFilter, Ordered {

    private final String chave;

    ApiKeyFilter(@Value("${trilhaia.api-key}") String chave) {
        this.chave = chave;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String correlacao = UUID.randomUUID().toString();
        exchange.getResponse().getHeaders().add("X-Correlation-Id", correlacao);
        if (!chave.equals(exchange.getRequest().getHeaders().getFirst("X-API-Key"))) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
        var requisicao = exchange.getRequest().mutate().header("X-Correlation-Id", correlacao).build();
        return chain.filter(exchange.mutate().request(requisicao).build());
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
