package br.edu.facens.trilhaia.core.cadastro.adapter;

import br.edu.facens.trilhaia.core.cadastro.application.CadastroService;
import br.edu.facens.trilhaia.core.cadastro.domain.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/** Adaptador de entrada REST (RF01). */
@RestController
@RequestMapping("/api")
public class CadastroController {

    record NovoColaborador(@NotBlank String nome, @NotBlank @Email String email, String cargo, List<String> interesses) {}
    record NovoCurso(@NotBlank String titulo, @Size(max = 1000) String descricao, @NotNull Nivel nivel, @Positive int cargaHoraria) {}
    record NovoPlano(@NotBlank String conteudo) {}

    private final CadastroService servico;

    CadastroController(CadastroService servico) {
        this.servico = servico;
    }

    @PostMapping("/colaboradores")
    @ResponseStatus(HttpStatus.CREATED)
    Colaborador criar(@Valid @RequestBody NovoColaborador r) {
        return servico.cadastrarColaborador(r.nome(), r.email(), r.cargo(), r.interesses());
    }

    @GetMapping("/colaboradores")
    List<Colaborador> listar() {
        return servico.listarColaboradores();
    }

    @GetMapping("/colaboradores/{id}")
    Colaborador buscar(@PathVariable UUID id) {
        return servico.buscarColaborador(id);
    }

    @PostMapping("/cursos")
    @ResponseStatus(HttpStatus.CREATED)
    Curso criarCurso(@Valid @RequestBody NovoCurso r) {
        return servico.cadastrarCurso(r.titulo(), r.descricao(), r.nivel(), r.cargaHoraria());
    }

    @GetMapping("/cursos")
    List<Curso> cursos() {
        return servico.listarCursos();
    }

    @PostMapping("/colaboradores/{id}/planos")
    @ResponseStatus(HttpStatus.CREATED)
    PlanoEstudo criarPlano(@PathVariable UUID id, @Valid @RequestBody NovoPlano r) {
        return servico.registrarPlano(id, r.conteudo());
    }

    @GetMapping("/colaboradores/{id}/planos")
    List<PlanoEstudo> planos(@PathVariable UUID id) {
        return servico.listarPlanos(id);
    }
}
