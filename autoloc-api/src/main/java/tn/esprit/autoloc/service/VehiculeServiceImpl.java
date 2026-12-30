package tn.esprit.autoloc.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.VehiculeRequest;
import tn.esprit.autoloc.web.dto.VehiculeResponse;

@Service
@RequiredArgsConstructor
@Transactional
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public VehiculeResponse create(VehiculeRequest request) {
        Vehicule vehicule = vehiculeMapper.toEntity(request);
        associer(request, vehicule);
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeResponse findById(Long id) {
        return vehiculeMapper.toResponse(findExisting(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponse> findAll() {
        return vehiculeRepository.findAll().stream().map(vehiculeMapper::toResponse).toList();
    }

    @Override
    public VehiculeResponse update(Long id, VehiculeRequest request) {
        Vehicule vehicule = findExisting(id);
        vehiculeMapper.update(request, vehicule);
        associer(request, vehicule);
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    @Override
    public void deleteById(Long id) {
        vehiculeRepository.delete(findExisting(id));
    }

    private void associer(VehiculeRequest request, Vehicule vehicule) {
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
