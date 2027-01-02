# Interface navigateur
Le frontend React Native/Expo de Douae est partagé entre mobile et navigateur.
Le build statique est produit par `cd mobile && npm run build:web` et servi sur
`http://localhost:8080` par le gateway. Pas de second frontend à maintenir.
