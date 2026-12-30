package tn.esprit.autoloc.web.controller;

import com.fasterxml.jackson.databind.JsonMappingException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tn.esprit.autoloc.exception.AffectationImpossibleException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.web.dto.ErreurReponse;

/** Gestion centralisée des erreurs : tous les contrôleurs renvoient le même format JSON. */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Contraintes de validation des DTO non respectées (@Valid). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurReponse> validation(MethodArgumentNotValidException e) {
        Map<String, String> erreurs = new TreeMap<>();
        for (FieldError erreur : e.getBindingResult().getFieldErrors()) {
            erreurs.merge(erreur.getField(), String.valueOf(erreur.getDefaultMessage()), (a, b) -> a + " ; " + b);
        }
        return reponse(HttpStatus.BAD_REQUEST, "Données invalides", erreurs);
    }

    /** JSON mal formé, champ inconnu, date ou énumération incorrecte. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErreurReponse> jsonIllisible(HttpMessageNotReadableException e) {
        if (e.getCause() instanceof JsonMappingException cause && !cause.getPath().isEmpty()) {
            String champ = cause.getPath().stream()
                    .map(r -> r.getFieldName() == null ? "[" + r.getIndex() + "]" : r.getFieldName())
                    .collect(Collectors.joining("."));
            return reponse(HttpStatus.BAD_REQUEST, "Corps JSON incorrect",
                    Map.of(champ, "Champ inconnu ou valeur incorrecte"));
        }
        return reponse(HttpStatus.BAD_REQUEST, "Corps JSON absent ou mal formé", Map.of());
    }

    /** Paramètre d'URL du mauvais type, par exemple /agences/abc. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErreurReponse> parametreInvalide(MethodArgumentTypeMismatchException e) {
        return reponse(HttpStatus.BAD_REQUEST, "Paramètre invalide", Map.of(e.getName(), "Valeur incorrecte"));
    }

    /** Règle métier refusée par un service. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErreurReponse> regleMetier(IllegalArgumentException e) {
        return reponse(HttpStatus.BAD_REQUEST, e.getMessage(), Map.of());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErreurReponse> introuvable(ResourceNotFoundException e) {
        return reponse(HttpStatus.NOT_FOUND, e.getMessage(), Map.of());
    }

    /** Critère ambigu ou élément déjà associé. */
    @ExceptionHandler(AffectationImpossibleException.class)
    public ResponseEntity<ErreurReponse> affectationImpossible(AffectationImpossibleException e) {
        return reponse(HttpStatus.CONFLICT, e.getMessage(), Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurReponse> conflit(DataIntegrityViolationException e) {
        return reponse(HttpStatus.CONFLICT,
                "Opération refusée : valeur déjà utilisée ou élément encore lié à d'autres données", Map.of());
    }

    /** Autres erreurs : statut prévu par Spring (404, 405, 415...), sinon 500 sans détail technique. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErreurReponse> autre(Exception e) {
        if (e instanceof ErrorResponse erreur) {
            return reponse(erreur.getStatusCode(), "Requête refusée", Map.of());
        }
        log.error("Erreur inattendue", e);
        return reponse(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", Map.of());
    }

    private ResponseEntity<ErreurReponse> reponse(HttpStatusCode statut, String message, Map<String, String> erreurs) {
        return ResponseEntity.status(statut)
                .body(new ErreurReponse(statut.value(), message, LocalDateTime.now(ZoneId.systemDefault()), erreurs));
    }
}
