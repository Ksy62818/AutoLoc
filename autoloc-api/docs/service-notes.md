# Atelier 4 - Couche Service

## A. Modes d'injection
| Critère | Constructeur | Attribut |
|---|---|---|
| Champ final | Oui | Non |
| Dépendance visible | Oui | Non |
| new hors conteneur | Dépendance fournie | Dépendance null |
| SonarQube | Non signalé | S6813 (à vérifier) |

## B. Services
| Service | Dépendance | Mode | Justification |
|---|---|---|---|
| AgenceServiceImpl | IAgenceRepository | Constructeur | Dépendance obligatoire, champ final |
| EmployeServiceImpl | IEmployeRepository | Constructeur | Dépendance obligatoire, champ final |
| VehiculeServiceImpl | IVehiculeRepository | Constructeur | Dépendance obligatoire, champ final |
| EquipementServiceImpl | IEquipementRepository | Constructeur | Dépendance obligatoire, champ final |
| ClientServiceImpl | IClientRepository | Constructeur | Dépendance obligatoire, champ final |
| ReservationServiceImpl | IReservationRepository | Constructeur | Dépendance obligatoire, champ final |
| ContratServiceImpl | IContratRepository | Constructeur | Dépendance obligatoire, champ final |
| MaintenanceServiceImpl | IMaintenanceRepository | Constructeur | Dépendance obligatoire, champ final |
| PaiementServiceImpl | IPaiementRepository | Constructeur | Dépendance obligatoire, champ final |

## C. Messages d'erreur
1. Bean IContratService introuvable (NoSuchBeanDefinitionException) : @Service oublié ou classe hors du package tn.esprit.autoloc.
2. Deux beans (NoUniqueBeanDefinitionException) : @Primary sur la classe choisie, ou @Qualifier("smsNotificateur") sur le paramètre du constructeur.
3. Cycle : chaque constructeur exige l'autre bean déjà créé. Extraire la logique commune dans un troisième service.

## D. Anomalies SonarQube for IDE
Les trois anomalies ont été provoquées dans ContratServiceImpl pendant les expériences des étapes 2 et 4. Le code restauré du package service et du package exception n'en signale aucune.

| Règle | Où | Explication | Correction |
|---|---|---|---|
| java:S6813 | Champ contratRepository annoté @Autowired (étape 2) | L'injection par attribut cache la dépendance et empêche le champ final | Retour à l'injection par constructeur (@RequiredArgsConstructor, champ final) |
| java:S112 | findById avec throw new RuntimeException(...) (étape 4) | Une exception générique ne permet pas de distinguer une absence d'une autre erreur | Retour à ResourceNotFoundException |
| java:S1128 | Import de ResourceNotFoundException (étape 4) | L'import ne sert plus une fois l'exception remplacée | L'import est de nouveau utilisé après restauration du code |

Remarque : S112 est signalée sur une instruction throw, mais pas sur orElseThrow(() -> new RuntimeException(...)).

## E. Questions
1. Il n'y a pas de new dans notre code : le conteneur Spring instancie le service au démarrage.
2. Le contrôleur dépend de l'abstraction : on peut changer l'implémentation sans le modifier.
3. Le singleton est partagé entre les requêtes : un attribut « contratCourant » pourrait être écrasé par un autre utilisateur.
4. Pour ne pas écraser les champs et associations absents de l'objet reçu (ex. les paiements).
5. @Component se place sur une classe détectée par le scan ; @Bean sur une méthode de configuration. @Primary désigne le candidat par défaut ; @Qualifier choisit un bean précis. Les paiements sont créés, modifiés et supprimés via le Contrat.
