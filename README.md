# credit-risk-lakehouse

Plateforme de pilotage du risque de crédit d'une banque de détail : octroi des crédits, suivi des impayés, score de risque, lakehouse (zone brute → Data Vault → data marts), tableaux de bord, assistant documentaire pour les analystes, le tout livré par une chaîne DevSecOps.

Toutes les données sont **synthétiques** : aucun client réel.

## Fonctionnalités

| Domaine | Ce que fait la plateforme | Où |
|---|---|---|
| Octroi | dépôt d'une demande, barème par durée, mensualité, taux d'endettement, avis automatique (favorable ≤ 33 %, étude 33–35 %, refus > 35 %), décision motivée de l'analyste | `backend/`, `frontend/` |
| Contrats | échéancier à annuités constantes, encaissements (imputation sur la plus ancienne échéance), classement SAIN / RETARD / DÉFAUT à 90 jours | `backend/`, `frontend/` |
| Audit | journal immuable des dépôts, décisions et paiements dans MongoDB | `backend/` |
| Scoring | probabilité de défaut (régression logistique), classes A à E, suivi des entraînements dans MLflow, rejeu CSV → SQLite ; appel avec délai et mode dégradé | `scoring-api/` |
| Lakehouse | ingestion Parquet partitionnée, Data Vault (hubs, liens, satellites hashdiff), marts risque, contrôles qualité (PySpark) ; dédoublonnage des clients (Spark Scala) ; tables Hive et contrôles Impala | `data/` |
| Transformation | modèles dbt en étoile, tests génériques et singuliers, Elementary | `dbt/` |
| Orchestration | DAG Airflow quotidien, Asset Bundle Databricks, publication BigQuery | `orchestration/`, `databricks/` |
| Restitution | Prometheus + Grafana (tableau de bord et alerte provisionnés), kit Power BI (export, modèle, mesures DAX) | `supervision/`, `powerbi/` |
| Assistant | réponses sourcées sur la politique de crédit : recherche TF-IDF + SVD, PostgreSQL + pgvector, synthèse par LLM en option | `assistant/` |
| DevSecOps | gitleaks, Semgrep, KICS (Checkmarx), Snyk, OWASP ZAP, Jenkinsfile, cartographie des risques, étude Fortify | `.github/`, `infra/jenkins/`, `docs/securite/` |
| Infrastructure | Terraform (AWS, Azure, GCP), CloudFormation, Ansible, Puppet, manifeste XL Deploy | `infra/` |

## Architecture

```
frontend (Angular 19, PrimeNG) ──nginx──► backend (Spring Boot 3.3, Java 21, hexagonal) ──► PostgreSQL 16
        │                                     ├──► MongoDB 7 (journal d'audit)
        │                                     └──► scoring-api (FastAPI, scikit-learn, MLflow)
        └──► assistant (FastAPI, pgvector)
data/ (PySpark, Spark Scala, Hive, Impala) ──► dbt (DuckDB / Databricks) ──► BigQuery, Power BI
                    orchestré par Airflow (orchestration/) ou Databricks Jobs (databricks/)
```

Les décisions structurantes sont consignées dans `docs/adr/`.

## Démarrage rapide

```bash
cp .env.example .env                       # puis changer les mots de passe
docker compose up -d --build               # application
docker compose --profile supervision up -d # + Prometheus (9090) et Grafana (3000)
```

- Interface : http://localhost:4200 (Demandes, Contrats, Assistant)
- API et OpenAPI : http://localhost:8080/swagger-ui.html

Chaîne de données en local : voir `data/README.md`, puis `dbt build` dans `dbt/` (profil DuckDB).

## Tests

| Composant | Commande | Contenu |
|---|---|---|
| API Java | `cd backend && mvn verify` | domaine en TDD, cas d'usage, MockMvc, ArchUnit, Testcontainers (PostgreSQL + MongoDB), adaptateur HTTP |
| Front-end | `cd frontend && npm run test:ci` | composants et services (Jasmine/Karma) |
| Bout en bout | `docker compose up -d && cd frontend && npm run e2e` | parcours d'octroi (Playwright) |
| Scoring | `cd scoring-api && pip install -r requirements-dev.txt && pytest` | modèle, API, MLflow, rejeu |
| Assistant | `cd assistant && pytest` | découpage, recherche, réponse sourcée, pgvector (CI) |
| Lakehouse | `cd data && pytest` ; `cd data/scala && sbt test` | Data Vault, marts aux bornes, pipeline complet ; job Scala |
| dbt | `cd dbt && dbt build --target local --exclude package:elementary` (DuckDB) ; en CI : PostgreSQL + Elementary | modèles et tests de qualité |
| IaC | voir le job `iac` de la CI | terraform validate, ansible-lint, puppet parser, cfn-lint, xmllint |

La CI GitHub Actions exécute l'ensemble à chaque push, ainsi que les analyses de sécurité.

## Limites connues (honnêtes)

- **Cloudera CDP** n'est pas disponible gratuitement : `data/docker-compose.data.yml` en reproduit les briques open source (HDFS, Hive, Impala). Cette pile, les scripts Hive et les contrôles Impala ne sont pas exécutés en CI.
- **Fortify** et **XL Deploy** sont sous licence : étude comparative et commandes prêtes (`docs/securite/etude-fortify.md`), manifeste validé syntaxiquement (`infra/xldeploy/`), non exécutés.
- **Databricks** : l'Asset Bundle n'est pas déployé en CI (il faut un espace de travail et un jeton).
- **Elementary** ne prend pas en charge DuckDB : il tourne en CI sur PostgreSQL, où les marts sont chargés par `dbt/charger_postgres.py`.
- **Power BI** : le `.pbix` n'est pas versionné (binaire, Windows) ; le dossier `powerbi/` permet de le construire.
- **Assistant** : réalisé en Python (FastAPI + pgvector) plutôt qu'avec Spring AI ; sans clé d'API il répond par extraits cités.
- **Snyk** ne tourne que si le secret `SNYK_TOKEN` est configuré dans le dépôt.
- Pas d'authentification des utilisateurs : prochaine étape (Spring Security + OIDC).
