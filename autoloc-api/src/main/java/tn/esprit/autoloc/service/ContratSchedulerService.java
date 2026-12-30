package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.repository.IContratRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContratSchedulerService {

    private static final int DELAI_JOURS = 2;

    private final IContratRepository contratRepository;

    /** Du lundi au vendredi à 7h : signale les contrats dont la location se termine sous 48 heures. */
    @Scheduled(cron = "${autoloc.cron.echeance-contrats:0 0 7 * * MON-FRI}")
    @Transactional(readOnly = true)
    public void identifierContratsArrivantAEcheance() {
        LocalDate aujourdhui = LocalDate.now(ZoneId.systemDefault());
        List<Contrat> contrats = contratRepository.findByValideTrueAndReservationStatutAndReservationDateFinBetween(
                StatutReservation.CONFIRMEE, aujourdhui, aujourdhui.plusDays(DELAI_JOURS));
        log.info("Contrats arrivant à échéance sous 48 heures : {}", contrats.size());
        for (Contrat contrat : contrats) {
            log.info("Contrat {} : échéance le {} (réservation {})", contrat.getIdContrat(),
                    contrat.getReservation().getDateFin(), contrat.getReservation().getIdReservation());
        }
    }
}
