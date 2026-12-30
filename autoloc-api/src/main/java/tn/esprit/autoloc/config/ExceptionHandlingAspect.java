package tn.esprit.autoloc.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** TP 03 : journalisation centralisée des exceptions de la couche service. */
@Slf4j
@Aspect
@Component
@Order(3)
public class ExceptionHandlingAspect {

    @AfterThrowing(pointcut = "execution(* tn.esprit.autoloc.service.*.*(..))", throwing = "exception")
    public void apresException(JoinPoint joinPoint, Exception exception) {
        log.error("[@AfterThrowing] Exception dans la méthode {} : {} - {}", joinPoint.getSignature().getName(),
                exception.getClass().getSimpleName(), exception.getMessage());
    }
}
