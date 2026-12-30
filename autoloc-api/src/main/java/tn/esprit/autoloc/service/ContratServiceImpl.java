package tn.esprit.autoloc.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;

    @Override
    public Contrat create(Contrat e) {
        if (e.getIdContrat() != null) {
            throw new IllegalArgumentException("Un nouvel objet ne doit pas avoir d'identifiant");
        }
        validate(e);
        if (e.getPaiements() != null) {
            e.getPaiements().forEach(paiement -> paiement.setContrat(e));
        }
        return contratRepository.save(e);
    }

    @Override
    @Transactional(readOnly = true)
    public Contrat findById(Long id) {
        return findExisting(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Contrat> findAll() {
        return contratRepository.findAll();
    }

    @Override
    public Contrat update(Long id, Contrat e) {
        Contrat existing = findExisting(id);
        validate(e);
        existing.setDateSignature(e.getDateSignature());
        existing.setMontantTotal(e.getMontantTotal());
        existing.setValide(e.isValide());
        return contratRepository.save(existing);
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

    private void validate(Contrat e) {
        if (e.getMontantTotal() == null || e.getMontantTotal().signum() < 0) {
            throw new IllegalArgumentException("Le montant total doit être positif ou nul");
        }
    }

    private Contrat findExisting(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }
}
