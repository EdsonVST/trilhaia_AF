package br.edu.facens.trilhaia.ia.application;

import br.edu.facens.trilhaia.ia.domain.*;

import java.util.List;
import java.util.UUID;

/** RF04: coordena a execução do agente, somente com autorização do usuário. */
public class OrientacaoService {

    private final AutorizacaoService autorizacoes;
    private final Plataforma plataforma;
    private final BaseConhecimento base;
    private final Agente agente;

    public OrientacaoService(AutorizacaoService autorizacoes, Plataforma plataforma,
                             BaseConhecimento base, Agente agente) {
        this.autorizacoes = autorizacoes;
        this.plataforma = plataforma;
        this.base = base;
        this.agente = agente;
    }

    public record Execucao(String resposta, String modo, List<Auditoria> auditoria) {}

    public Execucao orientar(UUID autorizacaoId, String objetivo) {
        Autorizacao autorizacao = autorizacoes.exigirValida(autorizacaoId);
        FerramentasAgente ferramentas = new FerramentasAgente(autorizacao, autorizacoes, plataforma, base);
        String texto = objetivo == null || objetivo.isBlank() ? "Monte um plano de estudos" : objetivo;
        Redator.Texto resposta = agente.executar(texto, ferramentas);
        return new Execucao(resposta.conteudo(), resposta.modo(), autorizacoes.auditoria(autorizacaoId));
    }
}
