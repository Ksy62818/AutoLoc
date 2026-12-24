package tn.esprit.autoloc.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class AgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;

    @Override
    public Agence create(Agence e) {
        if (e.getIdAgence() != null) {
            throw new IllegalArgumentException("Un nouvel objet ne doit pas avoir d'identifiant");
        }
        validate(e);
        return agenceRepository.save(e);
    }

    @Override
    @Transactional(readOnly = true)
    public Agence findById(Long id) {
        return findExisting(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Agence> findAll() {
        return agenceRepository.findAll();
    }

    @Override
    public Agence update(Long id, Agence e) {
        Agence existing = findExisting(id);
        validate(e);
        existing.setNom(e.getNom());
        existing.setVille(e.getVille());
        existing.setAdresse(e.getAdresse());
        existing.setTelephone(e.getTelephone());
        return agenceRepository.save(existing);
    }

    @Override
    public void deleteById(Long id) {
        agenceRepository.delete(findExisting(id));
    }

    private void validate(Agence e) {
        if ((e.getNom() == null || e.getNom().isBlank()) || (e.getVille() == null || e.getVille().isBlank()) || (e.getAdresse() == null || e.getAdresse().isBlank())) {
            throw new IllegalArgumentException("Le nom, la ville et l'adresse sont obligatoires");
        }
    }

    private Agence findExisting(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }
}
