
# NabdIA — AI & Guidance Service

Microservice d'intelligence artificielle du projet NabdIA,
chargé de classifier les situations d'urgence, d'interpréter
les réponses du témoin et d'orchestrer un parcours de guidage
basé sur des fiches de protocoles.

## Responsable

Nada EL OUKILI

## Technologies

- Python 3.11
- FastAPI
- Uvicorn
- Ollama / Mistral
- LangGraph
- Pydantic
- Microsoft Presidio
- spaCy
- Pytest
- Docker

## Architecture

- app/ : configuration et endpoints FastAPI.
- agents/ : classification, interprétation et client Ollama.
- graphs/ : orchestration du workflow LangGraph.
- guardrails/ : validation et protection des données.
- schemas/ : modèles Pydantic.
- clients/ : client Mock Protocol Management.
- data/ : fiches fictives de protocoles.
- tests/ : tests automatisés.

## Scénarios supportés

- ARRET_CARDIAQUE
- HEMORRAGIE
- BRULURE
- ETOUFFEMENT
- INCONSCIENCE
- AVC
- INCONNU (fallback)

## Installation locale

Prérequis : Python 3.11 et Ollama.

    python -m venv .venv

Activation sous Windows :

    .\.venv\Scripts\Activate.ps1

Installation des dépendances :

    pip install -r requirements.txt
    python -m spacy download fr_core_news_md

Installation du modèle :

    ollama pull mistral

Créer un fichier .env à partir de .env.example.

    OLLAMA_URL=http://localhost:11434
    OLLAMA_MODEL=mistral:latest

Démarrer Ollama s'il n'est pas déjà actif :

    ollama serve

Démarrer FastAPI :

    python -m uvicorn app.main:app --reload --port 8000

## Exécution avec Docker

Prérequis : Docker Desktop et Ollama installé sur la machine hôte.

    docker compose up --build -d

Consulter les logs :

    docker compose logs -f

Arrêter le service :

    docker compose down

## API REST

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| GET | /health | État du service |
| POST | /ai/classify | Classification |
| POST | /ai/interpret | Interprétation |
| POST | /ai/message | Démarrage d'une session |
| POST | /ai/next-step | Navigation entre étapes |

Documentation Swagger :

http://localhost:8000/docs

## Exemple de classification

POST /ai/classify

    {
        "message": "Une personne saigne abondamment"
    }

## Tests automatisés

Exécution locale :

    python -m pytest tests/ -v

Exécution dans Docker :

    docker compose exec ai-guidance python -m pytest tests/ -v

## Sécurité

- Validation des entrées et sorties avec Pydantic.
- Masquage des données personnelles avec Presidio.
- Détection des CIN et téléphones marocains.
- Fallback en cas de résultat incertain.
- Seuil de confiance provisoire de 0.7.
- Consignes provenant uniquement des fiches de protocoles.

## Limites du Sprint 2

- Les protocoles JSON sont fictifs et réservés aux tests.
- Le LLM ne génère pas directement de consignes médicales.
- Les sessions LangGraph sont conservées en mémoire.
- Le masquage des données personnelles n'est pas exhaustif.
- Le prototype n'est pas validé pour une utilisation médicale.
- L'intégration des services Spring Boot est prévue au Sprint 3.

## Branche Git

feature/ai-guidance

## Intégration Sprint 3–5
En mode intégré utiliser le docker-compose.yml à la racine. Le client ProtocolClient
appelle Spring Boot Protocols via PROTOCOL_URL. PROTOCOL_MODE=demo accepte uniquement
les fiches TEST ; validated accepte uniquement VALIDATED. mock est réservé aux tests
locaux et au compose autonome. Le navigateur/mobile appelle Users (JWT), qui transmet
l'UUID et une opération idempotente à l'IA. Les instructions ne sont jamais générées
par le modèle. L'état LangGraph reste en mémoire d'un processus.
