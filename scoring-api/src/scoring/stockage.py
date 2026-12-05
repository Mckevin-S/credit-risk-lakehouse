"""Historique des scores calculés (SQLAlchemy ; SQLite par défaut, PostgreSQL en production)."""
from __future__ import annotations

import os
from datetime import UTC, datetime

from sqlalchemy import DateTime, Float, Integer, String, create_engine, select
from sqlalchemy.orm import DeclarativeBase, Mapped, Session, mapped_column


class Base(DeclarativeBase):
    pass


class ScoreCalcule(Base):
    __tablename__ = "score_calcule"

    id: Mapped[int] = mapped_column(Integer, primary_key=True, autoincrement=True)
    reference: Mapped[str] = mapped_column(String(64), index=True)
    probabilite_defaut: Mapped[float] = mapped_column(Float)
    classe: Mapped[str] = mapped_column(String(1))
    calcule_le: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=lambda: datetime.now(UTC))


def moteur(url: str | None = None):
    url = url or os.environ.get("SCORING_DB_URL", "sqlite:///scores.db")
    eng = create_engine(url)
    Base.metadata.create_all(eng)
    return eng


def enregistrer(eng, reference: str, probabilite: float, classe: str) -> None:
    with Session(eng) as s:
        s.add(ScoreCalcule(reference=reference, probabilite_defaut=probabilite, classe=classe))
        s.commit()


def historique(eng, reference: str) -> list[ScoreCalcule]:
    with Session(eng) as s:
        return list(s.scalars(select(ScoreCalcule).where(ScoreCalcule.reference == reference)
                              .order_by(ScoreCalcule.id)))
