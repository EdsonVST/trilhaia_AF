package br.edu.facens.trilhaia.core.competencia.adapter;

import br.edu.facens.trilhaia.core.competencia.application.ClassificacaoService;
import br.edu.facens.trilhaia.core.competencia.domain.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ClassificacaoController {

    private final ClassificacaoService servico;

    ClassificacaoController(ClassificacaoService servico) {
        this.servico = servico;
    }

    @PostMapping("/classificacoes")
    Resultado consultar(@RequestBody Avaliacao avaliacao) {
        return servico.consultar(avaliacao);
    }

    @PostMapping("/colaboradores/{id}/classificacoes")
    Classificacao classificar(@PathVariable UUID id, @RequestBody Avaliacao avaliacao) {
        return servico.classificarColaborador(id, avaliacao);
    }

    @GetMapping("/colaboradores/{id}/classificacoes")
    List<Classificacao> historico(@PathVariable UUID id) {
        return servico.historico(id);
    }
}
