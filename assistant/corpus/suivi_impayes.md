# Suivi des impayés et classement du risque

## Imputation des paiements
Un paiement est imputé sur l'échéance la plus ancienne non soldée. Les paiements partiels sont cumulés. Un paiement supérieur au montant restant dû est refusé.

## Classement des contrats
Un contrat est sain quand aucune échéance échue n'est impayée. Il est en retard de 1 à 89 jours après la plus ancienne échéance impayée. À partir de 90 jours de retard, il est classé en défaut, conformément à la définition prudentielle du défaut.

## Score de risque
La probabilité de défaut est estimée par un modèle de régression logistique. Elle est convertie en classe : A en dessous de 2 %, B jusqu'à 5 %, C jusqu'à 10 %, D jusqu'à 20 %, E au-delà. Le score éclaire la décision mais ne la remplace pas ; son indisponibilité ne bloque jamais le dépôt d'une demande.
