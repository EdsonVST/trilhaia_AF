package br.edu.facens.trilhaia.core.cadastro.application;

import br.edu.facens.trilhaia.core.cadastro.domain.*;
import br.edu.facens.trilhaia.core.shared.RecursoNaoEncontrado;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class CadastroService {

    private final CadastroRepositorio repositorio;

    public CadastroService(CadastroRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    public Colaborador cadastrarColaborador(String nome, String email, String cargo, List<String> interesses) {
        Colaborador novo = new Colaborador(UUID.randomUUID(), nome, email, cargo, interesses);
        if (repositorio.existeEmail(novo.email())) throw new IllegalArgumentException("E-mail já cadastrado");
        return repositorio.salvar(novo);
    }

    public Colaborador buscarColaborador(UUID id) {
        return repositorio.buscarColaborador(id)
                .orElseThrow(() -> new RecursoNaoEncontrado("Colaborador não encontrado"));
    }

    public List<Colaborador> listarColaboradores() {
        return repositorio.listarColaboradores();
    }

    public Curso cadastrarCurso(String titulo, String descricao, Nivel nivel, int cargaHoraria) {
        return repositorio.salvar(new Curso(UUID.randomUUID(), titulo, descricao, nivel, cargaHoraria));
    }

    public List<Curso> listarCursos() {
        return repositorio.listarCursos();
    }

    public PlanoEstudo registrarPlano(UUID colaboradorId, String conteudo) {
        buscarColaborador(colaboradorId);
        return repositorio.salvar(new PlanoEstudo(UUID.randomUUID(), colaboradorId, conteudo, Instant.now()));
    }

    public List<PlanoEstudo> listarPlanos(UUID colaboradorId) {
        buscarColaborador(colaboradorId);
        return repositorio.listarPlanos(colaboradorId);
    }
}
