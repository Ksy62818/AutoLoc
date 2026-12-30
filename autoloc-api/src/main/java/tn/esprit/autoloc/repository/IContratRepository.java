package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.StatutReservation;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    List<Contrat> findByDateSignature(LocalDate dateSignature);

    List<Contrat> findByValideTrueAndReservationStatutAndReservationDateFinBetween(
            StatutReservation statut, LocalDate debut, LocalDate fin);

    List<Contrat> findByReservationClientNomAndReservationClientPrenom(String nom, String prenom);

    @Query("""
            select c from Contrat c
            join c.reservation r
            where c.valide = true
              and r.statut = tn.esprit.autoloc.domain.StatutReservation.CONFIRMEE
              and r.dateFin between :debut and :fin
            order by r.dateFin
            """)
    List<Contrat> findContratsArrivantAEcheance(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);
}
