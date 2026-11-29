package br.edu.facens.trilhaia.core.cadastro.adapter;

import br.edu.facens.trilhaia.core.cadastro.application.CadastroRepositorio;
import br.edu.facens.trilhaia.core.cadastro.domain.*;
import org.springframework.stereotype.Repository;

import java.util.*;

/** Adaptador de saída: implementa a porta usando Spring Data JPA. */
@Repository
public class CadastroRepositorioJpa implements CadastroRepositorio {

    private final ColaboradorJpa colaboradores;
    private final CursoJpa cursos;
    private final PlanoJpa planos;

    CadastroRepositorioJpa(ColaboradorJpa colaboradores, CursoJpa cursos, PlanoJpa planos) {
        this.colaboradores = colaboradores;
        this.cursos = cursos;
        this.planos = planos;
    }

    @Override
    public Colaborador salvar(Colaborador c) {
        ColaboradorEntity e = new ColaboradorEntity();
        e.id = c.id();
        e.nome = c.nome();
        e.email = c.email();
        e.cargo = c.cargo();
        e.interesses = String.join(",", c.interesses());
        colaboradores.save(e);
        return c;
    }

    @Override
    public Optional<Colaborador> buscarColaborador(UUID id) {
        return colaboradores.findById(id).map(this::paraDominio);
    }

    @Override
    public List<Colaborador> listarColaboradores() {
        return colaboradores.findAll().stream().map(this::paraDominio).toList();
    }

    @Override
    public boolean existeEmail(String email) {
        return colaboradores.existsByEmail(email);
    }

    @Override
    public Curso salvar(Curso c) {
        CursoEntity e = new CursoEntity();
        e.id = c.id();
        e.titulo = c.titulo();
        e.descricao = c.descricao();
        e.nivel = c.nivel();
        e.cargaHoraria = c.cargaHoraria();
        cursos.save(e);
        return c;
    }

    @Override
    public List<Curso> listarCursos() {
        return cursos.findAll().stream()
                .map(e -> new Curso(e.id, e.titulo, e.descricao, e.nivel, e.cargaHoraria)).toList();
    }

    @Override
    public PlanoEstudo salvar(PlanoEstudo p) {
        PlanoEntity e = new PlanoEntity();
        e.id = p.id();
        e.colaboradorId = p.colaboradorId();
        e.conteudo = p.conteudo();
        e.criadoEm = p.criadoEm();
        planos.save(e);
        return p;
    }

    @Override
    public List<PlanoEstudo> listarPlanos(UUID colaboradorId) {
        return planos.findByColaboradorIdOrderByCriadoEmDesc(colaboradorId).stream()
                .map(e -> new PlanoEstudo(e.id, e.colaboradorId, e.conteudo, e.criadoEm)).toList();
    }

    private Colaborador paraDominio(ColaboradorEntity e) {
        List<String> interesses = e.interesses == null ? List.of() : Arrays.asList(e.interesses.split(","));
        return new Colaborador(e.id, e.nome, e.email, e.cargo, interesses);
    }
}
