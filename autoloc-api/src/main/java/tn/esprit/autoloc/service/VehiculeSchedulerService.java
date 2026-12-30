package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;

    /** Chaque jour à 1h : clôture les locations finies et libère leurs véhicules. */
    @Scheduled(cron = "${autoloc.cron.fin-locations:0 0 1 * * *}")
    @Transactional
    public void terminerLocations() {
        LocalDate aujourdhui = LocalDate.now(ZoneId.systemDefault());
        List<Reservation> finies =
                reservationRepository.findByStatutAndDateFinBefore(StatutReservation.CONFIRMEE, aujourdhui);
        for (Reservation reservation : finies) {
            reservation.setStatut(StatutReservation.TERMINEE);
            log.info("Réservation {} terminée (fin le {})", reservation.getIdReservation(), reservation.getDateFin());
            libererVehicule(reservation.getVehicule(), aujourdhui);
        }
        log.info("Fin des locations : {} réservation(s) terminée(s)", finies.size());
    }

    private void libererVehicule(Vehicule vehicule, LocalDate aujourdhui) {
        // Un véhicule en maintenance, ou déjà reloué aujourd'hui, garde son statut
        if (vehicule == null || vehicule.getStatut() != StatutVehicule.LOUE
                || reservationRepository.existsByVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                        vehicule, StatutReservation.CONFIRMEE, aujourdhui, aujourdhui)) {
            return;
        }
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        log.info("Véhicule {} de nouveau DISPONIBLE", vehicule.getImmatriculation());
    }
}
