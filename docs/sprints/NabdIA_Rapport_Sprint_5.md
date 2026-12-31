# NabdIA — Rapport du Sprint 5
## Tests, sécurisation, intégration continue et préparation de la livraison

**Projet :** NabdIA – prototype pédagogique  
**Établissement :** ENSA Tanger, Génie Informatique  
**Équipe :** Nada El Oukili, Douae Rajei, Salma Marzouk  
**Date de validation locale :** 31 décembre 2026  
**Branche finale :** `sprint/5-validation` (publiée sur GitHub ; [PR #17 vers develop](https://github.com/Nada00-sudo/NabdIA/pull/17))

### 1. Objectif du sprint
Valider les services intégrés du Sprint 4, couvrir les erreurs et l'isolation des sessions, automatiser
les contrôles, préparer l'application, les instructions de lancement et la livraison par sprint.

### 2. Tâches à intégrer dans GitHub Projects
Les responsables sont proposés selon les domaines historiques ; le rapport ne prétend pas
que chaque membre a personnellement exécuté toutes les modifications d'intégration.

| ID | Responsable proposé | Titre | Critère d'acceptation | État au 31/12 |
|---|---|---|---|---|
| S5-01 | Nada | Valider l'IA et son contrat REST | Tests agents, graphe, PII, fiches, contrat Java, panne, rejeu | Done local – 70/70 |
| S5-02 | Douae | Tester comptes, JWT, sessions et rejeu | Isolation compte/invité, entrées invalides, guidage idempotent, GPS et bilan | Done local – 4/4 |
| S5-03 | Salma | Tester le cycle de vie des fiches | H2, refus d'accès admin, transitions invalides, six fiches TEST, non-promotion | Done local – 4/4 |
| S5-04 | Équipe | Tester l'intégration de bout en bout | 3 services démarrés, parcours Oui/Non, inscription, JWT, GPS, historique et bilan | Done local avec H2 et Ollama simulé |
| S5-05 | Douae | Vérifier la compilation du frontend | TypeScript sans erreur et export web Expo réussi | Done local |
| S5-06 | Équipe | Mettre en place GitHub Actions | CI Python, Maven, TypeScript, Compose, smoke conteneurisé avec double Ollama | Réalisé ; workflow GitHub déclenché, résultat à confirmer |
| S5-07 | Équipe | Vérifier Docker/PostgreSQL/Mistral réel | Démarrer les conteneurs et exécuter smoke.py avec le modèle local Mistral | À valider sur machine Docker |
| S5-08 | Équipe | Livrer rapports, README et PR finale | Branches Sprint 3/4/5, rapports Markdown, instructions ; PR vers develop après revue | Branches et rapports publiés ; PR #17 ouverte en brouillon |

### 3. Résultats effectivement observés
| Vérification | Résultat | Conditions |
|---|---|---|
| Tests Python | 70 réussis, 0 échec (1 avertissement dépendance pytest) | Python 3.12, pytest ; modèles/français spaCy présents ; LLM simulé |
| Tests Java Users | 4 réussis, 0 échec | Compilation Java 17 sur JDK 21, JUnit, H2 |
| Tests Java Protocols | 4 réussis, 0 échec | Compilation Java 17 sur JDK 21, JUnit, H2 |
| TypeScript | npm run check : réussi | npm ci ; Expo / React Native |
| Web | npm run build:web : réussi | Export statique Expo |
| Smoke HTTP 3 services | PASS | Deux Spring Boot + FastAPI démarrés réellement, bases H2 distinctes, faux serveur Ollama ; appel direct Users |
| YAML Compose / CI | Syntaxe analysée | Docker et GitHub Actions non exécutés dans cet environnement |

**Bilan : 78 tests automatisés réussis (70 Python + 8 Java), plus un smoke HTTP intégré.**
Les commandes Maven complètes ont rencontré des contraintes de téléchargement et l'environnement
initial ne possédait qu'un JRE. Les sources Java et les tests ont été compilés avec un JDK 21
récupéré, puis exécutés directement via JUnit. Le passage de `./mvnw verify` en CI devra être confirmé.
Le smoke HTTP a réellement traversé Users → AI → Protocols → base et testé les parcours Oui/Non ;
il n'a pas exécuté Nginx, Docker, PostgreSQL ni le vrai modèle Mistral.

### 4. Sécurisation et résilience
- JWT et vérification d'appartenance de chaque session ; historique inaccessible aux invités.
- Répétition de la même opération sans duplication de réponse ; changement de payload refusé.
- Entrées et sorties structurées, filtre PII, pas d'accès aux services internes via le gateway prévu.
- Uniquement fiches TEST en mode demo, VALIDATED en mode validated ; absence/panne = arrêt sûr.
- Secrets générés et ignorés par Git ; GPS transmis uniquement par action explicite, pas envoyé à l'IA.
- Pas de garantie d'anonymisation absolue ni de sûreté médicale ; le score du LLM n'est pas calibré.
- État LangGraph en mémoire : interruption en cas de redémarrage. Persistances de bilan sur Users.

### 5. Validation finale à effectuer sur PC
```powershell
python scripts/init-env.py
ollama pull mistral:latest
docker compose up --build -d
docker compose ps
python scripts/smoke.py
```
Ouvrir http://localhost:8080 et exécuter un parcours fictif. Pour tester Docker sans télécharger
le LLM, utiliser `docker compose -f docker-compose.yml -f docker-compose.smoke.yml up --build -d`
puis `python scripts/smoke.py`. Ce profil simule le modèle, pas une évaluation médicale.

### 6. Conclusion et livraison
L'intégration logicielle des trois microservices est vérifiée en environnement local de test ;
l'application web a été compilée. Docker/PostgreSQL, Mistral réel, téléphone et CI distante demeurent
des critères de recette à vérifier. La publication GitHub a été effectuée le 31 décembre 2026 après connexion du compte. Les trois branches
de sprint ont été vérifiées par comparaison des arbres Git avec la livraison locale ; les branches
historiques n'ont pas été modifiées. La [PR #17](https://github.com/Nada00-sudo/NabdIA/pull/17)
`sprint/5-validation → develop` est ouverte en brouillon, en attente de la CI et de la revue d'équipe.
Toute utilisation réelle exige des fiches approuvées par des professionnels, des numéros
d'urgence locaux vérifiés, TLS, RBAC admin, rétention des données et une validation clinique indépendante.
