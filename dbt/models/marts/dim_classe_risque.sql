-- Dimension statique : libellés et ordre d'affichage des classes (tableaux de bord)
select * from (values
    ('SAIN',   'Contrat sain',            1, 0),
    ('RETARD', 'Retard de 1 à 89 jours',  2, 1),
    ('DEFAUT', 'Défaut (90 jours et +)',  3, 90)
) as t(classe, libelle, ordre, seuil_jours)
