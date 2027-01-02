# NabdIA · Utilisateurs et sessions

Sprint 2 · Douae · Java 17+, Spring Boot, PostgreSQL. Depuis services/users, ouvrir PowerShell avec Docker Desktop démarré.

```powershell
function New-NabdSecret {
  $bytes = New-Object byte[] 32
  [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
  [Convert]::ToBase64String($bytes)
}
if (!(Test-Path .env)) {
  "JWT_SECRET=$(New-NabdSecret)","DB_PASSWORD=$(New-NabdSecret)" | Set-Content .env -Encoding ascii
}
docker compose up --build -d
docker compose logs -f users
```

Conserver le fichier local .env pour réutiliser le volume de données. Ne jamais le publier. Arrêter avec `docker compose down`. Ce Compose autonome utilise sa propre base privée. Pour utiliser la base du dépôt à la place, lancer depuis la racine dans la même console après avoir défini la fonction ci-dessus.

```powershell
docker compose up -d postgres-users
cd services/users
$env:JWT_SECRET = New-NabdSecret
.\mvnw.cmd spring-boot:run
```

Maven 3.9.9 recommandé. DB_URL par défaut jdbc:postgresql://localhost:5433/nabdia_users, DB_USER et DB_PASSWORD par défaut nabdia pour le Compose racine de développement. JWT_SECRET en Base64, au moins 32 octets décodés. Tests isolés avec `.\mvnw.cmd test` sur H2 ou TEST_DB_URL pointant uniquement sur une base PostgreSQL de test vide avec DB_USER et DB_PASSWORD adaptés.

## Démo

Importer NabdIA.postman_collection.json dans Postman et exécuter toute la collection en mode Runner. Les variables temporaires sont partagées pendant cette exécution. Base locale http://localhost:8081. Pour un émulateur Android, utiliser 10.0.2.2 à la place de localhost. Pour un téléphone physique, prévoir la passerelle HTTPS du Sprint 3.

| Méthode et route | Corps JSON ou résultat |
|---|---|
| GET /health | 200 si la base répond |
| POST /api/auth/register | {"email":"demo@example.org","password":"exemple123"} → 201, token, role, expiresAt |
| POST /api/auth/login | mêmes champs → 200, même format |
| POST /api/sessions | {} ou {"langue":"fr","latitude":35.7,"longitude":-5.8,"scenario":"INCONNU"} → 201, id, startedAt, guest |
| POST /api/sessions/{id}/responses | {"question":"Question de test ?","answer":true,"operationId":"demo-1"} → 201, recordedAt en UTC |
| POST /api/sessions/{id}/close | {"scenario":"AVC"} → 200, CLOSED, endedAt |
| GET /api/sessions/{id}/bilan | session et responses dans l'ordre de saisie |
| GET /api/sessions/history?page=0 | 20 sessions du compte, plus récentes en premier |

Envoyer Authorization: Bearer <token> pour rattacher une session au compte. Sans en-tête à la création, utiliser ensuite guest.token uniquement pour cette session. JWT valable 2 h, sans renouvellement. L’historique nécessite un compte. L’inscription crée uniquement USER. ADMIN se provisionne en base par un opérateur et ne donne aucun accès aux bilans des autres.

400 données invalides, 401 jeton ou identifiants invalides, 403 invité hors périmètre, 404 session absente ou inaccessible, 409 adresse déjà prise ou session clôturée. Oui = true, non = false. Une réponse incertaine ne doit pas être enregistrée comme false.

Prototype avec données fictives. Les coordonnées fournies sont persistées et le scénario est déclaré par le client. Avant usage réel, définir la conservation, sécuriser la provenance du scénario, remplacer la mise à jour automatique du schéma par des migrations et prévoir le renouvellement des accès.

## Organisation du service

Ouvrir pom.xml dans IntelliJ en mode projet Maven. Dans src/main/java/com/nabdia/users, commencer par UsersApplication, puis suivre SessionController → SessionService → SessionUrgenceRepository. Les classes entity représentent les tables. Les records dto définissent les entrées et sorties. SecurityConfig valide le JWT émis par TokenService. ApiTest illustre les parcours et les refus d’accès.

Le client peut envoyer operationId avec une réponse. Répéter la même opération dans la même session active renvoie la réponse existante. Une valeur différente pour la même clé renvoie 409. Pour les tests PostgreSQL, utiliser une base vide dédiée à chaque exécution.

## Intégration Sprint 3–5
Voir ../../README.md et ../../docs/architecture.md. AI_URL=http://ai:8000 dans Docker.
POST /api/sessions/{id}/guidance et /guidance/next contrôlent l'appartenance de la
session, transmettent l'UUID à FastAPI et sauvegardent les réponses de façon idempotente.
POST /api/sessions/{id}/location enregistre la position si l'utilisateur le demande.
La passerelle intégrée sert l'interface web sur le port 8080. Le backend reste 8081.
