package br.edu.facens.trilhaia.ia.adapter.llm;

import br.edu.facens.trilhaia.ia.application.Redator;
import br.edu.facens.trilhaia.ia.domain.*;

import java.util.List;
import java.util.stream.Collectors;

/** Geração por modelo de texto fixo, usada sem chave de LLM ou quando o LLM falha. */
public class RedatorLocal implements Redator {

    @Override
    public Texto justificar(Perfil perfil, String pergunta, List<Curso> cursos, List<Trecho> trechos) {
        String nomes = cursos.stream().map(Curso::titulo).collect(Collectors.joining(", "));
        String base = trechos.isEmpty() ? "Nenhum documento relacionado." : trechos.get(0).texto();
        return new Texto("Para o nível " + perfil.nivel() + ", sugerimos: " + nomes
                + ". Orientação institucional mais relacionada: " + base, "LOCAL");
    }
}
