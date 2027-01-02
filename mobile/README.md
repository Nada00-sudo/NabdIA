# NabdIA mobile · Douae

Prototype Expo SDK 54, React Native et TypeScript. Utiliser uniquement des données fictives. Le bouton SOS ouvre une session de test. Il ne téléphone pas aux secours.

## Essai sur émulateur Android

1. Depuis services/users, démarrer le serveur selon le README. Vérifier http://localhost:8081/health.
2. Ouvrir un émulateur Android avec un client Expo compatible SDK 54.
3. Dans PowerShell, lancer les commandes suivantes depuis la racine du dépôt.

```powershell
cd mobile
npm.cmd ci
$env:EXPO_PUBLIC_DEMO="1"
npm.cmd start
```

Appuyer sur la touche A dans le terminal Expo. Par défaut, Android utilise http://10.0.2.2:8081. Pour un téléphone physique, définir EXPO_PUBLIC_API_URL avec une URL HTTPS joignable depuis le téléphone avant le démarrage. Le serveur Docker local est limité à l’ordinateur. Ne placer aucun secret dans une variable EXPO_PUBLIC.

## Parcours à vérifier

- Invité → SOS → Lancer le guidage → Oui → Clôturer → Bilan. Le mode démo simule uniquement la question. Le serveur enregistre réellement la réponse.
- Créer un compte, terminer une session, consulter l’historique, se déconnecter via Mon profil, puis se reconnecter et vérifier le bilan. Un invité ne dispose pas d’historique.
- Essayer le GPS avec puis sans autorisation. La position reste à l’écran, hors de la base et des appels IA. Le serveur accepte aussi des coordonnées facultatives pour les tests Postman.
- Tester une coupure réseau après un envoi. Le bouton de reprise réutilise operationId tant que l’écran est ouvert. La fermeture forcée de l’app perd la session active. Le JWT du compte est dans SecureStore et expire après deux heures. Le jeton invité reste en mémoire.

## Intégration avec Nada et Salma

Désactiver la démo avec $env:EXPO_PUBLIC_DEMO="0" et définir EXPO_PUBLIC_API_URL vers la passerelle. Redémarrer Expo. Le contrat proposé dans services/api.ts attend les routes /api/* et les deux routes suivantes avec le jeton Bearer de la session.

| Route POST | Champs JSON |
|---|---|
| /ai/message | sessionId, message, langue |
| /ai/next-step | sessionId, stepId, answer, operationId |

La réponse Step contient sessionId, scenario, stepId, done, question et éventuellement consigne. Toute question ou consigne doit être associée à protocolId et version. Le serveur IA doit vérifier les droits, dédupliquer les opérations et fournir uniquement du contenu de fiches validées. Le client seul ne peut garantir la provenance du texte. Le scénario final est transmis à Users lors de la clôture.

Le service IA et la passerelle n’étaient pas implémentés sur les branches inspectées. Sans démo, leurs routes sont nécessaires pour le guidage. Le compte, les sessions, le bilan et l’historique fonctionnent directement avec Users.

Contrôles locaux avec npm.cmd run check et npx.cmd expo export --platform android. Un export JavaScript ne produit pas un APK.

## Sprint 4
La même interface peut être exportée avec `npm run build:web` puis servie par le
gateway Docker (port 8080). Le JWT est conservé en mémoire sur le web, SecureStore
sur mobile. EXPO_PUBLIC_API_URL pointe vers le gateway (8080) en mode natif.
Lancer le compose à la racine avant de tester. Ne pas envoyer de données médicales réelles.
