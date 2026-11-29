package br.edu.facens.trilhaia.ia.adapter.web;

import br.edu.facens.trilhaia.ia.application.*;
import br.edu.facens.trilhaia.ia.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/ia")
public class IaController {

    record PedidoRecomendacao(UUID colaboradorId, String pergunta) {}
    record PedidoAutorizacao(UUID colaboradorId, Set<Escopo> escopos) {}
    record PedidoOrientacao(UUID autorizacaoId, String objetivo) {}

    private final RecomendacaoService recomendacoes;
    private final AutorizacaoService autorizacoes;
    private final OrientacaoService orientacao;

    IaController(RecomendacaoService recomendacoes, AutorizacaoService autorizacoes, OrientacaoService orientacao) {
        this.recomendacoes = recomendacoes;
        this.autorizacoes = autorizacoes;
        this.orientacao = orientacao;
    }

    @PostMapping("/recomendacoes")
    RecomendacaoService.Recomendacao recomendar(@RequestBody PedidoRecomendacao p) {
        return recomendacoes.recomendar(p.colaboradorId(), p.pergunta());
    }

    @PostMapping("/autorizacoes")
    @ResponseStatus(HttpStatus.CREATED)
    Autorizacao autorizar(@RequestBody PedidoAutorizacao p) {
        return autorizacoes.conceder(p.colaboradorId(), p.escopos());
    }

    @DeleteMapping("/autorizacoes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void revogar(@PathVariable UUID id) {
        autorizacoes.revogar(id);
    }

    @GetMapping("/autorizacoes/{id}/auditoria")
    List<Auditoria> auditoria(@PathVariable UUID id) {
        return autorizacoes.auditoria(id);
    }

    @PostMapping("/orientacoes")
    OrientacaoService.Execucao orientar(@RequestBody PedidoOrientacao p) {
        return orientacao.orientar(p.autorizacaoId(), p.objetivo());
    }

    @ExceptionHandler(AcessoNegado.class)
    ProblemDetail negado(AcessoNegado e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail invalido(IllegalArgumentException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(RestClientException.class)
    ProblemDetail core(RestClientException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY,
                "Não foi possível obter os dados do core-service");
    }
}
