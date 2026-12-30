package tn.esprit.autoloc.service;

import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.AgenceMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.web.dto.AgenceRequestDTO;
import tn.esprit.autoloc.web.dto.AgenceResponseDTO;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;

@Service
@RequiredArgsConstructor
@Transactional
public class AgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;
    private final AgenceMapper agenceMapper;

    @Override
    public AgenceResponseDTO create(AgenceRequestDTO request) {
        Agence agence = agenceMapper.toEntity(request);
        return agenceMapper.toResponse(agenceRepository.save(agence));
    }

    @Override
    @Transactional(readOnly = true)
    public AgenceResponseDTO findById(Long id) {
        return agenceMapper.toResponse(findExisting(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgenceResponseDTO> findAll() {
        return agenceRepository.findAll().stream().map(agenceMapper::toResponse).toList();
    }

    @Override
    public AgenceResponseDTO update(Long id, AgenceRequestDTO request) {
        Agence agence = findExisting(id);
        agenceMapper.update(request, agence);
        return agenceMapper.toResponse(agenceRepository.save(agence));
    }

    @Override
    public void deleteById(Long id) {
        agenceRepository.delete(findExisting(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgenceResponseDTO> findAyantContratSuperieurA(BigDecimal montant) {
        return agenceRepository.findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(montant).stream()
                .map(agenceMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChiffreAffairesAgenceDTO> calculerChiffreAffaires() {
        return agenceRepository.calculerChiffreAffairesParAgence();
    }

    private Agence findExisting(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }
}
