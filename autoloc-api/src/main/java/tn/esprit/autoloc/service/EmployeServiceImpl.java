package tn.esprit.autoloc.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEmployeRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeServiceImpl implements IEmployeService {

    private final IEmployeRepository employeRepository;

    @Override
    public Employe create(Employe e) {
        if (e.getIdEmploye() != null) {
            throw new IllegalArgumentException("Un nouvel objet ne doit pas avoir d'identifiant");
        }
        validate(e);
        return employeRepository.save(e);
    }

    @Override
    @Transactional(readOnly = true)
    public Employe findById(Long id) {
        return findExisting(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employe> findAll() {
        return employeRepository.findAll();
    }

    @Override
    public Employe update(Long id, Employe e) {
        Employe existing = findExisting(id);
        validate(e);
        existing.setNom(e.getNom());
        existing.setPrenom(e.getPrenom());
        existing.setRole(e.getRole());
        existing.setAgence(e.getAgence());
        return employeRepository.save(existing);
    }

    @Override
    public void deleteById(Long id) {
        employeRepository.delete(findExisting(id));
    }

    private void validate(Employe e) {
        if ((e.getNom() == null || e.getNom().isBlank()) || (e.getPrenom() == null || e.getPrenom().isBlank()) || e.getRole() == null) {
            throw new IllegalArgumentException("Le nom, le prénom et le rôle sont obligatoires");
        }
    }

    private Employe findExisting(Long id) {
        return employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employe", id));
    }
}
