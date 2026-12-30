package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ContratRequestDTO;
import tn.esprit.autoloc.web.dto.ErreurReponse;

@Tag(name = "Contrats", description = "Gestion des contrats de location")
@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
public class ContratController {

    private final IContratService contratService;

    @Operation(summary = "Lister les contrats")
    @ApiResponse(responseCode = "200", description = "Liste renvoyée (éventuellement vide)")
    @GetMapping
    public List<ContratDTO> findAll() {
        return contratService.findAll();
    }

    @Operation(summary = "Consulter un contrat")
    @ApiResponse(responseCode = "200", description = "Contrat trouvé")
    @ApiResponse(responseCode = "404", description = "Contrat introuvable",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @GetMapping("/{id}")
    public ContratDTO findById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        return contratService.findById(id);
    }

    @Operation(summary = "Créer un contrat")
    @ApiResponse(responseCode = "201", description = "Contrat créé")
    @ApiResponse(responseCode = "400", description = "Données invalides (détail par champ)",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
            content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
                    {
                      "dateSignature": "2026-11-02",
                      "montantTotal": 480,
                      "valide": true,
                      "paiements": [
                        {
                          "montant": 150,
                          "datePaiement": "2026-11-02",
                          "modePaiement": "CARTE"
                        },
                        {
                          "montant": 330,
                          "datePaiement": "2026-11-06",
                          "modePaiement": "VIREMENT"
                        }
                      ]
                    }
                    """)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDTO create(@Valid @RequestBody ContratRequestDTO request) {
        return contratService.create(request);
    }

    @Operation(summary = "Modifier un contrat")
    @ApiResponse(responseCode = "200", description = "Contrat modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides (détail par champ)",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @ApiResponse(responseCode = "404", description = "Contrat introuvable",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
            content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
                    {
                      "dateSignature": "2026-11-02",
                      "montantTotal": 520,
                      "valide": true
                    }
                    """)))
    @PutMapping("/{id}")
    public ContratDTO update(@Parameter(description = "Identifiant") @PathVariable Long id, @Valid @RequestBody ContratRequestDTO request) {
        return contratService.update(id, request);
    }

    @Operation(summary = "Affecter un contrat à une réservation")
    @ApiResponse(responseCode = "200", description = "Contrat affecté")
    @ApiResponse(responseCode = "404", description = "Contrat ou réservation introuvable",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @ApiResponse(responseCode = "409", description = "Critère ambigu, ou contrat ou réservation déjà associé",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @PutMapping("/affecter-reservation")
    public ContratDTO affecterContratAReservation(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }

    @Operation(summary = "Supprimer un contrat")
    @ApiResponse(responseCode = "204", description = "Contrat supprimé, ainsi que ses paiements")
    @ApiResponse(responseCode = "404", description = "Contrat introuvable",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        contratService.deleteById(id);
    }

    @Operation(summary = "Lister les contrats d'un client")
    @ApiResponse(responseCode = "200", description = "Liste renvoyée (éventuellement vide)")
    @ApiResponse(responseCode = "400", description = "Paramètre absent",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @GetMapping("/par-client")
    public List<ContratDTO> findByClient(@RequestParam String nom, @RequestParam String prenom) {
        return contratService.findByClient(nom, prenom);
    }

    @Operation(summary = "Lister les contrats arrivant à échéance sous N heures")
    @ApiResponse(responseCode = "200", description = "Liste renvoyée (éventuellement vide)")
    @ApiResponse(responseCode = "400", description = "Nombre d'heures absent ou négatif",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @GetMapping("/a-echeance")
    public List<ContratDTO> findArrivantAEcheance(@RequestParam int heures) {
        return contratService.findArrivantAEcheance(heures);
    }
}
