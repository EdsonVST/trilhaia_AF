package br.edu.facens.trilhaia.ia.adapter.llm;

import br.edu.facens.trilhaia.ia.application.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;

public class AgenteLlm implements Agente {

    private static final Logger log = LoggerFactory.getLogger(AgenteLlm.class);

    private final ChatClient chat;
    private final Agente reserva = new AgenteLocal();

    public AgenteLlm(ChatClient chat) {
        this.chat = chat;
    }

    @Override
    public Redator.Texto executar(String objetivo, FerramentasAgente ferramentas) {
        try {
            String resposta = chat.prompt()
                    .system("Você é um agente de orientação de aprendizagem. Use as ferramentas para consultar "
                            + "perfil, catálogo e documentos, monte um plano curto em português e registre-o. "
                            + "Se uma ferramenta responder ACESSO NEGADO, informe o usuário e não invente os dados.")
                    .user(objetivo)
                    .tools(new FerramentasSpringAi(ferramentas))
                    .call()
                    .content();
            return new Redator.Texto(resposta, "LLM");
        } catch (AcessoNegado e) {
            throw e;
        } catch (RuntimeException e) {
            log.warn("LLM indisponível, usando agente local: {}", e.getMessage());
            return reserva.executar(objetivo, ferramentas);
        }
    }
}
