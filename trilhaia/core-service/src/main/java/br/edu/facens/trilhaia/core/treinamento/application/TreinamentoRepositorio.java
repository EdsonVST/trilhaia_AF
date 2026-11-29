package br.edu.facens.trilhaia.core.treinamento.application;

import br.edu.facens.trilhaia.core.treinamento.domain.Treinamento;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TreinamentoRepositorio {
    Treinamento salvar(Treinamento treinamento);
    Optional<Treinamento> buscar(UUID id);
    List<Treinamento> listar();
    List<Treinamento> pendentes();
    /** Atualização condicional: só altera se o status ainda for PENDENTE. */
    void marcarEnfileirado(UUID id);
}
