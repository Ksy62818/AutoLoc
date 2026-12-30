package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.exception.AffectationImpossibleException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;

@Service
@RequiredArgsConstructor
@Transactional
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IContratRepository contratRepository;
    private final ReservationMapper reservationMapper;
    private final ContratMapper contratMapper;

    @Override
    public ReservationResponseDTO create(ReservationRequestDTO request) {
        validate(request);
        Reservation reservation = reservationMapper.toEntity(request);
        associer(request, reservation);
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponseDTO findById(Long id) {
        return reservationMapper.toResponse(findExisting(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findAll() {
        return reservationRepository.findAll().stream().map(reservationMapper::toResponse).toList();
    }

    @Override
    public ReservationResponseDTO update(Long id, ReservationRequestDTO request) {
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

    @Override
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        Reservation reservation = findExisting(idReservation);
        List<Client> clients = clientRepository.findByNomAndPrenom(nom, prenom);
        if (clients.isEmpty()) {
            throw new ResourceNotFoundException("Client introuvable : " + nom + " " + prenom);
        }
        if (clients.size() > 1) {
            throw new AffectationImpossibleException("Plusieurs clients s'appellent " + nom + " " + prenom);
        }
        reservation.setClient(clients.get(0));
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Override
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        ReservationRequestDTO request = requestDTO.reservation();
        if (request.idContrat() != null) {
            throw new IllegalArgumentException("Le contrat est créé avec la réservation : idContrat ne doit pas être fourni");
        }
        validate(request);
        Reservation reservation = reservationMapper.toEntity(request);
        associer(request, reservation);
        // Une seule transaction : si la réservation échoue, le contrat est annulé
        Contrat contrat = contratRepository.save(contratMapper.toEntity(requestDTO.contrat()));
        reservation.setContrat(contrat);
        contrat.setReservation(reservation);
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findByClientEtVehicule(Long idClient, Long idVehicule, LocalDate du, LocalDate au) {
        if (au.isBefore(du)) {
            throw new IllegalArgumentException("La date de fin ne doit pas précéder la date de début");
        }
        return reservationRepository
                .findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(idClient, idVehicule, du, au)
                .stream().map(reservationMapper::toResponse).toList();
    }

    private void validate(ReservationRequestDTO request) {
        if (request.dateFin().isBefore(request.dateDebut())) {
            throw new IllegalArgumentException("La date de fin ne doit pas précéder la date de début");
        }
    }

    private void associer(ReservationRequestDTO request, Reservation reservation) {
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
