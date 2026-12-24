# Couche Repository - Atelier 3

| Interface | Étend | Justification |
|---|---|---|
| IAgenceRepository | JpaRepository<Agence, Long> | CRUD complet, listes (List), tri, pagination et flush |
| IEmployeRepository | JpaRepository<Employe, Long> | CRUD complet, listes (List), tri, pagination et flush |
| IVehiculeRepository | JpaRepository<Vehicule, Long> | CRUD complet, listes (List), tri, pagination et flush |
| IEquipementRepository | JpaRepository<Equipement, Long> | CRUD complet, listes (List), tri, pagination et flush |
| IClientRepository | JpaRepository<Client, Long> | CRUD complet, listes (List), tri, pagination et flush |
| IReservationRepository | JpaRepository<Reservation, Long> | CRUD complet, listes (List), tri, pagination et flush |
| IContratRepository | JpaRepository<Contrat, Long> | CRUD complet, listes (List), tri, pagination et flush |
| IPaiementRepository | JpaRepository<Paiement, Long> | CRUD complet, listes (List), tri, pagination et flush |
| IMaintenanceRepository | JpaRepository<Maintenance, Long> | CRUD complet, listes (List), tri, pagination et flush |

## Services
Une interface et une classe d'implémentation par entité.
CRUD complet : Client et Vehicule.
