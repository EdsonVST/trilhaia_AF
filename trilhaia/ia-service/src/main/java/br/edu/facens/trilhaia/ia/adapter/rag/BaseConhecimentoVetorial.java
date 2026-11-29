package br.edu.facens.trilhaia.ia.adapter.rag;

import br.edu.facens.trilhaia.ia.application.BaseConhecimento;
import br.edu.facens.trilhaia.ia.domain.Trecho;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Ingestão dos documentos institucionais e busca vetorial com Spring AI. */
@Component
public class BaseConhecimentoVetorial implements BaseConhecimento {

    private final SimpleVectorStore store = SimpleVectorStore.builder(new EmbeddingLocal()).build();

    BaseConhecimentoVetorial() throws IOException {
        List<Document> trechos = new ArrayList<>();
        for (Resource r : new PathMatchingResourcePatternResolver().getResources("classpath:documentos/*.md")) {
            String conteudo = r.getContentAsString(StandardCharsets.UTF_8);
            for (String paragrafo : conteudo.split("\\r?\\n\\s*\\r?\\n")) {
                if (paragrafo.isBlank() || paragrafo.startsWith("#")) continue;
                trechos.add(new Document(paragrafo.strip(), Map.of("documento", String.valueOf(r.getFilename()))));
            }
        }
        store.add(trechos);
    }

    @Override
    public List<Trecho> buscar(String consulta, int quantidade) {
        return store.similaritySearch(SearchRequest.builder().query(consulta).topK(quantidade).build()).stream()
                .map(d -> new Trecho(String.valueOf(d.getMetadata().get("documento")), d.getText(),
                        d.getScore() == null ? 0 : d.getScore()))
                .toList();
    }

    @Override
    public double similaridade(String a, String b) {
        float[] va = EmbeddingLocal.vetor(a);
        float[] vb = EmbeddingLocal.vetor(b);
        double soma = 0;
        for (int i = 0; i < va.length; i++) soma += va[i] * vb[i];
        return soma;
    }
}
