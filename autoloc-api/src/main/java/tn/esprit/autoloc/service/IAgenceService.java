package tn.esprit.autoloc.service;

import java.math.BigDecimal;
import java.util.List;
import tn.esprit.autoloc.web.dto.AgenceRequestDTO;
import tn.esprit.autoloc.web.dto.AgenceResponseDTO;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;

public interface IAgenceService {

    AgenceResponseDTO create(AgenceRequestDTO request);

    AgenceResponseDTO findById(Long id);

    List<AgenceResponseDTO> findAll();

    AgenceResponseDTO update(Long id, AgenceRequestDTO request);

    void deleteById(Long id);

    List<AgenceResponseDTO> findAyantContratSuperieurA(BigDecimal montant);

    List<ChiffreAffairesAgenceDTO> calculerChiffreAffaires();
}
