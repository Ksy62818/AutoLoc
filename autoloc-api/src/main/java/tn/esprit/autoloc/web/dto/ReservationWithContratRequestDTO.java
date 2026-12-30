package tn.esprit.autoloc.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record ReservationWithContratRequestDTO(

        @Valid
        @NotNull(message = "La réservation est obligatoire")
        ReservationRequestDTO reservation,

        @Valid
        @NotNull(message = "Le contrat est obligatoire")
        ContratRequestDTO contrat
) {
}
