package tn.esprit.autoloc.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ContratRequestDTO(

        @NotNull(message = "La date de signature est obligatoire")
        LocalDate dateSignature,

        @NotNull(message = "Le montant total est obligatoire")
        @PositiveOrZero(message = "Le montant total doit être positif ou nul")
        @Digits(integer = 8, fraction = 2, message = "Le montant total doit avoir au plus 8 chiffres et 2 décimales")
        BigDecimal montantTotal,

        @NotNull(message = "L'indicateur de validité est obligatoire")
        Boolean valide,

        List<@Valid @NotNull(message = "Un paiement ne peut pas être vide") PaiementRequestDTO> paiements
) {
}
