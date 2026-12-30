package tn.esprit.autoloc.exception;

/** Affectation refusée : critère ambigu ou élément déjà associé. */
public class AffectationImpossibleException extends RuntimeException {

    public AffectationImpossibleException(String message) {
        super(message);
    }
}
