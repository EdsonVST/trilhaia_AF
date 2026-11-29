package br.edu.facens.trilhaia.core.treinamento.application;

import br.edu.facens.trilhaia.core.shared.RecursoNaoEncontrado;
import br.edu.facens.trilhaia.core.treinamento.domain.StatusTreinamento;
import br.edu.facens.trilhaia.core.treinamento.domain.Treinamento;

import java.util.List;
import java.util.UUID;

/** RF05: acompanhamento do andamento das solicitações. */
public class AcompanharTreinamentoService {

    private final TreinamentoRepositorio repositorio;

    public AcompanharTreinamentoService(TreinamentoRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    public Treinamento buscar(UUID id) {
        return repositorio.buscar(id).orElseThrow(() -> new RecursoNaoEncontrado("Treinamento não encontrado"));
    }

    public List<Treinamento> listar() {
        return repositorio.listar();
    }

    public void registrarEvento(UUID id, StatusTreinamento status, String mensagem, Double acuracia) {
        repositorio.buscar(id).ifPresent(t -> {
            if (t.avancar(status, mensagem, acuracia)) repositorio.salvar(t);
        });
    }
}
