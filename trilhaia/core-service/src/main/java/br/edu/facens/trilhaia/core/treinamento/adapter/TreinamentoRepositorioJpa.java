package br.edu.facens.trilhaia.core.treinamento.adapter;

import br.edu.facens.trilhaia.core.treinamento.application.TreinamentoRepositorio;
import br.edu.facens.trilhaia.core.treinamento.domain.StatusTreinamento;
import br.edu.facens.trilhaia.core.treinamento.domain.Treinamento;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class TreinamentoRepositorioJpa implements TreinamentoRepositorio {

    private final TreinamentoJpa jpa;

    TreinamentoRepositorioJpa(TreinamentoJpa jpa) {
        this.jpa = jpa;
    }

    @Override
    public Treinamento salvar(Treinamento t) {
        TreinamentoEntity e = new TreinamentoEntity();
        e.id = t.getId();
        e.amostras = t.getAmostras();
        e.status = t.getStatus();
        e.criadoEm = t.getCriadoEm();
        e.atualizadoEm = t.getAtualizadoEm();
        e.mensagem = t.getMensagem();
        e.acuracia = t.getAcuracia();
        e.historico = t.getHistorico();
        jpa.save(e);
        return t;
    }

    @Override
    public Optional<Treinamento> buscar(UUID id) {
        return jpa.findById(id).map(this::paraDominio);
    }

    @Override
    public List<Treinamento> listar() {
        return jpa.findAllByOrderByCriadoEmDesc().stream().map(this::paraDominio).toList();
    }

    @Override
    public List<Treinamento> pendentes() {
        return jpa.findByStatusOrderByCriadoEmAsc(StatusTreinamento.PENDENTE).stream().map(this::paraDominio).toList();
    }

    @Override
    public void marcarEnfileirado(UUID id) {
        jpa.mudarStatus(id, StatusTreinamento.PENDENTE, StatusTreinamento.ENFILEIRADO,
                Treinamento.linha(Instant.now(), StatusTreinamento.ENFILEIRADO));
    }

    private Treinamento paraDominio(TreinamentoEntity e) {
        return new Treinamento(e.id, e.amostras, e.status, e.criadoEm, e.atualizadoEm,
                e.mensagem, e.acuracia, e.historico);
    }
}
