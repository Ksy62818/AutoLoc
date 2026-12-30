package tn.esprit.autoloc.config;

import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** TP 02 : mesure du temps d'exécution des méthodes de la couche service. */
@Slf4j
@Aspect
@Component
@Order(1)
public class PerformanceAspect {

    private static final long SEUIL_MS = 1000;

    @Around("execution(* tn.esprit.autoloc.service.*.*(..))")
    public Object mesurerTemps(ProceedingJoinPoint joinPoint) throws Throwable {
        long debut = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long duree = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - debut);
            String methode = joinPoint.getSignature().getName();
            log.info("[@Around] Méthode {} exécutée en {} ms", methode, duree);
            if (duree > SEUIL_MS) {
                log.warn("[@Around] Méthode {} trop lente : {} ms (seuil : {} ms)", methode, duree, SEUIL_MS);
            }
        }
    }
}
