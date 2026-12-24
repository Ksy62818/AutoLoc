package tn.esprit.autoloc.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IVehiculeRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;

    @Override
    public Vehicule create(Vehicule e) {
        if (e.getIdVehicule() != null) {
            throw new IllegalArgumentException("Un nouvel objet ne doit pas avoir d'identifiant");
        }
        validate(e);
        return vehiculeRepository.save(e);
    }

    @Override
    @Transactional(readOnly = true)
    public Vehicule findById(Long id) {
        return findExisting(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findAll() {
        return vehiculeRepository.findAll();
    }

    @Override
    public Vehicule update(Long id, Vehicule e) {
        Vehicule existing = findExisting(id);
        validate(e);
        existing.setImmatriculation(e.getImmatriculation());
        existing.setMarque(e.getMarque());
        existing.setModele(e.getModele());
        existing.setCategorie(e.getCategorie());
        existing.setTarifJournalier(e.getTarifJournalier());
        existing.setStatut(e.getStatut());
        existing.setAgence(e.getAgence());
        return vehiculeRepository.save(existing);
    }

    @Override
    public void deleteById(Long id) {
        vehiculeRepository.delete(findExisting(id));
    }

    private void validate(Vehicule e) {
        if (e.getTarifJournalier() == null || e.getTarifJournalier().signum() < 0) {
            throw new IllegalArgumentException("Le tarif journalier doit être positif ou nul");
        }
    }

    private Vehicule findExisting(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }
}
