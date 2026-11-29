package br.edu.facens.trilhaia.ia.domain;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record Autorizacao(UUID id, UUID colaboradorId, Set<Escopo> escopos, Instant expiraEm, boolean revogada) {

    public boolean valida(Instant agora) {
        return !revogada && agora.isBefore(expiraEm);
    }

    public Autorizacao revogar() {
        return new Autorizacao(id, colaboradorId, escopos, expiraEm, true);
    }
}
