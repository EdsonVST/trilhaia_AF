package br.edu.facens.trilhaia.core.competencia.domain;

/** Respostas da avaliação de competências usadas como atributos do modelo. */
public record Avaliacao(double notaAvaliacao, double anosExperiencia, int cursosConcluidos, double horasEstudoMes) {

    public Avaliacao {
        if (notaAvaliacao < 0 || notaAvaliacao > 10) throw new IllegalArgumentException("Nota deve estar entre 0 e 10");
        if (anosExperiencia < 0 || anosExperiencia > 50) throw new IllegalArgumentException("Experiência inválida");
        if (cursosConcluidos < 0) throw new IllegalArgumentException("Cursos concluídos inválido");
        if (horasEstudoMes < 0 || horasEstudoMes > 720) throw new IllegalArgumentException("Horas de estudo inválidas");
    }
}
