# NabdIA
Plateforme intelligente d'assistance aux premiers secours (projet d'équipe, ENSA Tanger).
Le LLM sert uniquement à comprendre le langage naturel : les consignes viennent de fiches réflexes validées.

## Architecture

| Composant | Dossier | Techno | Port | Responsable |
|---|---|---|---|---|
| Frontend | `web/` | React, Vite, PWA | 5173 | À définir |
| API Gateway | `gateway/` | Spring Cloud Gateway | 8080 | À définir |
| Service 1 : Users & Sessions | `services/users/` | Spring Boot, PostgreSQL | 8081 | Douae |
| Service 2 : AI & Guidance | `services/ai/` | FastAPI, LangGraph | 8000 | Nada |
| Service 3 : Protocols | `services/protocols/` | Spring Boot, PostgreSQL, Qdrant | 8082 | Salma |

Infrastructure (Docker) : PostgreSQL (une base par service), Qdrant, Ollama.

Règle : chaque service possède ses données. Aucun accès direct à la base d'un autre service, uniquement via son API REST.

## Démarrage

    git clone <url-du-depot>
    cd NabdIA
    git checkout develop
    copy .env.example .env

## Workflow Git

- `main` : version stable, aucun push direct.
- `develop` : branche d'intégration.
- Une branche par personne, créée depuis `develop` :
  - `feature/users` (Douae)
  - `feature/ai` (Nada)
  - `feature/protocols` (Salma)
- Fin de sprint : Pull Request vers `develop`, relue par une autre personne.
- Chacun ne modifie que le dossier de son service.

## Scénarios (noms communs)

`ARRET_CARDIAQUE`, `HEMORRAGIE`, `BRULURE`, `ETOUFFEMENT`, `INCONSCIENCE`, `AVC`, `INCONNU`