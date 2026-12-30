# Atelier 10 - Spring AOP

`@EnableAspectJAutoProxy` est posé sur `AutolocApiApplication`. `aspectjweaver` est déjà fourni par `spring-boot-starter-data-jpa`.

Pointcut : `execution(* tn.esprit.autoloc.service.*.*(..))`, soit toutes les méthodes du package service.

| Classe (package config) | Advice | Log |
|---|---|---|
| LoggingAspect | @Before | Nom de la méthode et valeurs des paramètres |
| LoggingAspect | @AfterReturning | Valeur de retour (nombre d'éléments pour une liste) |
| LoggingAspect | @After | Fin de la méthode, dans tous les cas |
| PerformanceAspect | @Around | Temps d'exécution, alerte au-delà de 1000 ms |
| ExceptionHandlingAspect | @AfterThrowing | Méthode et exception déclenchée |

- `@AfterThrowing` n'arrête pas l'exception : `GlobalExceptionHandler` construit toujours la réponse HTTP.
- `@Around` appelle `proceed()` et retourne le résultat de la méthode.
- Limite des proxies : un appel interne ou une méthode privée n'est pas intercepté.
- Les valeurs des paramètres sont écrites comme demandé dans le TP. En production, il faudrait masquer les données personnelles (e-mail, permis).
