package br.edu.facens.trilhaia.core.treinamento.application;

import br.edu.facens.trilhaia.core.treinamento.domain.Treinamento;

/**
 * RNF02: aceitar a solicitação depende apenas do banco do core.
 * A linha com status PENDENTE funciona como outbox.
 */
public class SolicitarTreinamentoService {

    private final TreinamentoRepositorio repositorio;
    private final PublicadorTreinamento publicador;

    public SolicitarTreinamentoService(TreinamentoRepositorio repositorio, PublicadorTreinamento publicador) {
        this.repositorio = repositorio;
        this.publicador = publicador;
    }

    public Treinamento solicitar(int amostras) {
        return repositorio.salvar(Treinamento.novo(amostras));
    }

    /** Publica o que está pendente. Se o broker cair, tenta de novo no próximo ciclo. */
    public int publicarPendentes() {
        int publicados = 0;
        for (Treinamento t : repositorio.pendentes()) {
            try {
                publicador.publicar(t);
            } catch (RuntimeException e) {
                break;
            }
            repositorio.marcarEnfileirado(t.getId());
            publicados++;
        }
        return publicados;
    }
}
