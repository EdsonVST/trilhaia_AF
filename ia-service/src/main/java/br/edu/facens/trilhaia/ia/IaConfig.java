package br.edu.facens.trilhaia.ia;

import br.edu.facens.trilhaia.ia.adapter.llm.*;
import br.edu.facens.trilhaia.ia.application.*;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Optional;

/** Escolhe entre os adaptadores LLM e local conforme a existência da chave. */
@Configuration
public class IaConfig {

    record Llm(Optional<ChatClient> chat) {}

    @Bean
    Llm llm(@Value("${trilhaia.llm.api-key}") String chave,
            @Value("${trilhaia.llm.base-url}") String url,
            @Value("${trilhaia.llm.completions-path}") String caminho,
            @Value("${trilhaia.llm.model}") String modelo) {
        if (chave.isBlank()) return new Llm(Optional.empty());
        OpenAiApi api = OpenAiApi.builder().apiKey(chave).baseUrl(url).completionsPath(caminho).build();
        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .openAiApi(api)
                .defaultOptions(OpenAiChatOptions.builder().model(modelo).temperature(0.2).build())
                .build();
        return new Llm(Optional.of(ChatClient.create(chatModel)));
    }

    @Bean
    Redator redator(Llm llm) {
        return llm.chat().<Redator>map(RedatorLlm::new).orElseGet(RedatorLocal::new);
    }

    @Bean
    Agente agente(Llm llm) {
        return llm.chat().<Agente>map(AgenteLlm::new).orElseGet(AgenteLocal::new);
    }

    @Bean
    AutorizacaoService autorizacaoService() {
        return new AutorizacaoService();
    }

    @Bean
    RecomendacaoService recomendacaoService(Plataforma plataforma, BaseConhecimento base, Redator redator) {
        return new RecomendacaoService(plataforma, base, redator);
    }

    @Bean
    OrientacaoService orientacaoService(AutorizacaoService autorizacoes, Plataforma plataforma,
                                        BaseConhecimento base, Agente agente) {
        return new OrientacaoService(autorizacoes, plataforma, base, agente);
    }
}
