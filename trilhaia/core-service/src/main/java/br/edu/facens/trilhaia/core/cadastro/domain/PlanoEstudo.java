package br.edu.facens.trilhaia.core.cadastro.domain;

import java.time.Instant;
import java.util.UUID;

public record PlanoEstudo(UUID id, UUID colaboradorId, String conteudo, Instant criadoEm) {

    public PlanoEstudo {
        if (conteudo == null || conteudo.isBlank()) throw new IllegalArgumentException("Plano vazio");
        if (conteudo.length() > 4000) conteudo = conteudo.substring(0, 4000);
    }
}
