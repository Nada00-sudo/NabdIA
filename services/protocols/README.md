# Protocol Management (Salma)

Spring Boot 3.5 / Java 17+ / PostgreSQL. Le démarrage intégré est documenté à la racine.
Port 8082, base séparée. Pour le service seul, configurer DB_URL, DB_USER, DB_PASSWORD,
NABDIA_PROTOCOL_ADMIN_KEY, NABDIA_DEMO_MODE puis lancer `./mvnw spring-boot:run`.
En test, `./mvnw test` utilise H2.
API et contrat : ../../docs/architecture.md.
Les six fiches TEST sont fictives ; elles ne sont pas des protocoles médicaux et ne
peuvent pas être promues à VALIDATED. Ne pas activer un usage clinique sans revue indépendante.
