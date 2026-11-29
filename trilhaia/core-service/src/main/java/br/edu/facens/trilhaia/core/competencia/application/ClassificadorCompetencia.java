package br.edu.facens.trilhaia.core.competencia.application;

import br.edu.facens.trilhaia.core.competencia.domain.Avaliacao;
import br.edu.facens.trilhaia.core.competencia.domain.Resultado;

/** Porta de saída para o modelo de ML. */
public interface ClassificadorCompetencia {
    Resultado classificar(Avaliacao avaliacao);
}
