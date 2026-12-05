CREATE TABLE contrat_pret (
    id          UUID PRIMARY KEY REFERENCES demande_credit (id),
    version     BIGINT         NOT NULL DEFAULT 0,
    emprunteur  VARCHAR(120)   NOT NULL,
    montant     NUMERIC(12, 2) NOT NULL CHECK (montant > 0)
);

CREATE TABLE echeance (
    contrat_id          UUID           NOT NULL REFERENCES contrat_pret (id) ON DELETE CASCADE,
    numero              INTEGER        NOT NULL CHECK (numero >= 1),
    date_echeance       DATE           NOT NULL,
    montant_du          NUMERIC(12, 2) NOT NULL CHECK (montant_du >= 0),
    interets            NUMERIC(12, 2) NOT NULL CHECK (interets >= 0),
    capital             NUMERIC(12, 2) NOT NULL CHECK (capital >= 0),
    capital_restant_du  NUMERIC(12, 2) NOT NULL CHECK (capital_restant_du >= 0),
    montant_paye        NUMERIC(12, 2) NOT NULL DEFAULT 0,
    PRIMARY KEY (contrat_id, numero),
    -- on ne peut pas encaisser plus que le montant dû d'une échéance
    CHECK (montant_paye >= 0 AND montant_paye <= montant_du)
);

CREATE INDEX idx_echeance_date ON echeance (date_echeance);
