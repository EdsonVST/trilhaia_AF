"""Consumidor de solicitações de treinamento (RNF02)."""
import json
import logging
import os
import time
from concurrent.futures import ThreadPoolExecutor

import pika

import modelo

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(message)s")
log = logging.getLogger("worker")

EXCHANGE = "treinamento.exchange"
DLX = "treinamento.dlx"
FILA = "ml.treinamento"
FILA_STATUS = "core.treinamento.status"
FILA_MORTAS = "ml.treinamento.dlq"
ATRASO = float(os.getenv("TREINO_ATRASO_SEGUNDOS", "8"))


def declarar(canal):
    """Mesma topologia do RabbitConfig.java."""
    canal.exchange_declare(EXCHANGE, "direct", durable=True)
    canal.exchange_declare(DLX, "direct", durable=True)
    canal.queue_declare(FILA, durable=True, arguments={
        "x-dead-letter-exchange": DLX, "x-dead-letter-routing-key": "treinamento.falha"})
    canal.queue_declare(FILA_STATUS, durable=True)
    canal.queue_declare(FILA_MORTAS, durable=True)
    canal.queue_bind(FILA, EXCHANGE, "treinamento.solicitado")
    canal.queue_bind(FILA_STATUS, EXCHANGE, "treinamento.status")
    canal.queue_bind(FILA_MORTAS, DLX, "treinamento.falha")


def publicar_status(canal, ident, status, mensagem, acuracia=None):
    corpo = {"id": ident, "status": status, "mensagem": mensagem, "acuracia": acuracia}
    canal.basic_publish(EXCHANGE, "treinamento.status", json.dumps(corpo),
                        pika.BasicProperties(content_type="application/json", delivery_mode=2))


def treinar_com_atraso(amostras):
    time.sleep(ATRASO)  # deixa o status PROCESSANDO visível na demonstração
    return modelo.treinar(amostras)


def processar(conexao, canal, metodo, corpo, executor):
    try:
        pedido = json.loads(corpo)
        ident, amostras = pedido["id"], int(pedido["amostras"])
    except (ValueError, KeyError, TypeError):
        log.exception("Mensagem inválida enviada para a DLQ")
        canal.basic_nack(metodo.delivery_tag, requeue=False)
        return
    publicar_status(canal, ident, "PROCESSANDO", "Treinamento iniciado")
    try:
        futuro = executor.submit(treinar_com_atraso, amostras)
        while not futuro.done():
            conexao.sleep(0.5)  # mantém o heartbeat do RabbitMQ
        acuracia = futuro.result()
        publicar_status(canal, ident, "CONCLUIDO", "Novo modelo publicado", round(acuracia, 4))
        canal.basic_ack(metodo.delivery_tag)
        log.info("Treinamento %s concluído (acurácia %.4f)", ident, acuracia)
    except Exception as erro:  # falha de treino: informa o core e envia para a DLQ
        log.exception("Falha no treinamento %s", ident)
        publicar_status(canal, ident, "FALHOU", str(erro)[:400])
        canal.basic_nack(metodo.delivery_tag, requeue=False)


def main():
    credenciais = pika.PlainCredentials(os.getenv("RABBITMQ_USER", "trilhaia"),
                                        os.getenv("RABBITMQ_PASSWORD", "trilhaia"))
    parametros = pika.ConnectionParameters(host=os.getenv("RABBITMQ_HOST", "localhost"),
                                           credentials=credenciais)
    executor = ThreadPoolExecutor(max_workers=1)
    while True:
        try:
            conexao = pika.BlockingConnection(parametros)
            canal = conexao.channel()
            declarar(canal)
            canal.basic_qos(prefetch_count=1)
            log.info("Aguardando solicitações")
            for metodo, _, corpo in canal.consume(FILA):
                processar(conexao, canal, metodo, corpo, executor)
        except pika.exceptions.AMQPError:
            log.warning("RabbitMQ indisponível, tentando novamente em 5s")
            time.sleep(5)


if __name__ == "__main__":
    main()
