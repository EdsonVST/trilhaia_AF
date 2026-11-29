package br.edu.facens.trilhaia.ia.application;

import br.edu.facens.trilhaia.ia.domain.*;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/** Consentimento e trilha de auditoria (em memória nesta versão). */
public class AutorizacaoService {

    private final Map<UUID, Autorizacao> autorizacoes = new ConcurrentHashMap<>();
    private final List<Auditoria> auditoria = new CopyOnWriteArrayList<>();

    public Autorizacao conceder(UUID colaboradorId, Set<Escopo> escopos) {
        if (colaboradorId == null || escopos == null || escopos.isEmpty())
            throw new IllegalArgumentException("Informe o colaborador e ao menos uma permissão");
        Autorizacao a = new Autorizacao(UUID.randomUUID(), colaboradorId, Set.copyOf(escopos),
                Instant.now().plus(Duration.ofMinutes(15)), false);
        autorizacoes.put(a.id(), a);
        return a;
    }

    public Autorizacao exigirValida(UUID id) {
        Autorizacao a = id == null ? null : autorizacoes.get(id);
        if (a == null || !a.valida(Instant.now()))
            throw new AcessoNegado("Autorização inexistente, expirada ou revogada");
        return a;
    }

    public void revogar(UUID id) {
        autorizacoes.computeIfPresent(id, (k, a) -> a.revogar());
    }

    public void auditar(UUID autorizacaoId, String ferramenta, boolean permitido) {
        auditoria.add(new Auditoria(Instant.now(), autorizacaoId, ferramenta, permitido));
    }

    public List<Auditoria> auditoria(UUID autorizacaoId) {
        return auditoria.stream().filter(a -> a.autorizacaoId().equals(autorizacaoId)).toList();
    }
}
