package br.edu.facens.trilhaia.ia.application;

import br.edu.facens.trilhaia.ia.domain.*;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** RF03: recomendação de cursos com RAG. Os cursos vêm sempre do catálogo real. */
public class RecomendacaoService {

    private static final List<String> NIVEIS = List.of("INICIANTE", "INTERMEDIARIO", "AVANCADO");

    private final Plataforma plataforma;
    private final BaseConhecimento base;
    private final Redator redator;

    public RecomendacaoService(Plataforma plataforma, BaseConhecimento base, Redator redator) {
        this.plataforma = plataforma;
        this.base = base;
        this.redator = redator;
    }

    public record Recomendacao(String nivel, List<Curso> cursos, List<Trecho> fontes,
                               String justificativa, String modo) {}

    public Recomendacao recomendar(UUID colaboradorId, String pergunta) {
        Perfil perfil = plataforma.perfil(colaboradorId);
        String consulta = String.join(" ", perfil.cargo() == null ? "" : perfil.cargo(), perfil.nivel(),
                String.join(" ", perfil.interesses()), pergunta == null ? "" : pergunta);
        List<Trecho> trechos = base.buscar(consulta, 3);
        String contexto = consulta + " " + String.join(" ", trechos.stream().map(Trecho::texto).toList());
        int atual = Math.max(0, NIVEIS.indexOf(perfil.nivel()));

        List<Curso> escolhidos = plataforma.cursos().stream()
                .filter(c -> NIVEIS.indexOf(c.nivel()) >= atual && NIVEIS.indexOf(c.nivel()) <= atual + 1)
                .sorted(Comparator.comparingDouble((Curso c) -> pontuar(c, consulta, contexto, perfil.nivel())).reversed())
                .limit(3)
                .toList();

        Redator.Texto texto = redator.justificar(perfil, pergunta, escolhidos, trechos);
        return new Recomendacao(perfil.nivel(), escolhidos, trechos, texto.conteudo(), texto.modo());
    }

    private double pontuar(Curso c, String consulta, String contexto, String nivel) {
        String texto = c.titulo() + " " + c.descricao();
        double citado = contexto.contains(c.titulo()) ? 0.3 : 0;
        double mesmoNivel = c.nivel().equals(nivel) ? 0.1 : 0;
        return base.similaridade(consulta, texto) + citado + mesmoNivel;
    }
}
