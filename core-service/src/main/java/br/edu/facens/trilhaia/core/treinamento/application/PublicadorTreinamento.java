package br.edu.facens.trilhaia.core.treinamento.application;

import br.edu.facens.trilhaia.core.treinamento.domain.Treinamento;

public interface PublicadorTreinamento {
    /** Lança exceção se o broker não confirmar o recebimento. */
    void publicar(Treinamento treinamento);
}
