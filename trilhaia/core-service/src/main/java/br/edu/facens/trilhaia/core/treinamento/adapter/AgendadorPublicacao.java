package br.edu.facens.trilhaia.core.treinamento.adapter;

import br.edu.facens.trilhaia.core.treinamento.application.SolicitarTreinamentoService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AgendadorPublicacao {

    private final SolicitarTreinamentoService servico;

    AgendadorPublicacao(SolicitarTreinamentoService servico) {
        this.servico = servico;
    }

    @Scheduled(fixedDelayString = "${trilhaia.publicador.intervalo-ms}")
    void publicar() {
        servico.publicarPendentes();
    }
}
