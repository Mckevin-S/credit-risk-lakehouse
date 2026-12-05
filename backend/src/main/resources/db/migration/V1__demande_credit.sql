CREATE TABLE demande_credit (
    id                  UUID PRIMARY KEY,
    version             BIGINT         NOT NULL DEFAULT 0,
    nom_emprunteur      VARCHAR(120)   NOT NULL,
    revenus_mensuels    NUMERIC(12, 2) NOT NULL CHECK (revenus_mensuels > 0),
    charges_mensuelles  NUMERIC(12, 2) NOT NULL CHECK (charges_mensuelles >= 0),
    montant             NUMERIC(12, 2) NOT NULL CHECK (montant BETWEEN 1000 AND 500000),
    duree_mois          INTEGER        NOT NULL CHECK (duree_mois BETWEEN 12 AND 300),
    deposee_le          TIMESTAMPTZ    NOT NULL,
    statut              VARCHAR(20)    NOT NULL CHECK (statut IN ('DEPOSEE', 'EVALUEE', 'ACCORDEE', 'REFUSEE')),
    taux_annuel         NUMERIC(5, 2),
    mensualite          NUMERIC(12, 2),
    taux_endettement    NUMERIC(6, 2),
    recommandation      VARCHAR(30),
    decision_accordee   BOOLEAN,
    decision_analyste   VARCHAR(120),
    decision_motif      VARCHAR(500),
    decision_le         TIMESTAMPTZ,
    -- une demande statuée porte toujours une décision motivée
    CONSTRAINT decision_coherente CHECK (
        (statut IN ('ACCORDEE', 'REFUSEE')) = (decision_accordee IS NOT NULL AND decision_motif IS NOT NULL)
    )
);

CREATE INDEX idx_demande_statut_date ON demande_credit (statut, deposee_le DESC);
