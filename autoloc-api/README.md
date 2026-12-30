# AutoLoc API

Atelier 1 (Séance 2) – ASI 26-27 : projet Spring Boot + Maven, connexion MySQL, 9 entités JPA (sans associations).

## Lancer
1. Démarrer MySQL (la base `autoloc_db` est créée automatiquement).
2. Définir le mot de passe : `export DB_PASSWORD=...` (Windows : `setx DB_PASSWORD ...`).
3. `mvn spring-boot:run` ou lancer `AutolocApiApplication` dans IntelliJ.

Les 9 tables (vehicule, agence, client, employe, equipement, reservation, contrat, paiement, maintenance) sont générées par Hibernate (`ddl-auto=update`).

## API REST (Atelier 5)
- API : http://localhost:8090/api (ex. `/api/agences`)
- Swagger UI : http://localhost:8090/api/swagger-ui.html
- Description OpenAPI : http://localhost:8090/api/v3/api-docs
- Postman : importer les deux fichiers du dossier `postman/`, puis choisir l'environnement « AutoLoc - local ».
- Notes : `docs/api-notes.md`, `docs/dto-notes.md` (Atelier 6), `docs/affectation-notes.md` (Atelier 7), `docs/scheduler-notes.md` (Atelier 8), `docs/requetes-notes.md` (Atelier 9), `docs/aop-notes.md` (Atelier 10)
