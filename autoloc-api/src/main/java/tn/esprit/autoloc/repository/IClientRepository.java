package tn.esprit.autoloc.repository;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.TopClientDTO;

public interface IClientRepository extends JpaRepository<Client, Long> {

    List<Client> findByNomAndPrenom(String nom, String prenom);

    @Query("""
            select new tn.esprit.autoloc.web.dto.TopClientDTO(c.idClient, c.nom, c.prenom, count(r))
            from Client c
            join c.reservations r
            group by c.idClient, c.nom, c.prenom
            order by count(r) desc, c.idClient
            """)
    List<TopClientDTO> findTopClients(Pageable pageable);
}
