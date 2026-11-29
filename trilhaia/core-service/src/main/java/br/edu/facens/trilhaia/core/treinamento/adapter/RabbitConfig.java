package br.edu.facens.trilhaia.core.treinamento.adapter;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Topologia idêntica à declarada pelo worker Python (ml-service/worker.py). */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "treinamento.exchange";
    public static final String DLX = "treinamento.dlx";
    public static final String FILA_SOLICITACOES = "ml.treinamento";
    public static final String FILA_STATUS = "core.treinamento.status";
    public static final String FILA_MORTAS = "ml.treinamento.dlq";
    public static final String CHAVE_SOLICITADO = "treinamento.solicitado";
    public static final String CHAVE_STATUS = "treinamento.status";
    public static final String CHAVE_FALHA = "treinamento.falha";

    @Bean
    Declarables topologia() {
        DirectExchange exchange = new DirectExchange(EXCHANGE, true, false);
        DirectExchange dlx = new DirectExchange(DLX, true, false);
        Queue solicitacoes = QueueBuilder.durable(FILA_SOLICITACOES)
                .deadLetterExchange(DLX).deadLetterRoutingKey(CHAVE_FALHA).build();
        Queue status = QueueBuilder.durable(FILA_STATUS).build();
        Queue mortas = QueueBuilder.durable(FILA_MORTAS).build();
        return new Declarables(exchange, dlx, solicitacoes, status, mortas,
                BindingBuilder.bind(solicitacoes).to(exchange).with(CHAVE_SOLICITADO),
                BindingBuilder.bind(status).to(exchange).with(CHAVE_STATUS),
                BindingBuilder.bind(mortas).to(dlx).with(CHAVE_FALHA));
    }

    @Bean
    MessageConverter conversorJson() {
        return new Jackson2JsonMessageConverter();
    }
}
