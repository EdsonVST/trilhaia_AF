package br.edu.facens.trilhaia.ia.adapter.llm;

import br.edu.facens.trilhaia.ia.application.FerramentasAgente;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

/** Expõe as ferramentas controladas ao modelo via tool calling do Spring AI. */
public class FerramentasSpringAi {

    private final FerramentasAgente ferramentas;

    public FerramentasSpringAi(FerramentasAgente ferramentas) {
        this.ferramentas = ferramentas;
    }

    @Tool(description = "Consulta cargo, nível e interesses do colaborador que autorizou o agente")
    public String consultarPerfil() {
        return ferramentas.consultarPerfil();
    }

    @Tool(description = "Lista os cursos do catálogo")
    public String listarCursos() {
        return ferramentas.listarCursos();
    }

    @Tool(description = "Busca trechos nos documentos institucionais")
    public String consultarDocumentos(@ToolParam(description = "Assunto procurado") String consulta) {
        return ferramentas.consultarDocumentos(consulta);
    }

    @Tool(description = "Registra o plano de estudos para acompanhamento")
    public String registrarPlano(@ToolParam(description = "Texto completo do plano") String plano) {
        return ferramentas.registrarPlano(plano);
    }
}
