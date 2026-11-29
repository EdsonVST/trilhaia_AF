"""API de inferência (RF02)."""
from fastapi import FastAPI
from pydantic import BaseModel, Field

import modelo

app = FastAPI(title="TrilhaIA - ML Service")


class Avaliacao(BaseModel):
    notaAvaliacao: float = Field(ge=0, le=10)
    anosExperiencia: float = Field(ge=0, le=50)
    cursosConcluidos: int = Field(ge=0)
    horasEstudoMes: float = Field(ge=0, le=720)


@app.on_event("startup")
def aquecer():
    modelo.carregar()


@app.get("/health")
def health():
    return {"status": "UP"}


@app.post("/classificar")
def classificar(a: Avaliacao):
    return modelo.classificar(a.notaAvaliacao, a.anosExperiencia, a.cursosConcluidos, a.horasEstudoMes)


@app.get("/modelo")
def informacoes():
    p = modelo.carregar()
    return {"versao": p["versao"], "acuracia": round(p["acuracia"], 4), "amostras": p["amostras"]}
