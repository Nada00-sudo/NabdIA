# NabdIA — ENSA Tanger

Prototype pédagogique d'assistance aux premiers secours. Le LLM comprend les messages ;
les consignes sont issues exclusivement des fiches récupérées. **Aucune fiche médicale
validée n'est fournie. Le mode par défaut est une simulation fictive, non destinée à une urgence réelle.**

## Architecture intégrée

```text
Web / Expo mobile -> Gateway (8080) -> Users & Sessions (8081) -> AI & Guidance (8000)
                                         |                        |         |
                                    PostgreSQL users        Ollama       Protocols (8082)
                                                                         |
                                                                   PostgreSQL protocols
```

| Composant | Dossier | Responsable initial | Port |
|---|---|---|---|
| Users & Sessions | services/users | Douae | 8081 |
| AI & Guidance | services/ai | Nada | 8000 |
| Protocol Management | services/protocols | Salma | 8082 |
| Mobile + web | mobile, web | Douae / équipe | 8080 (web), 8081 Expo dev par défaut |
| Gateway | gateway | équipe | 8080 |

Gateway Nginx sert le build Expo web et route les API Users. JWT et contrôle
d'appartenance de session sont appliqués par Users. Les services ne lisent jamais la
base d'un autre service. Qdrant reste disponible comme profil facultatif ; la
recherche des fiches du MVP se fait par scénario/langue/statut exacts, pas par similarité.
Le projet est local/démonstration ; HTTPS, authentification administrative par rôles,
politique de rétention et persistance de LangGraph restent à traiter avant production.

## Démarrage rapide (Windows PowerShell, Docker Desktop)

Depuis la racine :

```powershell
python scripts/init-env.py
ollama list
ollama pull mistral:latest
docker compose up --build -d
docker compose ps
```

Ollama doit être démarré localement ; le port 11434 doit être accessible aux conteneurs
via host.docker.internal. Si nécessaire, configurer OLLAMA_HOST côté hôte et limiter
l'accès au réseau local de Docker. Ne jamais exposer Ollama publiquement.
Le fichier .env contient des secrets générés ; ne pas le pousser. Ne pas écraser
un .env existant. Si d'anciens volumes ont d'autres identifiants, réutiliser les
identifiants précédents plutôt que supprimer les données.

- Ouvrir http://localhost:8080 (version navigateur).
- Cliquer sur Démarrer, saisir une description **fictive** de saignement, attendre
  la classification, répondre Oui/Non, clôturer et lire le bilan.
- Inscription/connexion disponibles, accès invité possible, historique réservé au compte.
- GPS facultatif : autoriser puis enregistrer explicitement la position dans le bilan.
- Si Ollama est indisponible ou la classe incertaine, le guidage s'arrête sans consigne inventée.

Vérifier : http://localhost:8081/health, http://localhost:8082/api/protocols/health,
http://localhost:8000/health, http://localhost:8080/health.
Pour arrêter : `docker compose down` (sans -v pour conserver les données).

### Mobile Expo

```powershell
cd mobile
npm ci
$env:EXPO_PUBLIC_API_URL="http://ADRESSE_IP_DU_PC:8080"
npm start
```

Pour un émulateur Android, utiliser http://10.0.2.2:8080. Sur appareil physique,
connecter le téléphone au même réseau et autoriser ponctuellement le port 8080
dans le pare-feu. Le mode HTTP local sert uniquement à la démonstration.
Pour un test sur le navigateur, utiliser la version intégrée du gateway.

### Ollama conteneurisé (option)

Configurer OLLAMA_URL=http://ollama:11434 dans .env, puis
`docker compose --profile ollama up --build -d` et
`docker compose exec ollama ollama pull mistral:latest`.
Ne pas lancer le serveur Ollama hôte simultanément sur le même port.

### Fiches fictives et validées

NABDIA_DEMO_MODE=true et PROTOCOL_MODE=demo : 6 fiches de test sont créées
dans le service Protocols. Elles portent le statut TEST, sont visiblement fictives
et ne peuvent pas être validées. Pour un futur environnement de validation,
NABDIA_DEMO_MODE=false et PROTOCOL_MODE=validated : uniquement les fiches
VALIDATED de source renseignée sont accessibles à l'IA. Sans fiche, arrêt sûr.
La validation technique ne remplace pas la revue par un professionnel qualifié.

## Contrat et appels

Voir [docs/architecture.md](docs/architecture.md). Les API internes sont exposées
en loopback pour le développement, non relayées par la passerelle.
Le service AI garde l'état en mémoire d'un seul processus : un redémarrage
interrompt les parcours en cours ; le bilan déjà enregistré reste dans Users.
Le client mobile affiche les erreurs et ne prétend pas qu'un guidage interrompu a réussi.

## Tests
- AI : `cd services/ai && python -m pytest -q` (installer requirements et fr_core_news_md).
- Users : `cd services/users && ./mvnw test` (Windows : mvnw.cmd test).
- Protocols : `cd services/protocols && ./mvnw test`.
- Expo : `cd mobile && npm ci && npm run check && npm run build:web`.
- API intégrée : `python scripts/smoke.py` (après démarrage, mode TEST avec Ollama).
- CI : voir .github/workflows/ci.yml.

## Git

`main` stable, `develop` intégration ; branches historiques conservées.
Les branches sprint/3-integration, sprint/4-mvp et sprint/5-validation
représentent les lots distincts. Ouvrir une PR finale vers develop, après revue.
Rapports : docs/sprints/.
