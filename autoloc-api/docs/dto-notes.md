# Atelier 6 - DTO, validation et gestion des erreurs

## A. DTO et mappers
- `web.dto` : un `...RequestDTO` (données reçues) et un `...ResponseDTO` (données renvoyées) par entité, sous forme de records. Exceptions, d'après les signatures de l'Atelier 7 : `VehiculeDTO` et `ContratDTO`.
- `mapper` : un mapper par entité (`toEntity`, `update`, `toResponse`).
- Les services reçoivent et renvoient des DTO. Les entités JPA ne sortent plus de la couche service.
- Les liens sont envoyés par identifiant (`"idAgence": 1`) et renvoyés à plat (`idAgence`, `nomAgence`), sans objet imbriqué complet.
- Les annotations Jackson des entités (@JsonIgnore, @JsonManagedReference, @JsonBackReference) ont été retirées : elles ne servent plus.

## B. Validation
Dépendance : `spring-boot-starter-validation`. Les contraintes sont posées sur les `...RequestDTO` et déclenchées par `@Valid` dans les contrôleurs.

| Contrainte | Exemple |
|---|---|
| @NotBlank, @Size | nom, adresse, immatriculation |
| @NotNull | dates, énumérations, idClient |
| @Email | email du client |
| @Pattern | téléphone |
| @Positive, @PositiveOrZero, @Digits | montant d'un paiement, tarif journalier |
| @PastOrPresent | date d'inscription |
| @Valid sur une liste | paiements d'un contrat |

La cohérence entre deux dates et l'existence des éléments liés sont vérifiées dans les services.

## C. Gestion centralisée des erreurs
`GlobalExceptionHandler` (@RestControllerAdvice) renvoie toujours un `ErreurReponse` : statut, message, horodatage et, si besoin, `erreurs` (détail par champ).

| Cas | Code |
|---|---|
| Contrainte non respectée, JSON incorrect, champ inconnu, paramètre invalide, règle métier | 400 |
| Ressource, élément lié ou route introuvable | 404 |
| Méthode non autorisée | 405 |
| Valeur déjà utilisée ou élément encore lié | 409 |
| Erreur inattendue (détail dans les logs seulement) | 500 |

## D. Choix à connaître
- Un PUT sur un contrat ne modifie pas ses paiements.
- Un PUT sur un véhicule sans `idsEquipements` conserve ses équipements ; une liste vide les retire.
