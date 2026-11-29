package br.edu.facens.trilhaia.ia.application;

import br.edu.facens.trilhaia.ia.domain.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Único caminho do agente até dados e ações. Cada chamada revalida a autorização.
 * O colaborador vem da autorização: o modelo de linguagem não consegue escolher outro.
 */
public class FerramentasAgente {

    private final Autorizacao autorizacao;
    private final AutorizacaoService autorizacoes;
    private final Plataforma plataforma;
    private final BaseConhecimento base;
    private boolean planoRegistrado;

    public FerramentasAgente(Autorizacao autorizacao, AutorizacaoService autorizacoes,
                             Plataforma plataforma, BaseConhecimento base) {
        this.autorizacao = autorizacao;
        this.autorizacoes = autorizacoes;
        this.plataforma = plataforma;
        this.base = base;
    }

    public String consultarPerfil() {
        if (!permitido(Escopo.LER_PERFIL, "consultarPerfil")) return negado(Escopo.LER_PERFIL);
        Perfil p = plataforma.perfil(autorizacao.colaboradorId());
        return "Cargo: " + p.cargo() + "; nível: " + p.nivel() + "; interesses: " + String.join(", ", p.interesses());
    }

    public String listarCursos() {
        if (!permitido(Escopo.LER_CATALOGO, "listarCursos")) return negado(Escopo.LER_CATALOGO);
        return plataforma.cursos().stream()
                .map(c -> "- " + c.titulo() + " (" + c.nivel() + ", " + c.cargaHoraria() + "h)")
                .collect(Collectors.joining("\n"));
    }

    public String consultarDocumentos(String consulta) {
        if (!permitido(Escopo.CONSULTAR_DOCUMENTOS, "consultarDocumentos")) return negado(Escopo.CONSULTAR_DOCUMENTOS);
        List<Trecho> trechos = base.buscar(consulta, 3);
        return trechos.stream().map(t -> "[" + t.documento() + "] " + t.texto()).collect(Collectors.joining("\n"));
    }

    public String registrarPlano(String plano) {
        if (!permitido(Escopo.REGISTRAR_PLANO, "registrarPlano")) return negado(Escopo.REGISTRAR_PLANO);
        if (planoRegistrado) return "O plano já foi registrado nesta execução.";
        plataforma.registrarPlano(autorizacao.colaboradorId(), plano);
        planoRegistrado = true;
        return "Plano registrado para acompanhamento.";
    }

    private boolean permitido(Escopo escopo, String ferramenta) {
        autorizacoes.exigirValida(autorizacao.id());
        boolean ok = autorizacao.escopos().contains(escopo);
        autorizacoes.auditar(autorizacao.id(), ferramenta, ok);
        return ok;
    }

    private String negado(Escopo escopo) {
        return "ACESSO NEGADO: o usuário não concedeu a permissão " + escopo;
    }
}
