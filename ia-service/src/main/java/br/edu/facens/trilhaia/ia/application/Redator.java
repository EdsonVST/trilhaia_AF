package br.edu.facens.trilhaia.ia.application;

import br.edu.facens.trilhaia.ia.domain.*;

import java.util.List;

/** Porta da geração (o "G" do RAG). */
public interface Redator {
    Texto justificar(Perfil perfil, String pergunta, List<Curso> cursos, List<Trecho> trechos);

    record Texto(String conteudo, String modo) {}
}
