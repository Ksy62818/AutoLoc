package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.service.IMaintenanceService;
import tn.esprit.autoloc.web.dto.ErreurReponse;

@Tag(name = "Maintenances", description = "Suivi des maintenances des véhicules")
@RestController
@RequestMapping("/maintenances")
@RequiredArgsConstructor
public class MaintenanceController {

    private final IMaintenanceService maintenanceService;

    @Operation(summary = "Lister les maintenances")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Liste renvoyée (éventuellement vide)")
    })
    @GetMapping
    public List<Maintenance> findAll() {
        return maintenanceService.findAll();
    }

    @Operation(summary = "Consulter une maintenance")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Maintenance trouvée"),
        @ApiResponse(responseCode = "404", description = "Maintenance introuvable",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    @GetMapping("/{id}")
    public Maintenance findById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        return maintenanceService.findById(id);
    }

    @Operation(summary = "Créer une maintenance")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Maintenance créée"),
        @ApiResponse(responseCode = "400", description = "Date de début absente ou date de fin antérieure, ou identifiant fourni",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "409", description = "Valeur déjà utilisée, donnée obligatoire absente ou élément lié inexistant",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
            content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
                    {
                      "dateDebut": "2026-12-01",
                      "dateFin": "2026-12-03",
                      "description": "Vidange",
                      "vehicule": {
                        "idVehicule": 1
                      }
                    }
                    """)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Maintenance create(@RequestBody Maintenance maintenance) {
        return maintenanceService.create(maintenance);
    }

    @Operation(summary = "Modifier une maintenance")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Maintenance modifiée"),
        @ApiResponse(responseCode = "400", description = "Date de début absente ou date de fin antérieure",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "404", description = "Maintenance introuvable",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "409", description = "Valeur déjà utilisée, donnée obligatoire absente ou élément lié inexistant",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
            content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
                    {
                      "dateDebut": "2026-12-01",
                      "dateFin": "2026-12-03",
                      "description": "Vidange",
                      "vehicule": {
                        "idVehicule": 1
                      }
                    }
                    """)))
    @PutMapping("/{id}")
    public Maintenance update(@Parameter(description = "Identifiant") @PathVariable Long id, @RequestBody Maintenance maintenance) {
        return maintenanceService.update(id, maintenance);
    }

    @Operation(summary = "Supprimer une maintenance")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Maintenance supprimée"),
        @ApiResponse(responseCode = "404", description = "Maintenance introuvable",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        maintenanceService.deleteById(id);
    }
}
