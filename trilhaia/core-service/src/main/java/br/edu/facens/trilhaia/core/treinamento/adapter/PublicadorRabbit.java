package br.edu.facens.trilhaia.core.treinamento.adapter;

import br.edu.facens.trilhaia.core.treinamento.application.PublicadorTreinamento;
import br.edu.facens.trilhaia.core.treinamento.domain.Treinamento;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PublicadorRabbit implements PublicadorTreinamento {

    private final RabbitTemplate rabbit;

    PublicadorRabbit(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    @Override
    public void publicar(Treinamento t) {
        Map<String, Object> mensagem = Map.of("id", t.getId().toString(), "amostras", t.getAmostras());
        rabbit.invoke(canal -> {
            canal.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.CHAVE_SOLICITADO, mensagem);
            canal.waitForConfirmsOrDie(5000);
            return true;
        });
    }
}
