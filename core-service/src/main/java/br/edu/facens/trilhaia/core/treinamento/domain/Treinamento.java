package br.edu.facens.trilhaia.core.treinamento.domain;

import java.time.Instant;
import java.util.UUID;

public class Treinamento {

    private final UUID id;
    private final int amostras;
    private final Instant criadoEm;
    private StatusTreinamento status;
    private Instant atualizadoEm;
    private String mensagem;
    private Double acuracia;
    private String historico;

    public Treinamento(UUID id, int amostras, StatusTreinamento status, Instant criadoEm, Instant atualizadoEm,
                       String mensagem, Double acuracia, String historico) {
        this.id = id;
        this.amostras = amostras;
        this.status = status;
        this.criadoEm = criadoEm;
        this.atualizadoEm = atualizadoEm;
        this.mensagem = mensagem;
        this.acuracia = acuracia;
        this.historico = historico;
    }

    public static Treinamento novo(int amostras) {
        if (amostras < 100 || amostras > 20000)
            throw new IllegalArgumentException("Amostras deve estar entre 100 e 20000");
        Instant agora = Instant.now();
        return new Treinamento(UUID.randomUUID(), amostras, StatusTreinamento.PENDENTE, agora, agora,
                "Solicitação aceita", null, linha(agora, StatusTreinamento.PENDENTE));
    }

    /** Aplica um evento. Eventos repetidos ou atrasados são ignorados (idempotência). */
    public boolean avancar(StatusTreinamento novo, String mensagem, Double acuracia) {
        if (!status.podeIrPara(novo)) return false;
        this.status = novo;
        this.mensagem = mensagem;
        if (acuracia != null) this.acuracia = acuracia;
        this.atualizadoEm = Instant.now();
        this.historico += linha(atualizadoEm, novo);
        return true;
    }

    public static String linha(Instant quando, StatusTreinamento status) {
        return quando + " " + status + "\n";
    }

    public UUID getId() { return id; }
    public int getAmostras() { return amostras; }
    public StatusTreinamento getStatus() { return status; }
    public Instant getCriadoEm() { return criadoEm; }
    public Instant getAtualizadoEm() { return atualizadoEm; }
    public String getMensagem() { return mensagem; }
    public Double getAcuracia() { return acuracia; }
    public String getHistorico() { return historico; }
}
