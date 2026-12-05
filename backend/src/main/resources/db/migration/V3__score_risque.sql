ALTER TABLE demande_credit
    ADD COLUMN probabilite_defaut NUMERIC(6, 4) CHECK (probabilite_defaut BETWEEN 0 AND 1),
    ADD COLUMN classe_score       VARCHAR(1)    CHECK (classe_score IN ('A', 'B', 'C', 'D', 'E'));
