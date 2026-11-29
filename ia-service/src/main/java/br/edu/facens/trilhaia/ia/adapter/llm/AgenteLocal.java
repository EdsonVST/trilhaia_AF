package br.edu.facens.trilhaia.ia.adapter.llm;

import br.edu.facens.trilhaia.ia.application.*;

/** Agente determinístico: sequência fixa de ferramentas, com as mesmas permissões do modo LLM. */
public class AgenteLocal implements Agente {

    @Override
    public Redator.Texto executar(String objetivo, FerramentasAgente ferramentas) {
        String perfil = ferramentas.consultarPerfil();
        String cursos = ferramentas.listarCursos();
        String documentos = ferramentas.consultarDocumentos(objetivo + " " + perfil);
        String plano = "Objetivo: " + objetivo + "\n\nPerfil: " + perfil + "\n\nCatálogo:\n" + cursos
                + "\n\nOrientações:\n" + documentos
                + "\n\nPróximo passo: dedicar 8h mensais e reavaliar a competência em 30 dias.";
        String registro = ferramentas.registrarPlano(plano);
        return new Redator.Texto(plano + "\n\n" + registro, "LOCAL");
    }
}
