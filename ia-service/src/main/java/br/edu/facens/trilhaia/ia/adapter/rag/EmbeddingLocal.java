package br.edu.facens.trilhaia.ia.adapter.rag;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.*;

import java.text.Normalizer;
import java.util.*;

/**
 * Implementação própria do EmbeddingModel do Spring AI (hashing de palavras).
 * Não usa rede nem chave. É lexical: não entende sinônimos.
 */
public class EmbeddingLocal implements EmbeddingModel {

    private static final int DIMENSOES = 512;
    private static final Set<String> IGNORADAS = Set.of("de", "da", "do", "das", "dos", "em", "no", "na", "para",
            "por", "com", "que", "os", "as", "um", "uma", "ao", "aos", "e", "o", "a", "devem", "deve");

    @Override
    public EmbeddingResponse call(EmbeddingRequest request) {
        List<Embedding> resultado = new ArrayList<>();
        List<String> textos = request.getInstructions();
        for (int i = 0; i < textos.size(); i++) resultado.add(new Embedding(vetor(textos.get(i)), i));
        return new EmbeddingResponse(resultado);
    }

    @Override
    public float[] embed(Document document) {
        return vetor(document.getText());
    }

    @Override
    public int dimensions() {
        return DIMENSOES;
    }

    public static float[] vetor(String texto) {
        float[] v = new float[DIMENSOES];
        String limpo = Normalizer.normalize(texto.toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        for (String palavra : limpo.split("[^a-z0-9]+")) {
            if (palavra.length() < 2 || IGNORADAS.contains(palavra)) continue;
            v[Math.floorMod(palavra.hashCode(), DIMENSOES)] += 1f;
        }
        double norma = 0;
        for (float x : v) norma += x * x;
        if (norma == 0) {
            v[0] = 1f; // evita vetor nulo na similaridade de cosseno
            return v;
        }
        for (int i = 0; i < v.length; i++) v[i] /= (float) Math.sqrt(norma);
        return v;
    }
}
