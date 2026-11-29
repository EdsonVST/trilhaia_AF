"""Treinamento e inferência do classificador de competência (dados sintéticos)."""
import os
import tempfile
from datetime import datetime, timezone

import joblib
import numpy as np
from sklearn.linear_model import LogisticRegression
from sklearn.model_selection import train_test_split
from sklearn.pipeline import make_pipeline
from sklearn.preprocessing import StandardScaler

NIVEIS = ["INICIANTE", "INTERMEDIARIO", "AVANCADO"]
CAMINHO = os.getenv("MODELO_PATH", "modelo.joblib")


def gerar_dados(n: int, semente: int = 42):
    rng = np.random.default_rng(semente)
    nota = rng.uniform(0, 10, n)
    anos = rng.uniform(0, 15, n)
    cursos = rng.integers(0, 20, n)
    horas = rng.uniform(0, 40, n)
    pontos = 0.5 * nota / 10 + 0.25 * anos / 15 + 0.15 * cursos / 20 + 0.10 * horas / 40
    pontos += rng.normal(0, 0.04, n)
    rotulos = np.digitize(pontos, [0.40, 0.62])
    return np.column_stack([nota, anos, cursos, horas]), rotulos


def treinar(amostras: int = 2000) -> float:
    x, y = gerar_dados(amostras)
    x_tr, x_te, y_tr, y_te = train_test_split(x, y, test_size=0.2, random_state=7, stratify=y)
    pipeline = make_pipeline(StandardScaler(), LogisticRegression(max_iter=1000))
    pipeline.fit(x_tr, y_tr)
    acuracia = float(pipeline.score(x_te, y_te))
    salvar({
        "pipeline": pipeline,
        "versao": datetime.now(timezone.utc).strftime("v%Y%m%d-%H%M%S"),
        "acuracia": acuracia,
        "amostras": amostras,
    })
    return acuracia


def salvar(pacote: dict) -> None:
    """Escrita atômica: a API nunca lê um arquivo pela metade."""
    pasta = os.path.dirname(os.path.abspath(CAMINHO))
    os.makedirs(pasta, exist_ok=True)
    descritor, temporario = tempfile.mkstemp(dir=pasta)
    os.close(descritor)
    joblib.dump(pacote, temporario)
    os.replace(temporario, CAMINHO)


_cache = {"mtime": None, "pacote": None}


def carregar() -> dict:
    """Recarrega o modelo quando o worker grava uma nova versão."""
    if not os.path.exists(CAMINHO):
        treinar()
    mtime = os.path.getmtime(CAMINHO)
    if _cache["mtime"] != mtime:
        _cache["pacote"] = joblib.load(CAMINHO)
        _cache["mtime"] = mtime
    return _cache["pacote"]


def classificar(nota: float, anos: float, cursos: int, horas: float) -> dict:
    pacote = carregar()
    probabilidades = pacote["pipeline"].predict_proba([[nota, anos, cursos, horas]])[0]
    indice = int(np.argmax(probabilidades))
    return {
        "nivel": NIVEIS[int(pacote["pipeline"].classes_[indice])],
        "confianca": round(float(probabilidades[indice]), 4),
        "versaoModelo": pacote["versao"],
    }
