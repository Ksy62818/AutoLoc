package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findByImmatriculation(String immatriculation);

    @Query("""
            select v from Vehicule v
            where v.agence.ville = :ville
              and v.categorie = :categorie
              and v.statut = tn.esprit.autoloc.domain.StatutVehicule.DISPONIBLE
              and not exists (
                  select r from Reservation r
                  where r.vehicule = v
                    and r.statut in (tn.esprit.autoloc.domain.StatutReservation.EN_ATTENTE,
                                     tn.esprit.autoloc.domain.StatutReservation.CONFIRMEE)
                    and r.dateDebut <= :dateFin
                    and r.dateFin >= :dateDebut)
            order by v.idVehicule
            """)
    List<Vehicule> findDisponibles(@Param("ville") String ville, @Param("categorie") CategorieVehicule categorie,
            @Param("dateDebut") LocalDate dateDebut, @Param("dateFin") LocalDate dateFin);
}
