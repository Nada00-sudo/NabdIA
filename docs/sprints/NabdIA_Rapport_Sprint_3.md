# NabdIA — Rapport du Sprint 3
**Intégration des microservices et interface mobile**

Équipe : Nada El Oukili — AI & Guidance ; Douae Rajei — Users & Sessions ; Salma Marzouk — Protocol Management.  
ENSA Tanger · Projet NabdIA · Clôture technique du lot : 31 décembre 2026.  
Branche : `sprint/3-integration` (publiée sur GitHub le 31 décembre 2026).

## Objectif
Connecter les trois microservices autonomes du Sprint 2 et conserver l'interface mobile réalisée
par Douae. Assurer un contrat REST commun sur le parcours session → classification → fiche → transition → bilan.

## Audit des branches existantes
- `main` et `develop` : `0972009` ; structure initiale du monorepo.
- `feature/users` : `0628609` ; contient `ec5a55b` (« Sprint 3: add Expo mobile accounts, guest sessions, GPS, guidance client and history »).
- `feature/protocols` : `d833538`, déjà inclus dans l'historique de `feature/users`.
- `feature/ai-guidance` : `becc4a1` ; agents, LangGraph, mocks, garde-fous et Docker.
- Les merges ont préservé les commits d'origine, puis les contrats ont été alignés (commit local `a479b34`, commit publié `d51de2a` ; arbre de fichiers identique).

## Tâches et livrables
| ID | Responsable de domaine | Tâche | État |
|---|---|---|---|
| S3-01 | Équipe | Fusionner les trois branches et résoudre les écarts | Réalisé et publié |
| S3-02 | Douae | Intégrer et conserver l'application Expo (comptes, invité, sessions, historique) | Réalisé |
| S3-03 | Salma | Ajouter la question, les types et les transitions au contrat Spring Boot | Réalisé |
| S3-04 | Nada | Remplacer le mock implicite par ProtocolClient HTTP et adapter les DTO | Réalisé |
| S3-05 | Douae / Nada | Utiliser le même UUID, sécuriser le guidage via Users et gérer la répétition d'une opération | Réalisé |
| S3-06 | Équipe | Valider le parcours intégré | Validé ultérieurement au Sprint 5 (H2 + modèle simulé) |

## Résultat
Le frontend ne contacte plus le service IA sans contrôle de session. Users transmet l'UUID à FastAPI,
l'IA appelle Protocols par HTTP, et Users enregistre la réponse et le bilan. Les comptes et invités sont isolés.
Les fiches TEST sont distinguées de VALIDATED. La branche Sprint 3 contient les historiques et les corrections d'intégration.

Les tâches sont attribuées par domaine à partir du projet ; les modifications complémentaires ont été réalisées
dans la branche d'intégration et ne constituent pas une déclaration d'activité individuelle des membres.
