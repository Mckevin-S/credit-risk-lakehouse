# ADR 0001 – Architecture hexagonale pour l'API d'octroi

**Statut** : accepté

## Contexte
Les règles d'octroi (plafond d'endettement, cycle de vie, classement à 90 jours) sont le cœur du métier et doivent être testables sans base ni framework.

## Décision
Domaine en Java pur, ports d'entrée et de sortie, adaptateurs REST, JPA, MongoDB et HTTP. Assemblage par configuration Spring. Règles vérifiées par ArchUnit.

## Conséquences
Tests du domaine en millisecondes et en TDD ; remplacement d'un adaptateur sans toucher au métier (ex. scoring indisponible → mode dégradé). Coût : un mapping entre modèle de domaine et entités JPA.
