package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;

@Component
public class ReservationMapper {

    public Reservation toEntity(ReservationRequestDTO request) {
        Reservation reservation = new Reservation();
        update(request, reservation);
        return reservation;
    }

    public void update(ReservationRequestDTO request, Reservation reservation) {
        reservation.setDateDebut(request.dateDebut());
        reservation.setDateFin(request.dateFin());
        reservation.setStatut(request.statut());
    }

    public ReservationResponseDTO toResponse(Reservation reservation) {
        Client client = reservation.getClient();
        Vehicule vehicule = reservation.getVehicule();
        Contrat contrat = reservation.getContrat();
        return new ReservationResponseDTO(
                reservation.getIdReservation(),
                reservation.getDateDebut(),
                reservation.getDateFin(),
                reservation.getStatut(),
                client == null ? null : client.getIdClient(),
                client == null ? null : client.getNom(),
                vehicule == null ? null : vehicule.getIdVehicule(),
                vehicule == null ? null : vehicule.getImmatriculation(),
                contrat == null ? null : contrat.getIdContrat());
    }
}
