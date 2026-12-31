# Contrat d'intégration NabdIA

## Flux
1. Le frontend appelle POST /api/sessions via le gateway (JWT optionnel pour créer une session).
2. Users renvoie l'UUID de session et, pour un invité, un JWT limité à cette session.
3. POST /api/sessions/{id}/guidance avec Authorization: Bearer et {"message":"description fictive"}.
4. Users vérifie le propriétaire, appelle POST /ai/message avec session_id identique et message.
5. AI anonymise puis classifie ; GET /api/protocols/search?scenario=HEMORRAGIE&lang=fr.
6. Protocols renvoie une fiche structurée TEST (démo) ou VALIDATED (hors démo).
7. AI retourne étape, instruction, question et métadonnées id/version/statut ; Users conserve le résultat.
8. POST /api/sessions/{id}/guidance/next avec {"currentStep":1,"operationId":"unique-1","answer":true}.
9. Users appelle /ai/next-step ; l'IA interprète la réponse et le graphe applique la transition.
10. Users sauvegarde la réponse de façon idempotente et retourne le prochain état.
11. POST /api/sessions/{id}/close puis GET /api/sessions/{id}/bilan.
12. GET /api/sessions/history pour un compte ; GPS opt-in via POST /api/sessions/{id}/location.

Format AI : session_id, scenario, classification_confidence, current_step, instruction,
question, interpretation, interpretation_confidence, protocol_id, protocol_version,
protocol_status, finished, error. Le frontend adapte ce contrat en TypeScript.
Le contrat Protocols utilise typeQuestion et etapeSuivanteOrdre ; ProtocolClient
effectue la conversion vers type_question et etape_suivante. Une fiche doit avoir
une étape 1, des ordres uniques et des transitions cohérentes et acycliques.

## Administration locale des protocoles (Postman)
Les opérations suivantes exigent X-Protocol-Admin-Key (secret dans .env) sur 127.0.0.1:8082 :
GET/POST /api/protocols, GET/PUT /api/protocols/{id},
POST /api/protocols/{id}/submit, /validate, /reject.
Seuls les brouillons sont éditables. TEST ne peut jamais devenir VALIDATED.
La recherche est accessible au service IA dans le réseau. Aucun accès administrateur
par le gateway public. Le secret est une solution locale de démonstration, pas un RBAC de production.

## Sécurité
JWT signé par Users + contrôle par session ; comptes et invités isolés. Les réponses
de l'IA sont structurées et validées. Les textes originaux de messages ne sont pas
stockés dans Users ; l'IA conserve uniquement le texte traité par Presidio en mémoire.
Le score du LLM n'est pas une probabilité calibrée. Les fiches TEST ne constituent
pas des instructions médicales. Pas de fallback local implicite lors d'une panne de Protocols.
