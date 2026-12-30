package tn.esprit.autoloc.web.dto;

import java.time.LocalDateTime;

public record ErreurReponse(int statut, String message, LocalDateTime horodatage) {
}
