package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.AffectationImpossibleException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.dto.VehiculeRequestDTO;

@Service
@RequiredArgsConstructor
@Transactional
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public VehiculeDTO create(VehiculeRequestDTO request) {
        Vehicule vehicule = vehiculeMapper.toEntity(request);
        associer(request, vehicule);
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeDTO findById(Long id) {
        return vehiculeMapper.toResponse(findExisting(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findAll() {
        return vehiculeRepository.findAll().stream().map(vehiculeMapper::toResponse).toList();
    }

    @Override
    public VehiculeDTO update(Long id, VehiculeRequestDTO request) {
        Vehicule vehicule = findExisting(id);
        vehiculeMapper.update(request, vehicule);
        associer(request, vehicule);
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    @Override
    public void deleteById(Long id) {
        vehiculeRepository.delete(findExisting(id));
    }

    @Override
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = findExisting(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement));
        if (vehicule.getEquipements().contains(equipement)) {
            throw new AffectationImpossibleException("Le véhicule possède déjà cet équipement");
        }
        vehicule.getEquipements().add(equipement);
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    @Override
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {
        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable : " + immatriculation));
        List<Maintenance> maintenances = maintenanceRepository.findByDescription(description);
        if (maintenances.isEmpty()) {
            throw new ResourceNotFoundException("Maintenance introuvable : " + description);
        }
        if (maintenances.size() > 1) {
            throw new AffectationImpossibleException("Plusieurs maintenances ont la description : " + description);
        }
        Maintenance maintenance = maintenances.get(0);
        maintenance.setVehicule(vehicule);
        maintenanceRepository.save(maintenance);
        return vehiculeMapper.toResponse(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findDisponibles(String ville, CategorieVehicule categorie,
            LocalDate dateDebut, LocalDate dateFin) {
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin ne doit pas précéder la date de début");
        }
        return vehiculeRepository.findDisponibles(ville, categorie, dateDebut, dateFin).stream()
                .map(vehiculeMapper::toResponse).toList();
    }

    private void associer(VehiculeRequestDTO request, Vehicule vehicule) {
        vehicule.setAgence(request.idAgence() == null ? null : agenceRepository.findById(request.idAgence())
                .orElseThrow(() -> new ResourceNotFoundException("Agence", request.idAgence())));
        if (request.idsEquipements() != null) {
            List<Equipement> equipements = new ArrayList<>();
            for (Long idEquipement : new LinkedHashSet<>(request.idsEquipements())) {
                equipements.add(equipementRepository.findById(idEquipement)
                        .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement)));
            }
            vehicule.setEquipements(equipements);
        }
    }

    private Vehicule findExisting(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }
}
