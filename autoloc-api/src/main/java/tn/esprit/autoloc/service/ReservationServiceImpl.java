package tn.esprit.autoloc.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.ReservationRequest;
import tn.esprit.autoloc.web.dto.ReservationResponse;

@Service
@RequiredArgsConstructor
@Transactional
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IContratRepository contratRepository;
    private final ReservationMapper reservationMapper;

    @Override
    public ReservationResponse create(ReservationRequest request) {
        validate(request);
        Reservation reservation = reservationMapper.toEntity(request);
        associer(request, reservation);
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponse findById(Long id) {
        return reservationMapper.toResponse(findExisting(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> findAll() {
        return reservationRepository.findAll().stream().map(reservationMapper::toResponse).toList();
    }

    @Override
    public ReservationResponse update(Long id, ReservationRequest request) {
        Reservation reservation = findExisting(id);
        validate(request);
        reservationMapper.update(request, reservation);
        associer(request, reservation);
        return reservationMapper.toResponse(reservationRepository.save(reservation));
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

    private void validate(ReservationRequest request) {
        if (request.dateFin().isBefore(request.dateDebut())) {
            throw new IllegalArgumentException("La date de fin ne doit pas précéder la date de début");
        }
    }

    private void associer(ReservationRequest request, Reservation reservation) {
        reservation.setClient(clientRepository.findById(request.idClient())
                .orElseThrow(() -> new ResourceNotFoundException("Client", request.idClient())));
        reservation.setVehicule(vehiculeRepository.findById(request.idVehicule())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", request.idVehicule())));
        reservation.setContrat(request.idContrat() == null ? null : contratRepository.findById(request.idContrat())
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", request.idContrat())));
    }

    private Reservation findExisting(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }
}
