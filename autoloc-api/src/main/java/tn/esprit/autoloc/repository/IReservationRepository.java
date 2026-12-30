package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);

    List<Reservation> findByStatutAndDateFinBefore(StatutReservation statut, LocalDate date);

    boolean existsByVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
            Vehicule vehicule, StatutReservation statut, LocalDate debutMax, LocalDate finMin);

    List<Reservation> findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long idClient, Long idVehicule, LocalDate du, LocalDate au);
}
