# ADR 0003 – Assistant en Python avec pgvector plutôt que Spring AI

**Statut** : accepté

## Contexte
L'assistant doit fonctionner sans clé d'API (démonstration, CI) et rester testable de façon déterministe.

## Décision
Vecteurs TF-IDF réduits par SVD calculés localement, stockés dans PostgreSQL + pgvector ; réponse par extraits cités, synthèse par LLM uniquement si une clé est fournie, à partir des seuls extraits.

## Conséquences
Aucune donnée envoyée à l'extérieur pour l'indexation, tests reproductibles ; qualité sémantique inférieure à des embeddings neuronaux, remplaçables sans changer l'API.
