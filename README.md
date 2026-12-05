# credit-risk-lakehouse

Plateforme de pilotage du risque de crédit d'une banque de détail : dépôt et évaluation des demandes de crédit, décision de l'analyste, puis (lots suivants) data lake, data marts, scoring et tableaux de bord.

> **État : lot 1 livré** (octroi de crédit). Les fonctionnalités des lots 2 à 8 sont décrites dans la feuille de route ; elles ne sont pas encore développées.

## Contexte métier

Un conseiller dépose une demande (revenus, charges en cours, montant, durée). La politique d'octroi calcule immédiatement :

- le **taux** selon un barème par durée (≤ 84 mois : 4,50 % ; ≤ 180 mois : 4,00 % ; au-delà : 3,80 %) ;
- la **mensualité** à annuités constantes, arrondie au centime supérieur ;
- le **taux d'endettement** = (charges + mensualité) / revenus ;
- une **recommandation** : avis favorable (≤ 33 %), étude approfondie (33 à 35 %), refus automatique (> 35 %, plafond inspiré de la recommandation du HCSF).

L'analyste statue ensuite, avec un motif obligatoire. Un accord est **impossible** au-delà du plafond de 35 % : la règle est portée par le domaine et vérifiée par les tests.

Cycle de vie : `DEPOSEE → EVALUEE → ACCORDEE | REFUSEE`. Toute autre transition est refusée.

## Architecture

```
backend/                     Spring Boot 3.3, Java 21 – architecture hexagonale
  domain/model               agrégat DemandeCredit, Emprunteur, Evaluation, Decision (Java pur)
  domain/service             PolitiqueOctroi (barème, mensualité, endettement)
  domain/port/in|out         cas d'usage exposés / dépendances attendues
  application                ServiceDemandes (orchestration, sans framework)
  adapter/in/web             API REST, validation Jakarta, erreurs RFC 7807
  adapter/out/persistence    JPA (Jakarta EE), Flyway, PostgreSQL
frontend/                    Angular 19, PrimeNG 19, PrimeFlex
```

Les règles d'architecture (domaine sans Spring ni Jakarta, application sans adaptateurs) sont vérifiées par **ArchUnit**. La base PostgreSQL double les invariants critiques par des contraintes `CHECK` (bornes produit, décision motivée pour une demande statuée).

## Démarrage rapide

Prérequis : Docker et Docker Compose.

```bash
cp .env.example .env        # puis changer le mot de passe
docker compose up -d --build
```

- Interface : http://localhost:4200
- API et documentation OpenAPI : http://localhost:8080/swagger-ui.html
- Santé et métriques Prometheus : http://localhost:8080/actuator/health, `/actuator/prometheus`

Développement sans Docker : `cd backend && mvn spring-boot:run` (PostgreSQL local requis), puis `cd frontend && npm ci && npm start` (proxy `/api` vers le port 8080).

## API

| Méthode | Chemin | Rôle |
|---|---|---|
| POST | `/api/demandes` | déposer et évaluer une demande |
| GET | `/api/demandes?statut=EVALUEE` | lister (filtre facultatif) |
| GET | `/api/demandes/{id}` | consulter |
| POST | `/api/demandes/{id}/decision` | statuer (`accordee`, `analyste`, `motif`) |

Erreurs : 400 (validation), 404 (inconnue), 422 (règle métier enfreinte), au format `ProblemDetail`.

## Tests

| Niveau | Outils | Commande |
|---|---|---|
| Domaine et application | JUnit 5, AssertJ, tests paramétrés aux bornes | `cd backend && mvn test` |
| Web | `@WebMvcTest`, MockMvc | `mvn test` |
| Architecture | ArchUnit | `mvn test` |
| Intégration | Testcontainers PostgreSQL 16, Flyway | `cd backend && mvn verify` (Docker requis) |
| Front-end | Jasmine, Karma (ChromeHeadless) | `cd frontend && npm run test:ci` |
| Bout en bout | Playwright sur Docker Compose | `docker compose up -d` puis `cd frontend && npm run e2e` |

La CI GitHub Actions exécute tout cela, plus une recherche de secrets (gitleaks).

## Feuille de route

| Lot | Contenu | État |
|---|---|---|
| 1 | Octroi de crédit (domaine en TDD, API, écrans, CI) | livré |
| 2 | Échéanciers, impayés, journal d'audit MongoDB | à faire |
| 3 | Service de scoring FastAPI + MLflow | à faire |
| 4 | Data Lake HDFS, Hive, Data Vault, marts PySpark, job Scala, contrôles Impala | à faire |
| 5 | dbt, Elementary, Airflow, Databricks, BigQuery | à faire |
| 6 | Power BI, Grafana, assistant RAG (Spring AI + pgvector) | à faire |
| 7 | Chaîne DevSecOps (Jenkins, Semgrep, Snyk, KICS, ZAP), Terraform, CloudFormation, Ansible, Puppet | à faire |
| 8 | Durcissement, documentation, version 1.0.0 | à faire |

## Limites connues

- Barème et plafond simplifiés à des fins de démonstration ; pas d'authentification au lot 1.
- Les composants Cloudera, Fortify et XL Deploy des lots suivants ne sont pas disponibles gratuitement : ils seront remplacés par une pile équivalente ou une intégration préparée, et cela sera indiqué ici.
