"""Teste de carga do RNF01: 300 usuários simultâneos, p95 <= 2 s.

Uso: docker compose exec ml-service python carga.py
"""
import json
import os
import statistics
import threading
import time
import urllib.request
from concurrent.futures import ThreadPoolExecutor

URL = os.getenv("CARGA_URL", "http://gateway:8080/api/classificacoes")
CHAVE = os.getenv("API_KEY", "facens-demo")
USUARIOS = 300
REQUISICOES_POR_USUARIO = 5
CORPO = json.dumps({"notaAvaliacao": 7, "anosExperiencia": 3,
                    "cursosConcluidos": 5, "horasEstudoMes": 10}).encode()


def usuario(largada):
    largada.wait()
    resultados = []
    for _ in range(REQUISICOES_POR_USUARIO):
        req = urllib.request.Request(URL, data=CORPO, headers={
            "Content-Type": "application/json", "X-API-Key": CHAVE})
        inicio = time.perf_counter()
        try:
            with urllib.request.urlopen(req, timeout=10) as resposta:
                resposta.read()
            ok = True
        except OSError:
            ok = False
        resultados.append((time.perf_counter() - inicio, ok))
    return resultados


def main():
    largada = threading.Barrier(USUARIOS)
    with ThreadPoolExecutor(max_workers=USUARIOS) as executor:
        todos = [r for lista in executor.map(usuario, [largada] * USUARIOS) for r in lista]
    tempos = sorted(t for t, _ in todos)
    erros = sum(1 for _, ok in todos if not ok)
    p95 = tempos[int(len(tempos) * 0.95) - 1]
    print(f"Requisições: {len(todos)} | erros: {erros}")
    print(f"Mediana: {statistics.median(tempos):.3f}s | p95: {p95:.3f}s | máx: {tempos[-1]:.3f}s")
    print("RNF01 ATENDIDO" if p95 <= 2 and erros == 0 else "RNF01 NÃO ATENDIDO")


if __name__ == "__main__":
    main()
