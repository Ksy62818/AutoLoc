# AutoLoc API

Atelier 1 (Séance 2) – ASI 26-27 : projet Spring Boot + Maven, connexion MySQL, 9 entités JPA (sans associations).

## Lancer
1. Démarrer MySQL (la base `autoloc_db` est créée automatiquement).
2. Définir le mot de passe : `export DB_PASSWORD=...` (Windows : `setx DB_PASSWORD ...`).
3. `mvn spring-boot:run` ou lancer `AutolocApiApplication` dans IntelliJ.

Les 9 tables (vehicule, agence, client, employe, equipement, reservation, contrat, paiement, maintenance) sont générées par Hibernate (`ddl-auto=update`).
