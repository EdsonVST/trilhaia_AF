package br.edu.facens.trilhaia.ia.application;

/** Porta do agente: ele só enxerga o mundo através das ferramentas controladas. */
public interface Agente {
    Redator.Texto executar(String objetivo, FerramentasAgente ferramentas);
}
