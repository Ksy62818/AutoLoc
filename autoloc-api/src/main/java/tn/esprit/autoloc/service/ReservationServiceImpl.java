package tn.esprit.autoloc.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IReservationRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;

    @Override
    public Reservation create(Reservation e) {
        if (e.getIdReservation() != null) {
            throw new IllegalArgumentException("Un nouvel objet ne doit pas avoir d'identifiant");
        }
        validate(e);
        return reservationRepository.save(e);
    }

    @Override
    @Transactional(readOnly = true)
    public Reservation findById(Long id) {
        return findExisting(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    @Override
    public Reservation update(Long id, Reservation e) {
        Reservation existing = findExisting(id);
        validate(e);
        existing.setDateDebut(e.getDateDebut());
        existing.setDateFin(e.getDateFin());
        existing.setStatut(e.getStatut());
        existing.setClient(e.getClient());
        existing.setVehicule(e.getVehicule());
        existing.setContrat(e.getContrat());
        return reservationRepository.save(existing);
    }

    @Override
    public void deleteById(Long id) {
        Reservation existing = findExisting(id);
        // Rompre le lien bidirectionnel : le contrat est conservé
        if (existing.getContrat() != null) {
            existing.getContrat().setReservation(null);
        }
        reservationRepository.delete(existing);
    }

    private void validate(Reservation e) {
        if (e.getDateDebut() == null || e.getDateFin() == null || e.getDateFin().isBefore(e.getDateDebut())) {
            throw new IllegalArgumentException("Dates invalides : la date de fin ne doit pas précéder la date de début");
        }
    }

    private Reservation findExisting(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }
}
