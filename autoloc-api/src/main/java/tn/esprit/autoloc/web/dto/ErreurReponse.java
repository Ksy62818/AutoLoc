package tn.esprit.autoloc.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ErreurReponse(int statut, String message, LocalDateTime horodatage, Map<String, String> erreurs) {
}
