package br.edu.facens.trilhaia.core.competencia.application;

import br.edu.facens.trilhaia.core.competencia.domain.Classificacao;

import java.util.List;
import java.util.UUID;

public interface ClassificacaoRepositorio {
    Classificacao salvar(Classificacao classificacao);
    List<Classificacao> historico(UUID colaboradorId);
}
