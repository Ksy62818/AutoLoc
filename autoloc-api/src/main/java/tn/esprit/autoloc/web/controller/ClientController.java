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
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.web.dto.ErreurReponse;

@Tag(name = "Clients", description = "Gestion des clients")
@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {

    private final IClientService clientService;

    @Operation(summary = "Lister les clients")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Liste renvoyée (éventuellement vide)")
    })
    @GetMapping
    public List<Client> findAll() {
        return clientService.findAll();
    }

    @Operation(summary = "Consulter un client")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Client trouvé"),
        @ApiResponse(responseCode = "404", description = "Client introuvable",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    @GetMapping("/{id}")
    public Client findById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        return clientService.findById(id);
    }

    @Operation(summary = "Créer un client")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Client créé"),
        @ApiResponse(responseCode = "400", description = "Nom ou e-mail vide, ou identifiant fourni",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "409", description = "Valeur déjà utilisée, donnée obligatoire absente ou élément lié inexistant",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
            content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
                    {
                      "nom": "Ben Ali",
                      "prenom": "Sami",
                      "email": "sami@example.com",
                      "telephone": "20000000",
                      "numPermis": "P-1001",
                      "dateInscription": "2026-11-02"
                    }
                    """)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Client create(@RequestBody Client client) {
        return clientService.create(client);
    }

    @Operation(summary = "Modifier un client")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Client modifié"),
        @ApiResponse(responseCode = "400", description = "Nom ou e-mail vide",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "404", description = "Client introuvable",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "409", description = "Valeur déjà utilisée, donnée obligatoire absente ou élément lié inexistant",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
            content = @Content(mediaType = "application/json", examples = @ExampleObject(value = """
                    {
                      "nom": "Ben Ali",
                      "prenom": "Sami",
                      "email": "sami@example.com",
                      "telephone": "20000000",
                      "numPermis": "P-1001",
                      "dateInscription": "2026-11-02"
                    }
                    """)))
    @PutMapping("/{id}")
    public Client update(@Parameter(description = "Identifiant") @PathVariable Long id, @RequestBody Client client) {
        return clientService.update(id, client);
    }

    @Operation(summary = "Supprimer un client")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Client supprimé"),
        @ApiResponse(responseCode = "404", description = "Client introuvable",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "409", description = "Client encore lié à des réservations",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        clientService.deleteById(id);
    }
}
