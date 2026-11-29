package br.edu.facens.trilhaia.core.competencia.application;

import br.edu.facens.trilhaia.core.cadastro.application.CadastroService;
import br.edu.facens.trilhaia.core.competencia.domain.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class ClassificacaoService {

    private final CadastroService cadastro;
    private final ClassificadorCompetencia classificador;
    private final ClassificacaoRepositorio repositorio;

    public ClassificacaoService(CadastroService cadastro, ClassificadorCompetencia classificador,
                                ClassificacaoRepositorio repositorio) {
        this.cadastro = cadastro;
        this.classificador = classificador;
        this.repositorio = repositorio;
    }

    /** Consulta sem persistência (usada também no teste de carga). */
    public Resultado consultar(Avaliacao avaliacao) {
        return classificador.classificar(avaliacao);
    }

    public Classificacao classificarColaborador(UUID colaboradorId, Avaliacao avaliacao) {
        cadastro.buscarColaborador(colaboradorId);
        Resultado r = classificador.classificar(avaliacao);
        return repositorio.salvar(new Classificacao(UUID.randomUUID(), colaboradorId, r.nivel(), r.confianca(),
                r.versaoModelo(), avaliacao.notaAvaliacao(), Instant.now()));
    }

    public List<Classificacao> historico(UUID colaboradorId) {
        cadastro.buscarColaborador(colaboradorId);
        return repositorio.historico(colaboradorId);
    }
}
