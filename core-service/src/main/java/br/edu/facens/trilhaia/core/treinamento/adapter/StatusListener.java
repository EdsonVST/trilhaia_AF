package br.edu.facens.trilhaia.core.treinamento.adapter;

import br.edu.facens.trilhaia.core.treinamento.application.AcompanharTreinamentoService;
import br.edu.facens.trilhaia.core.treinamento.domain.StatusTreinamento;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Consome os eventos de andamento publicados pelo worker (RF05). */
@Component
public class StatusListener {

    record EventoStatus(UUID id, StatusTreinamento status, String mensagem, Double acuracia) {}

    private final AcompanharTreinamentoService servico;

    StatusListener(AcompanharTreinamentoService servico) {
        this.servico = servico;
    }

    @RabbitListener(queues = RabbitConfig.FILA_STATUS)
    void receber(EventoStatus e) {
        servico.registrarEvento(e.id(), e.status(), e.mensagem(), e.acuracia());
    }
}
