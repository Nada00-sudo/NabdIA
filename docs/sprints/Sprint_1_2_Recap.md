# NabdIA — état des Sprints 1 et 2
Équipe : Nada El Oukili, Douae Rajei, Salma Marzouk — ENSA Tanger.

Sprint 1 : structure du monorepo, branches et organisation GitHub Projects déjà réalisées selon l'équipe.
Les commits initiaux sont conservés. Les documents de conception et de répartition fournis par l'équipe
restent les références de planification.

Sprint 2 : les trois microservices ont été développés sur les branches historiques.
| Branche historique | Responsable | Éléments vérifiés dans le dépôt |
|---|---|---|
| feature/users | Douae | Spring Boot, JPA, JWT, sessions, réponses, bilan, Postman |
| feature/ai-guidance | Nada | FastAPI, Ollama/Mistral, classificateur, interpréteur, LangGraph, garde-fous, mock, Docker |
| feature/protocols | Salma | Spring Boot, JPA, fiche/étape/transition, DTO, recherche et validation |

Le Sprint 3 a fusionné les trois historiques sans réécrire leurs commits. Les écarts qui subsistaient
(question absente dans le DTO, contrat mobile/AI divergent, mock local, déploiement incomplet)
ont été traités dans les branches d'intégration. Les fiches cliniques officielles ne figurent pas dans
les données récupérées ; aucune fiche fictive n'est présentée comme médicalement validée.
