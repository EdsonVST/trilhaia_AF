package br.edu.facens.trilhaia.ia.adapter.core;

import br.edu.facens.trilhaia.ia.application.Plataforma;
import br.edu.facens.trilhaia.ia.domain.Curso;
import br.edu.facens.trilhaia.ia.domain.Perfil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Comunicação REST com o core-service (o ia-service não acessa o banco dele). */
@Component
public class PlataformaHttp implements Plataforma {

    record ColaboradorDto(String cargo, List<String> interesses) {}
    record ClassificacaoDto(String nivel) {}

    private final RestClient cliente;

    PlataformaHttp(@Value("${trilhaia.core.url}") String url) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofSeconds(2));
        fabrica.setReadTimeout(Duration.ofSeconds(5));
        this.cliente = RestClient.builder().baseUrl(url).requestFactory(fabrica).build();
    }

    @Override
    public Perfil perfil(UUID id) {
        ColaboradorDto c = cliente.get().uri("/api/colaboradores/{id}", id).retrieve().body(ColaboradorDto.class);
        List<ClassificacaoDto> historico = cliente.get().uri("/api/colaboradores/{id}/classificacoes", id)
                .retrieve().body(new ParameterizedTypeReference<List<ClassificacaoDto>>() {});
        String nivel = historico == null || historico.isEmpty() ? "INICIANTE" : historico.get(0).nivel();
        return new Perfil(c.cargo(), c.interesses(), nivel);
    }

    @Override
    public List<Curso> cursos() {
        return cliente.get().uri("/api/cursos").retrieve().body(new ParameterizedTypeReference<List<Curso>>() {});
    }

    @Override
    public void registrarPlano(UUID id, String conteudo) {
        cliente.post().uri("/api/colaboradores/{id}/planos", id)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("conteudo", conteudo))
                .retrieve().toBodilessEntity();
    }
}
