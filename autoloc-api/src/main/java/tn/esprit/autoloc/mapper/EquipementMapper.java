package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.web.dto.EquipementRequestDTO;
import tn.esprit.autoloc.web.dto.EquipementResponseDTO;

@Component
public class EquipementMapper {

    public Equipement toEntity(EquipementRequestDTO request) {
        Equipement equipement = new Equipement();
        update(request, equipement);
        return equipement;
    }

    public void update(EquipementRequestDTO request, Equipement equipement) {
        equipement.setLibelle(request.libelle());
    }

    public EquipementResponseDTO toResponse(Equipement equipement) {
        return new EquipementResponseDTO(
                equipement.getIdEquipement(),
                equipement.getLibelle());
    }
}
