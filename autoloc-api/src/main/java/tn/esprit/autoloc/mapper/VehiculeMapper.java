package tn.esprit.autoloc.mapper;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.EquipementResponseDTO;
import tn.esprit.autoloc.web.dto.VehiculeRequestDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

@Component
@RequiredArgsConstructor
public class VehiculeMapper {

    private final EquipementMapper equipementMapper;

    public Vehicule toEntity(VehiculeRequestDTO request) {
        Vehicule vehicule = new Vehicule();
        update(request, vehicule);
        return vehicule;
    }

    public void update(VehiculeRequestDTO request, Vehicule vehicule) {
        vehicule.setImmatriculation(request.immatriculation());
        vehicule.setMarque(request.marque());
        vehicule.setModele(request.modele());
        vehicule.setCategorie(request.categorie());
        vehicule.setTarifJournalier(request.tarifJournalier());
        vehicule.setStatut(request.statut());
    }

    public VehiculeDTO toResponse(Vehicule vehicule) {
        Agence agence = vehicule.getAgence();
        List<EquipementResponseDTO> equipements = vehicule.getEquipements() == null
                ? List.of()
                : vehicule.getEquipements().stream().map(equipementMapper::toResponse).toList();
        return new VehiculeDTO(
                vehicule.getIdVehicule(),
                vehicule.getImmatriculation(),
                vehicule.getMarque(),
                vehicule.getModele(),
                vehicule.getCategorie(),
                vehicule.getTarifJournalier(),
                vehicule.getStatut(),
                agence == null ? null : agence.getIdAgence(),
                agence == null ? null : agence.getNom(),
                equipements);
    }
}
