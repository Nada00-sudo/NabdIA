# NabdIA — Rapport du Sprint 4
## Finalisation du MVP et mise en service des trois microservices

**Projet :** NabdIA – prototype pédagogique d'assistance aux premiers secours  
**Établissement :** ENSA Tanger, Génie Informatique  
**Équipe :** Nada El Oukili, Douae Rajei, Salma Marzouk  
**Date de clôture technique du lot :** 31 décembre 2026  
**Branche :** `sprint/4-mvp` (publiée sur GitHub, commit MVP `69c7b5a` ; arbre identique au commit local `9c618ee`)

### 1. Objectif du sprint
Partir de l'intégration du Sprint 3 pour disposer d'un prototype complet et démontrable :
trois microservices reliés, une interface accessible sur navigateur et mobile, un parcours de
guidage fictif, un bilan, l'historique et une configuration de démarrage commune.

### 2. Tâches à intégrer dans GitHub Projects
Les responsables ci-dessous correspondent aux domaines historiques ; ils constituent une répartition
proposée pour le suivi des tickets, pas une attestation du temps de travail de chaque personne.

| ID | Responsable proposé | Titre du ticket | Critères d'acceptation | État au 31/12 |
|---|---|---|---|---|
| S4-01 | Nada | Intégrer le guidage avec les fiches de Protocols | Appel REST par scénario/langue, rejet de statut non autorisé, métadonnées id/version | Réalisé ; validé par tests S5 |
| S4-02 | Salma | Compléter la gestion et validation des fiches | Créer, lire, modifier un brouillon, soumettre, valider/rejeter ; transitions cohérentes ; clé admin locale | Réalisé ; validé H2 |
| S4-03 | Salma / Nada | Ajouter les six fiches fictives de démonstration | Statut TEST, insertion idempotente, aucune conversion en VALIDATED | Réalisé ; validé H2 |
| S4-04 | Nada | Conserver les garde-fous et le fallback | Pas de consigne générée ; erreur explicite en cas de panne ou doute ; PII filtrées avant LLM | Réalisé ; validé Python |
| S4-05 | Douae | Finaliser GPS, bilan et historique | Position enregistrée sur demande, réponses et scénario enregistrés, accès contrôlé | Réalisé ; validé H2 et smoke |
| S4-06 | Douae / Équipe | Partager l'interface Expo mobile et web | Version navigateur compilée ; même API authentifiée ; message d'interruption visible | Réalisé ; build web validé ; appareil physique à tester |
| S4-07 | Équipe | Ajouter la passerelle et le démarrage Compose | Gateway, 3 services, 2 PostgreSQL, Ollama, secrets .env, ports documentés | Configuré ; déploiement Docker complet à vérifier |

### 3. Réalisation technique
- **Users & Sessions (Spring Boot, port 8081)** : comptes, JWT, accès invité, contrôle d'appartenance,
  historique, GPS volontaire, clôture et bilan. Le guidage utilise une opération idempotente.
- **AI & Guidance (FastAPI, port 8000)** : Ollama/Mistral, classification, interprétation, LangGraph,
  Presidio et validation Pydantic. Le graphe sélectionne une étape d'une fiche préexistante.
- **Protocol Management (Spring Boot, port 8082)** : fiches, étapes et transitions, stockées dans
  leur propre base. Recherche par scénario/langue/statut exacts ; administration protégée par clé
  locale et contrôles de cohérence. Six scénarios de démonstration : ARRET_CARDIAQUE, HEMORRAGIE,
  BRULURE, ETOUFFEMENT, INCONSCIENCE et AVC ; INCONNU entraîne le repli.
- **Interface** : l'application Expo de Douae a été conservée et exportée pour navigateur. JWT en
  SecureStore sur mobile et en mémoire sur web. Nginx sert le frontend et route l'API Users sur 8080.
- **Déploiement** : Docker Compose, Dockerfiles et deux bases isolées, démarrage Ollama local.
  Génération de secrets avec `python scripts/init-env.py`.

### 4. Livrables
- `services/users`, `services/ai`, `services/protocols`
- `mobile` (frontend partagé), `gateway` (passerelle), `web/README.md`
- `docker-compose.yml`, `.env.example`, `scripts/init-env.py`
- `README.md`, `docs/architecture.md`

### 5. Résultat et limites
Le lot du MVP de démonstration est implémenté ; la validation technique a été menée au Sprint 5.
Les fiches présentes sont uniquement fictives et identifiées TEST. Aucune consigne clinique
officielle ni validation clinique n'est revendiquée. Mistral demeure le modèle configuré ; les
tests d'intégration utilisent un double de test Ollama. Le déploiement Docker/PostgreSQL réel
et le test sur téléphone doivent être exécutés par l'équipe.

**Décisions de réalisation :** Nginx remplace la passerelle Spring Cloud Gateway planifiée pour
réduire la complexité du MVP ; le contrôle JWT reste chez Users. La recherche est déterministe
plutôt que vectorielle ; Qdrant reste un profil optionnel non utilisé. L'administration passe
par une API à clé locale (pas encore une interface admin RBAC). La voix, le multilingue,
le mode PWA hors ligne et la validation clinique ne sont pas livrés.
