package tn.esprit.autoloc.config;

import java.util.Arrays;
import java.util.Collection;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** TP 01 : journalisation des méthodes de la couche service. */
@Slf4j
@Aspect
@Component
@Order(2)
public class LoggingAspect {

    private static final String METHODES_SERVICE = "execution(* tn.esprit.autoloc.service.*.*(..))";

    @Before(METHODES_SERVICE)
    public void avantMethode(JoinPoint joinPoint) {
        log.info("[@Before] Méthode {} appelée avec les paramètres {}",
                joinPoint.getSignature().getName(), Arrays.toString(joinPoint.getArgs()));
    }

    @AfterReturning(pointcut = METHODES_SERVICE, returning = "resultat")
    public void apresRetour(JoinPoint joinPoint, Object resultat) {
        Object affichage = resultat instanceof Collection<?> liste ? liste.size() + " élément(s)" : resultat;
        log.info("[@AfterReturning] Méthode {} réussie, résultat : {}", joinPoint.getSignature().getName(), affichage);
    }

    @After(METHODES_SERVICE)
    public void apresMethode(JoinPoint joinPoint) {
        log.info("[@After] Méthode {} terminée", joinPoint.getSignature().getName());
    }
}
