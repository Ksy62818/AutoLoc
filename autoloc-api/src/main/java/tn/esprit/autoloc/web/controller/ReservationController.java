package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.web.dto.ErreurReponse;
import tn.esprit.autoloc.web.dto.ReservationRequest;
import tn.esprit.autoloc.web.dto.ReservationResponse;

@Tag(name = "Réservations", description = "Gestion des réservations")
@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final IReservationService reservationService;

    @Operation(summary = "Lister les réservations")
    @ApiResponse(responseCode = "200", description = "Liste renvoyée (éventuellement vide)")
    @GetMapping
    public List<ReservationResponse> findAll() {
        return reservationService.findAll();
    }

    @Operation(summary = "Consulter une réservation")
    @ApiResponse(responseCode = "200", description = "Réservation trouvée")
    @ApiResponse(responseCode = "404", description = "Réservation introuvable",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @GetMapping("/{id}")
    public ReservationResponse findById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        return reservationService.findById(id);
    }

    @Operation(summary = "Créer une réservation")
    @ApiResponse(responseCode = "201", description = "Réservation créée")
    @ApiResponse(responseCode = "400", description = "Données invalides (détail par champ)",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @ApiResponse(responseCode = "404", description = "Élément lié introuvable",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @ApiResponse(responseCode = "409", description = "Valeur déjà utilisée par un autre élément",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
            content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
                    {
                      "dateDebut": "2026-11-02",
                      "dateFin": "2026-11-06",
                      "statut": "CONFIRMEE",
                      "idClient": 1,
                      "idVehicule": 1
                    }
                    """)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse create(@Valid @RequestBody ReservationRequest request) {
        return reservationService.create(request);
    }

    @Operation(summary = "Modifier une réservation")
    @ApiResponse(responseCode = "200", description = "Réservation modifiée")
    @ApiResponse(responseCode = "400", description = "Données invalides (détail par champ)",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @ApiResponse(responseCode = "404", description = "Réservation introuvable, ou élément lié introuvable",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @ApiResponse(responseCode = "409", description = "Valeur déjà utilisée par un autre élément",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
            content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
                    {
                      "dateDebut": "2026-11-02",
                      "dateFin": "2026-11-06",
                      "statut": "CONFIRMEE",
                      "idClient": 1,
                      "idVehicule": 1
                    }
                    """)))
    @PutMapping("/{id}")
    public ReservationResponse update(@Parameter(description = "Identifiant") @PathVariable Long id, @Valid @RequestBody ReservationRequest request) {
        return reservationService.update(id, request);
    }

    @Operation(summary = "Supprimer une réservation")
    @ApiResponse(responseCode = "204", description = "Réservation supprimée")
    @ApiResponse(responseCode = "404", description = "Réservation introuvable",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        reservationService.deleteById(id);
    }
}
