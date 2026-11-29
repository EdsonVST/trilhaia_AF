package br.edu.facens.trilhaia.core.competencia.adapter;

import br.edu.facens.trilhaia.core.competencia.application.ClassificacaoRepositorio;
import br.edu.facens.trilhaia.core.competencia.domain.Classificacao;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class ClassificacaoRepositorioJpa implements ClassificacaoRepositorio {

    private final ClassificacaoJpa jpa;

    ClassificacaoRepositorioJpa(ClassificacaoJpa jpa) {
        this.jpa = jpa;
    }

    @Override
    public Classificacao salvar(Classificacao c) {
        ClassificacaoEntity e = new ClassificacaoEntity();
        e.id = c.id();
        e.colaboradorId = c.colaboradorId();
        e.nivel = c.nivel();
        e.confianca = c.confianca();
        e.versaoModelo = c.versaoModelo();
        e.notaAvaliacao = c.notaAvaliacao();
        e.criadaEm = c.criadaEm();
        jpa.save(e);
        return c;
    }

    @Override
    public List<Classificacao> historico(UUID colaboradorId) {
        return jpa.findByColaboradorIdOrderByCriadaEmDesc(colaboradorId).stream()
                .map(e -> new Classificacao(e.id, e.colaboradorId, e.nivel, e.confianca,
                        e.versaoModelo, e.notaAvaliacao, e.criadaEm))
                .toList();
    }
}
