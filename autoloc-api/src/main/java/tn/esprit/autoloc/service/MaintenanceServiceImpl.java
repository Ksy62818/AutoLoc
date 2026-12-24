package tn.esprit.autoloc.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IMaintenanceRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class MaintenanceServiceImpl implements IMaintenanceService {

    private final IMaintenanceRepository maintenanceRepository;

    @Override
    public Maintenance create(Maintenance e) {
        if (e.getIdMaintenance() != null) {
            throw new IllegalArgumentException("Un nouvel objet ne doit pas avoir d'identifiant");
        }
        validate(e);
        return maintenanceRepository.save(e);
    }

    @Override
    @Transactional(readOnly = true)
    public Maintenance findById(Long id) {
        return findExisting(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Maintenance> findAll() {
        return maintenanceRepository.findAll();
    }

    @Override
    public Maintenance update(Long id, Maintenance e) {
        Maintenance existing = findExisting(id);
        validate(e);
        existing.setDateDebut(e.getDateDebut());
        existing.setDateFin(e.getDateFin());
        existing.setDescription(e.getDescription());
        existing.setVehicule(e.getVehicule());
        return maintenanceRepository.save(existing);
    }

    @Override
    public void deleteById(Long id) {
        maintenanceRepository.delete(findExisting(id));
    }

    private void validate(Maintenance e) {
        if (e.getDateDebut() == null || (e.getDateFin() != null && e.getDateFin().isBefore(e.getDateDebut()))) {
            throw new IllegalArgumentException("Dates de maintenance invalides");
        }
    }

    private Maintenance findExisting(Long id) {
        return maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance", id));
    }
}
