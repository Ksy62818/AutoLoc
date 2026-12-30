# Atelier 5 - API REST, Postman et Swagger

## A. Endpoints
| Contrôleur | Verbe et route | Service appelé | Succès | Erreurs |
|---|---|---|---|---|
| AgenceController | GET /api/agences | IAgenceService.findAll | 200 | - |
| AgenceController | GET /api/agences/{id} | IAgenceService.findById | 200 | 404 |
| AgenceController | POST /api/agences | IAgenceService.create | 201 | 400, 409 |
| AgenceController | PUT /api/agences/{id} | IAgenceService.update | 200 | 400, 404, 409 |
| AgenceController | DELETE /api/agences/{id} | IAgenceService.deleteById | 204 | 404, 409 |
| ClientController | GET /api/clients | IClientService.findAll | 200 | - |
| ClientController | GET /api/clients/{id} | IClientService.findById | 200 | 404 |
| ClientController | POST /api/clients | IClientService.create | 201 | 400, 409 |
| ClientController | PUT /api/clients/{id} | IClientService.update | 200 | 400, 404, 409 |
| ClientController | DELETE /api/clients/{id} | IClientService.deleteById | 204 | 404, 409 |
| EmployeController | GET /api/employes | IEmployeService.findAll | 200 | - |
| EmployeController | GET /api/employes/{id} | IEmployeService.findById | 200 | 404 |
| EmployeController | POST /api/employes | IEmployeService.create | 201 | 400, 409 |
| EmployeController | PUT /api/employes/{id} | IEmployeService.update | 200 | 400, 404, 409 |
| EmployeController | DELETE /api/employes/{id} | IEmployeService.deleteById | 204 | 404 |
| VehiculeController | GET /api/vehicules | IVehiculeService.findAll | 200 | - |
| VehiculeController | GET /api/vehicules/{id} | IVehiculeService.findById | 200 | 404 |
| VehiculeController | POST /api/vehicules | IVehiculeService.create | 201 | 400, 409 |
| VehiculeController | PUT /api/vehicules/{id} | IVehiculeService.update | 200 | 400, 404, 409 |
| VehiculeController | DELETE /api/vehicules/{id} | IVehiculeService.deleteById | 204 | 404, 409 |
| EquipementController | GET /api/equipements | IEquipementService.findAll | 200 | - |
| EquipementController | GET /api/equipements/{id} | IEquipementService.findById | 200 | 404 |
| EquipementController | POST /api/equipements | IEquipementService.create | 201 | 400, 409 |
| EquipementController | PUT /api/equipements/{id} | IEquipementService.update | 200 | 400, 404, 409 |
| EquipementController | DELETE /api/equipements/{id} | IEquipementService.deleteById | 204 | 404, 409 |
| ReservationController | GET /api/reservations | IReservationService.findAll | 200 | - |
| ReservationController | GET /api/reservations/{id} | IReservationService.findById | 200 | 404 |
| ReservationController | POST /api/reservations | IReservationService.create | 201 | 400, 409 |
| ReservationController | PUT /api/reservations/{id} | IReservationService.update | 200 | 400, 404, 409 |
| ReservationController | DELETE /api/reservations/{id} | IReservationService.deleteById | 204 | 404 |
| ContratController | GET /api/contrats | IContratService.findAll | 200 | - |
| ContratController | GET /api/contrats/{id} | IContratService.findById | 200 | 404 |
| ContratController | POST /api/contrats | IContratService.create | 201 | 400, 409 |
| ContratController | PUT /api/contrats/{id} | IContratService.update | 200 | 400, 404, 409 |
| ContratController | DELETE /api/contrats/{id} | IContratService.deleteById | 204 | 404 |
| MaintenanceController | GET /api/maintenances | IMaintenanceService.findAll | 200 | - |
| MaintenanceController | GET /api/maintenances/{id} | IMaintenanceService.findById | 200 | 404 |
| MaintenanceController | POST /api/maintenances | IMaintenanceService.create | 201 | 400, 409 |
| MaintenanceController | PUT /api/maintenances/{id} | IMaintenanceService.update | 200 | 400, 404, 409 |
| MaintenanceController | DELETE /api/maintenances/{id} | IMaintenanceService.deleteById | 204 | 404 |
| PaiementController | GET /api/paiements | IPaiementService.findAll | 200 | - |
| PaiementController | GET /api/paiements/{id} | IPaiementService.findById | 200 | 404 |

409 : valeur unique déjà utilisée, donnée obligatoire absente ou élément encore lié à d'autres données.

## B. Annotations Jackson
État à l'Atelier 5. Ces annotations ont été retirées à l'Atelier 6, remplacées par les DTO (voir dto-notes.md).

| Association | Annotation | Justification |
|---|---|---|
| Contrat.paiements | @JsonManagedReference("contrat-paiements") | Composition : les paiements sont créés dans le JSON du contrat |
| Paiement.contrat | @JsonBackReference("contrat-paiements") | Coupe la boucle et rattache le paiement à son contrat à la lecture |
| Contrat.reservation | @JsonIgnore | Côté inverse, la réservation porte le lien |
| Agence.employes, Agence.vehicules | @JsonIgnore | Côté inverse, l'enfant désigne son agence par son identifiant |
| Client.reservations, Vehicule.reservations | @JsonIgnore | Côté inverse |
| Equipement.vehicules | @JsonIgnore | Côté inverse du ManyToMany |

@JsonIgnore ignore la propriété en lecture et en écriture. @JsonBackReference ne l'écrit pas non plus, mais Jackson la renseigne à la lecture à partir du parent qui contient l'enfant.

## C. Postman et Swagger
- **Postman** teste l'API : requêtes rejouables et vérifications automatiques. Exemple : le scénario de cascade crée un contrat avec deux paiements, le supprime, puis vérifie que le paiement renvoie 404.
- **Swagger UI** documente et explore l'API : la page est générée à partir du code. Exemple : le groupe « Paiements » n'affiche que des GET, car le contrôleur est en lecture seule.

## D. Anomalies SonarQube for IDE
Analyse du package web.controller :

| Règle | Où | Explication | Correction |
|---|---|---|---|
| java:S1710 | 42 méthodes des neuf contrôleurs | @ApiResponse est répétable : l'enveloppe @ApiResponses est inutile | Enveloppe supprimée, les @ApiResponse sont posées directement sur la méthode |
| java:S8688 | GlobalExceptionHandler, LocalDateTime.now() | Le fuseau horaire utilisé est implicite | LocalDateTime.now(ZoneId.systemDefault()) |
| java:S4684 | create et update de huit contrôleurs (16 signalements) | Une entité JPA reçue en @RequestBody laisse le client remplir des champs non prévus | Non corrigée ici : l'énoncé demande d'exposer les entités, corrigée à l'Atelier 6 avec les DTO |

## E. Questions
1. Le DispatcherServlet reçoit toutes les requêtes. Il retrouve la méthode grâce au HandlerMapping, qui associe verbe et URL aux méthodes annotées (@GetMapping, @PostMapping...).
2. Le contrôleur dépend d'une abstraction : l'implémentation peut changer sans le modifier. Passer par le repository contournerait les règles métier du service.
3. 201 signale qu'une ressource a été créée ; 204 signale un succès sans contenu à renvoyer. Une ressource absente est une erreur de la demande du client (404), pas une panne du serveur (500).
4. Les paiements sont créés et supprimés avec leur contrat. Un POST /api/paiements reçoit 405 Method Not Allowed.
5. Exposer les entités couple l'API à la base, révèle des champs internes et permet au client d'envoyer des champs non prévus. Les paiements se créent dans le JSON du contrat (composition), d'où @JsonManagedReference ; un véhicule se crée seul et désigne son agence, donc Agence.vehicules est ignorée.
