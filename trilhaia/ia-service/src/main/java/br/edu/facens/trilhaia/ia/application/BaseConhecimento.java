package br.edu.facens.trilhaia.ia.application;

import br.edu.facens.trilhaia.ia.domain.Trecho;

import java.util.List;

/** Porta da recuperação (o "R" do RAG). */
public interface BaseConhecimento {
    List<Trecho> buscar(String consulta, int quantidade);
    double similaridade(String a, String b);
}
