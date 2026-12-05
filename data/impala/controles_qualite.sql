-- Contrôles Impala sur les marts (chaque requête doit renvoyer 0 ligne).
-- Exécution : impala-shell -i impalad:21050 -f impala/controles_qualite.sql
INVALIDATE METADATA credit_marts.risque_par_segment;
INVALIDATE METADATA credit_marts.situation_contrats;

-- 1. Classe cohérente avec les jours de retard (défaut à 90 jours)
SELECT id_contrat, jours_de_retard, classe
FROM credit_marts.situation_contrats
WHERE (classe = 'DEFAUT' AND jours_de_retard < 90)
   OR (classe = 'RETARD' AND (jours_de_retard = 0 OR jours_de_retard >= 90))
   OR (classe = 'SAIN' AND jours_de_retard > 0);

-- 2. Rapprochement de l'encours entre le mart agrégé et le détail
SELECT m.date_arrete, m.total_mart, d.total_detail
FROM (SELECT date_arrete, SUM(encours) AS total_mart FROM credit_marts.risque_par_segment GROUP BY date_arrete) m
JOIN (SELECT date_arrete, SUM(capital_restant_du) AS total_detail FROM credit_marts.situation_contrats GROUP BY date_arrete) d
  ON m.date_arrete = d.date_arrete
WHERE ABS(m.total_mart - d.total_detail) > 0.01;

-- 3. Taux de défaut dans [0, 1]
SELECT segment, taux_defaut FROM credit_marts.risque_par_segment WHERE taux_defaut < 0 OR taux_defaut > 1;
