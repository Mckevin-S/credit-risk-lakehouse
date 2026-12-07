"""API : POST /questions {question} → réponse et sources."""
from __future__ import annotations

import os
from contextlib import asynccontextmanager
from pathlib import Path

from fastapi import FastAPI
from pydantic import BaseModel, Field

from assistant.index import IndexMemoire, IndexPgvector, decouper
from assistant.reponse import repondre

CORPUS = Path(os.environ.get("ASSISTANT_CORPUS", Path(__file__).resolve().parents[2] / "corpus"))


class Question(BaseModel):
    question: str = Field(min_length=3, max_length=500)


class ReponseApi(BaseModel):
    reponse: str
    sources: list[str]
    mode: str


etat: dict = {}


@asynccontextmanager
async def cycle_de_vie(app: FastAPI):
    passages = decouper(CORPUS)
    url = os.environ.get("ASSISTANT_DB_URL")
    etat["index"] = IndexPgvector(passages, url) if url else IndexMemoire(passages)
    try:
        yield
    finally:
        etat.clear()


app = FastAPI(title="assistant", version="0.6.0", lifespan=cycle_de_vie)


@app.post("/questions", response_model=ReponseApi)
def question(q: Question) -> ReponseApi:
    r = repondre(q.question, etat["index"].chercher(q.question))
    return ReponseApi(reponse=r.texte, sources=r.sources, mode=r.mode)
