package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.math.BigDecimal;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.dto.AgenceRequestDTO;
import tn.esprit.autoloc.web.dto.AgenceResponseDTO;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;
import tn.esprit.autoloc.web.dto.ErreurReponse;

@Tag(name = "Agences", description = "Gestion des agences de location")
@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
public class AgenceController {

    private final IAgenceService agenceService;

    @Operation(summary = "Lister les agences")
    @ApiResponse(responseCode = "200", description = "Liste renvoyée (éventuellement vide)")
    @GetMapping
    public List<AgenceResponseDTO> findAll() {
        return agenceService.findAll();
    }

    @Operation(summary = "Consulter une agence")
    @ApiResponse(responseCode = "200", description = "Agence trouvée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @GetMapping("/{id}")
    public AgenceResponseDTO findById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        return agenceService.findById(id);
    }

    @Operation(summary = "Créer une agence")
    @ApiResponse(responseCode = "201", description = "Agence créée")
    @ApiResponse(responseCode = "400", description = "Données invalides (détail par champ)",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
            content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
                    {
                      "nom": "AutoLoc Tunis",
                      "ville": "Tunis",
                      "adresse": "12 avenue Habib Bourguiba",
                      "telephone": "71000000"
                    }
                    """)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgenceResponseDTO create(@Valid @RequestBody AgenceRequestDTO request) {
        return agenceService.create(request);
    }

    @Operation(summary = "Modifier une agence")
    @ApiResponse(responseCode = "200", description = "Agence modifiée")
    @ApiResponse(responseCode = "400", description = "Données invalides (détail par champ)",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @ApiResponse(responseCode = "404", description = "Agence introuvable",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
            content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
                    {
                      "nom": "AutoLoc Tunis",
                      "ville": "Tunis",
                      "adresse": "12 avenue Habib Bourguiba",
                      "telephone": "71000000"
                    }
                    """)))
    @PutMapping("/{id}")
    public AgenceResponseDTO update(@Parameter(description = "Identifiant") @PathVariable Long id, @Valid @RequestBody AgenceRequestDTO request) {
        return agenceService.update(id, request);
    }

    @Operation(summary = "Supprimer une agence")
    @ApiResponse(responseCode = "204", description = "Agence supprimée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @ApiResponse(responseCode = "409", description = "Agence encore liée à des employés ou des véhicules",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        agenceService.deleteById(id);
    }

    @Operation(summary = "Lister les agences ayant un contrat supérieur à un montant")
    @ApiResponse(responseCode = "200", description = "Liste renvoyée (éventuellement vide)")
    @ApiResponse(responseCode = "400", description = "Montant absent ou incorrect",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @GetMapping("/par-montant-contrat")
    public List<AgenceResponseDTO> findAyantContratSuperieurA(@RequestParam BigDecimal montant) {
        return agenceService.findAyantContratSuperieurA(montant);
    }

    @Operation(summary = "Calculer le chiffre d'affaires par agence")
    @ApiResponse(responseCode = "200", description = "Liste renvoyée (éventuellement vide)")
    @GetMapping("/chiffre-affaires")
    public List<ChiffreAffairesAgenceDTO> calculerChiffreAffaires() {
        return agenceService.calculerChiffreAffaires();
    }
}
