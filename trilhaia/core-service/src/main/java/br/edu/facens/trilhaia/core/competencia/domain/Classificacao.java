package br.edu.facens.trilhaia.core.competencia.domain;

import java.time.Instant;
import java.util.UUID;

/** Registro histórico, usado para acompanhar a evolução do colaborador. */
public record Classificacao(UUID id, UUID colaboradorId, String nivel, double confianca,
                            String versaoModelo, double notaAvaliacao, Instant criadaEm) {
}
