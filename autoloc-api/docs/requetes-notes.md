# Atelier 9 - Requêtes keyword et JPQL

| Type | Besoin | Méthode du repository | Endpoint (GET, sous /api) |
|---|---|---|---|
| Keyword | Contrats d'un client | IContratRepository.findByReservationClientNomAndReservationClientPrenom | /contrats/par-client?nom=&prenom= |
| Keyword | Réservations d'un client pour un véhicule | IReservationRepository.findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc | /reservations/recherche?idClient=&idVehicule=&du=&au= |
| Keyword | Agences ayant un contrat supérieur à un montant | IAgenceRepository.findDistinctByVehiculesReservationsContratMontantTotalGreaterThan | /agences/par-montant-contrat?montant= |
| JPQL | Véhicules disponibles | IVehiculeRepository.findDisponibles | /vehicules/disponibles?ville=&categorie=&dateDebut=&dateFin= |
| JPQL | Chiffre d'affaires par agence | IAgenceRepository.calculerChiffreAffairesParAgence | /agences/chiffre-affaires |
| JPQL | Contrats à échéance sous N heures | IContratRepository.findContratsArrivantAEcheance | /contrats/a-echeance?heures= |
| JPQL | Top 5 des clients | IClientRepository.findTopClients | /clients/top-reservations |

- Une agence est reliée à un contrat par ses véhicules et leurs réservations.
- Chevauchement : la réservation commence avant la fin de la période et finit après son début (bornes incluses). Seules les réservations EN_ATTENTE et CONFIRMEE bloquent un véhicule.
- Un véhicule disponible a aussi le statut DISPONIBLE au moment de la recherche.
- Le chiffre d'affaires additionne tous les contrats. Une agence sans contrat apparaît avec 0.
- L'échéance d'un contrat est la dateFin de sa réservation. Les dates n'ont pas d'heure : la limite est le jour atteint dans N heures.
