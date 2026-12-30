package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.exception.AffectationImpossibleException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ContratRequestDTO;

@Service
@RequiredArgsConstructor
@Transactional
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final ContratMapper contratMapper;

    @Override
    public ContratDTO create(ContratRequestDTO request) {
        Contrat contrat = contratMapper.toEntity(request);
        return contratMapper.toResponse(contratRepository.save(contrat));
    }

    @Override
    @Transactional(readOnly = true)
    public ContratDTO findById(Long id) {
        return contratMapper.toResponse(findExisting(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> findAll() {
        return contratRepository.findAll().stream().map(contratMapper::toResponse).toList();
    }

    @Override
    public ContratDTO update(Long id, ContratRequestDTO request) {
        Contrat contrat = findExisting(id);
        contratMapper.update(request, contrat);
        return contratMapper.toResponse(contratRepository.save(contrat));
    }

    @Override
    public void deleteById(Long id) {
        Contrat existing = findExisting(id);
        // Détacher la réservation (conservée) ; les paiements sont supprimés par cascade
        if (existing.getReservation() != null) {
            existing.getReservation().setContrat(null);
        }
        contratRepository.delete(existing);
    }

    @Override
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        Contrat contrat = unSeul(contratRepository.findByDateSignature(dateSignature),
                "contrat signé le " + dateSignature);
        Reservation reservation = unSeul(reservationRepository.findByDateDebutAndDateFin(dateDebut, dateFin),
                "réservation du " + dateDebut + " au " + dateFin);
        if (contrat.getReservation() != null || reservation.getContrat() != null) {
            throw new AffectationImpossibleException("Le contrat ou la réservation est déjà associé");
        }
        reservation.setContrat(contrat);
        contrat.setReservation(reservation);
        reservationRepository.save(reservation);
        return contratMapper.toResponse(contrat);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> findByClient(String nom, String prenom) {
        return contratRepository.findByReservationClientNomAndReservationClientPrenom(nom, prenom).stream()
                .map(contratMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> findArrivantAEcheance(int heures) {
        if (heures < 0) {
            throw new IllegalArgumentException("Le nombre d'heures doit être positif ou nul");
        }
        LocalDateTime maintenant = LocalDateTime.now(ZoneId.systemDefault());
        return contratRepository.findContratsArrivantAEcheance(
                        maintenant.toLocalDate(), maintenant.plusHours(heures).toLocalDate()).stream()
                .map(contratMapper::toResponse).toList();
    }

    private <T> T unSeul(List<T> resultats, String critere) {
        if (resultats.isEmpty()) {
            throw new ResourceNotFoundException("Aucun résultat : " + critere);
        }
        if (resultats.size() > 1) {
            throw new AffectationImpossibleException("Plusieurs résultats : " + critere);
        }
        return resultats.get(0);
    }

    private Contrat findExisting(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }
}
