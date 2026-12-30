# Atelier 7 - Services d'affectation

| Service | Endpoint |
|---|---|
| IReservationService.affecterReservationAClient | PUT /api/reservations/{idReservation}/client?nom=&prenom= |
| IVehiculeService.affecterVehiculeAEquipement | PUT /api/vehicules/{idVehicule}/equipements/{idEquipement} |
| IVehiculeService.affecterMaintenanceAvehicule | PUT /api/vehicules/affecter-maintenance?description=&immatriculation= |
| IContratService.affecterContratAReservation | PUT /api/contrats/affecter-reservation?dateSignature=&dateDebut=&dateFin= |
| IReservationService.creerReservationEtContratAssocie | POST /api/reservations/avec-contrat |

- Les services renvoient des DTO. Les contrôleurs appellent seulement le service, sans logique métier.
- Le lien est posé du côté propriétaire de l'association (Reservation.client, Reservation.contrat, Maintenance.vehicule, Vehicule.equipements).
- Un nom, une description ou une date n'est pas unique : aucun résultat donne 404, plusieurs résultats donnent 409 (AffectationImpossibleException).
- Un contrat ou une réservation déjà associé n'est pas remplacé : 409.
- La création de la réservation et du contrat se fait dans une seule transaction : si l'une échoue, rien n'est enregistré.
