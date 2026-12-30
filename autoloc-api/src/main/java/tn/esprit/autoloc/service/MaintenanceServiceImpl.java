package tn.esprit.autoloc.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.MaintenanceMapper;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.MaintenanceRequestDTO;
import tn.esprit.autoloc.web.dto.MaintenanceResponseDTO;

@Service
@RequiredArgsConstructor
@Transactional
public class MaintenanceServiceImpl implements IMaintenanceService {

    private final IMaintenanceRepository maintenanceRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final MaintenanceMapper maintenanceMapper;

    @Override
    public MaintenanceResponseDTO create(MaintenanceRequestDTO request) {
        validate(request);
        Maintenance maintenance = maintenanceMapper.toEntity(request);
        associer(request, maintenance);
        return maintenanceMapper.toResponse(maintenanceRepository.save(maintenance));
    }

    @Override
    @Transactional(readOnly = true)
    public MaintenanceResponseDTO findById(Long id) {
        return maintenanceMapper.toResponse(findExisting(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceResponseDTO> findAll() {
        return maintenanceRepository.findAll().stream().map(maintenanceMapper::toResponse).toList();
    }

    @Override
    public MaintenanceResponseDTO update(Long id, MaintenanceRequestDTO request) {
        Maintenance maintenance = findExisting(id);
        validate(request);
        maintenanceMapper.update(request, maintenance);
        associer(request, maintenance);
        return maintenanceMapper.toResponse(maintenanceRepository.save(maintenance));
    }

    @Override
    public void deleteById(Long id) {
        maintenanceRepository.delete(findExisting(id));
    }

    private void validate(MaintenanceRequestDTO request) {
        if (request.dateFin() != null && request.dateFin().isBefore(request.dateDebut())) {
            throw new IllegalArgumentException("La date de fin ne doit pas précéder la date de début");
        }
    }

    private void associer(MaintenanceRequestDTO request, Maintenance maintenance) {
        maintenance.setVehicule(vehiculeRepository.findById(request.idVehicule())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", request.idVehicule())));
    }

    private Maintenance findExisting(Long id) {
        return maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance", id));
    }
}
