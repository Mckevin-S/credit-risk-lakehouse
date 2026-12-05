from pathlib import Path
from unittest.mock import MagicMock

from fastapi.testclient import TestClient

from assistant.api import app
from assistant.index import IndexMemoire, decouper
from assistant.reponse import construire_prompt, repondre

CORPUS = Path(__file__).resolve().parents[1] / "corpus"


def test_decoupage_par_section():
    passages = decouper(CORPUS)
    assert len(passages) == 8
    assert {p.source for p in passages} == {"politique_credit.md", "suivi_impayes.md"}


def test_recherche_pertinente():
    index = IndexMemoire(decouper(CORPUS))
    assert index.chercher("quel est le plafond d'endettement ?")[0][0].titre == "Plafond d'endettement"
    assert index.chercher("à partir de combien de jours un contrat est-il en défaut")[0][0].titre == "Classement des contrats"


def test_reponse_locale_sourcee(monkeypatch):
    monkeypatch.delenv("ANTHROPIC_API_KEY", raising=False)
    index = IndexMemoire(decouper(CORPUS))
    r = repondre("barème des taux selon la durée", index.chercher("barème des taux selon la durée"))
    assert r.mode == "local" and "3,80 %" in r.texte and r.sources[0].endswith("Barème des taux")


def test_mode_llm_n_envoie_que_les_extraits(monkeypatch):
    monkeypatch.setenv("ANTHROPIC_API_KEY", "cle-de-test")
    index = IndexMemoire(decouper(CORPUS))
    client = MagicMock()
    client.post.return_value.json.return_value = {"content": [{"text": "Le plafond est de 35 % [1]."}]}
    r = repondre("plafond d'endettement", index.chercher("plafond d'endettement"), client=client)
    assert r.mode == "llm" and "35 %" in r.texte
    envoye = client.post.call_args.kwargs["json"]["messages"][0]["content"]
    assert envoye.startswith("Extraits :\n[1]") and "plafond d'endettement" in envoye


def test_prompt_numerote():
    p = decouper(CORPUS)[:2]
    assert "[1]" in construire_prompt("q", p) and "[2]" in construire_prompt("q", p)


def test_api(monkeypatch):
    monkeypatch.delenv("ANTHROPIC_API_KEY", raising=False)
    monkeypatch.delenv("ASSISTANT_DB_URL", raising=False)
    with TestClient(app) as c:
        r = c.post("/questions", json={"question": "Comment sont imputés les paiements ?"}).json()
        assert r["sources"][0].endswith("Imputation des paiements")
        assert c.post("/questions", json={"question": "a"}).status_code == 422
