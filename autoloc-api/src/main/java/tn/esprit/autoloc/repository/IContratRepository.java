package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.StatutReservation;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    List<Contrat> findByDateSignature(LocalDate dateSignature);

    List<Contrat> findByValideTrueAndReservationStatutAndReservationDateFinBetween(
            StatutReservation statut, LocalDate debut, LocalDate fin);
}
