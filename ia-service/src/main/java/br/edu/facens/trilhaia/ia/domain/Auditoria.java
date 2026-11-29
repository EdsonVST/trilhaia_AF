package br.edu.facens.trilhaia.ia.domain;

import java.time.Instant;
import java.util.UUID;

public record Auditoria(Instant quando, UUID autorizacaoId, String ferramenta, boolean permitido) {
}
