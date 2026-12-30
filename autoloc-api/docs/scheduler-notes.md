# Atelier 8 - Tâches planifiées

`@EnableScheduling` est posé sur `AutolocApiApplication`. Les horaires sont dans `application.properties`.

| Service | Cron | Rôle |
|---|---|---|
| ContratSchedulerService.identifierContratsArrivantAEcheance | `0 0 7 * * MON-FRI` | Écrit dans les logs les contrats arrivant à échéance sous 48 heures |
| VehiculeSchedulerService.terminerLocations | `0 0 1 * * *` | Passe les réservations finies à TERMINEE et leurs véhicules à DISPONIBLE |

- Un contrat n'a pas de date de fin : son échéance est la `dateFin` de sa réservation. Les dates n'ont pas d'heure, donc 48 heures = d'aujourd'hui à dans 2 jours inclus.
- Seuls les contrats valides dont la réservation est CONFIRMEE sont signalés.
- Une location est finie quand `dateFin` est passée. Seules les réservations CONFIRMEE sont clôturées, y compris celles des jours précédents si l'application était arrêtée.
- Un véhicule en MAINTENANCE, ou déjà reloué aujourd'hui, garde son statut.
- L'application doit être en marche à l'heure prévue pour que la tâche s'exécute.
