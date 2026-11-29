package br.edu.facens.trilhaia.core.competencia.adapter;

import br.edu.facens.trilhaia.core.competencia.application.ClassificadorCompetencia;
import br.edu.facens.trilhaia.core.competencia.domain.Avaliacao;
import br.edu.facens.trilhaia.core.competencia.domain.Resultado;
import br.edu.facens.trilhaia.core.shared.ServicoIndisponivel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;

/** Comunicação síncrona (REST) com o serviço FastAPI, com timeout curto (RNF01). */
@Component
public class ClassificadorHttp implements ClassificadorCompetencia {

    private final RestClient cliente;

    ClassificadorHttp(@Value("${trilhaia.ml.url}") String url) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofMillis(500));
        fabrica.setReadTimeout(Duration.ofMillis(1500));
        this.cliente = RestClient.builder().baseUrl(url).requestFactory(fabrica).build();
    }

    @Override
    public Resultado classificar(Avaliacao avaliacao) {
        try {
            return cliente.post().uri("/classificar")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(avaliacao)
                    .retrieve()
                    .body(Resultado.class);
        } catch (RestClientException e) {
            throw new ServicoIndisponivel("Serviço de ML indisponível. Cadastro e consultas seguem funcionando.", e);
        }
    }
}
