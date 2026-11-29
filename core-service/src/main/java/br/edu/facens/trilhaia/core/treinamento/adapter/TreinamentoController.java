package br.edu.facens.trilhaia.core.treinamento.adapter;

import br.edu.facens.trilhaia.core.treinamento.application.AcompanharTreinamentoService;
import br.edu.facens.trilhaia.core.treinamento.application.SolicitarTreinamentoService;
import br.edu.facens.trilhaia.core.treinamento.domain.Treinamento;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/treinamentos")
public class TreinamentoController {

    record NovoTreinamento(int amostras) {}

    private final SolicitarTreinamentoService solicitar;
    private final AcompanharTreinamentoService acompanhar;

    TreinamentoController(SolicitarTreinamentoService solicitar, AcompanharTreinamentoService acompanhar) {
        this.solicitar = solicitar;
        this.acompanhar = acompanhar;
    }

    /** 202 Accepted: o processamento é assíncrono. */
    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    Treinamento criar(@RequestBody NovoTreinamento r) {
        return solicitar.solicitar(r.amostras());
    }

    @GetMapping
    List<Treinamento> listar() {
        return acompanhar.listar();
    }

    @GetMapping("/{id}")
    Treinamento buscar(@PathVariable UUID id) {
        return acompanhar.buscar(id);
    }
}
