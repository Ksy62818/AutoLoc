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
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.ErreurReponse;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.dto.VehiculeRequestDTO;

@Tag(name = "Véhicules", description = "Gestion du parc de véhicules")
@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    @Operation(summary = "Lister les véhicules")
    @ApiResponse(responseCode = "200", description = "Liste renvoyée (éventuellement vide)")
    @GetMapping
    public List<VehiculeDTO> findAll() {
        return vehiculeService.findAll();
    }

    @Operation(summary = "Consulter un véhicule")
    @ApiResponse(responseCode = "200", description = "Véhicule trouvé")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @GetMapping("/{id}")
    public VehiculeDTO findById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        return vehiculeService.findById(id);
    }

    @Operation(summary = "Créer un véhicule")
    @ApiResponse(responseCode = "201", description = "Véhicule créé")
    @ApiResponse(responseCode = "400", description = "Données invalides (détail par champ)",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @ApiResponse(responseCode = "404", description = "Élément lié introuvable",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @ApiResponse(responseCode = "409", description = "Valeur déjà utilisée par un autre élément",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
            content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
                    {
                      "immatriculation": "245 TU 1001",
                      "marque": "Peugeot",
                      "modele": "208",
                      "categorie": "CITADINE",
                      "tarifJournalier": 120,
                      "statut": "DISPONIBLE",
                      "idAgence": 1
                    }
                    """)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDTO create(@Valid @RequestBody VehiculeRequestDTO request) {
        return vehiculeService.create(request);
    }

    @Operation(summary = "Modifier un véhicule")
    @ApiResponse(responseCode = "200", description = "Véhicule modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides (détail par champ)",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable, ou élément lié introuvable",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @ApiResponse(responseCode = "409", description = "Valeur déjà utilisée par un autre élément",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
            content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
                    {
                      "immatriculation": "245 TU 1001",
                      "marque": "Peugeot",
                      "modele": "208",
                      "categorie": "CITADINE",
                      "tarifJournalier": 120,
                      "statut": "DISPONIBLE",
                      "idAgence": 1
                    }
                    """)))
    @PutMapping("/{id}")
    public VehiculeDTO update(@Parameter(description = "Identifiant") @PathVariable Long id, @Valid @RequestBody VehiculeRequestDTO request) {
        return vehiculeService.update(id, request);
    }

    @Operation(summary = "Affecter un équipement à un véhicule")
    @ApiResponse(responseCode = "200", description = "Équipement affecté")
    @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @ApiResponse(responseCode = "409", description = "Équipement déjà affecté à ce véhicule",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @PutMapping("/{idVehicule}/equipements/{idEquipement}")
    public VehiculeDTO affecterVehiculeAEquipement(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        return vehiculeService.affecterVehiculeAEquipement(idVehicule, idEquipement);
    }

    @Operation(summary = "Affecter une maintenance à un véhicule")
    @ApiResponse(responseCode = "200", description = "Maintenance affectée")
    @ApiResponse(responseCode = "404", description = "Véhicule ou maintenance introuvable",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @ApiResponse(responseCode = "409", description = "Plusieurs maintenances ont cette description",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @PutMapping("/affecter-maintenance")
    public VehiculeDTO affecterMaintenanceAvehicule(@RequestParam String description,
            @RequestParam String immatriculation) {
        return vehiculeService.affecterMaintenanceAvehicule(description, immatriculation);
    }

    @Operation(summary = "Supprimer un véhicule")
    @ApiResponse(responseCode = "204", description = "Véhicule supprimé")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @ApiResponse(responseCode = "409", description = "Véhicule encore lié à des réservations ou des maintenances",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        vehiculeService.deleteById(id);
    }

    @Operation(summary = "Lister les véhicules disponibles par ville, catégorie et période")
    @ApiResponse(responseCode = "200", description = "Liste renvoyée (éventuellement vide)")
    @ApiResponse(responseCode = "400", description = "Paramètre absent ou période incorrecte",
            content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    @GetMapping("/disponibles")
    public List<VehiculeDTO> findDisponibles(@RequestParam String ville, @RequestParam CategorieVehicule categorie,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return vehiculeService.findDisponibles(ville, categorie, dateDebut, dateFin);
    }
}
