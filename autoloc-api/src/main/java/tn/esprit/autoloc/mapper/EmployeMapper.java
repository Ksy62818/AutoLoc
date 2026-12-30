package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.web.dto.EmployeRequestDTO;
import tn.esprit.autoloc.web.dto.EmployeResponseDTO;

@Component
public class EmployeMapper {

    public Employe toEntity(EmployeRequestDTO request) {
        Employe employe = new Employe();
        update(request, employe);
        return employe;
    }

    public void update(EmployeRequestDTO request, Employe employe) {
        employe.setNom(request.nom());
        employe.setPrenom(request.prenom());
        employe.setRole(request.role());
    }

    public EmployeResponseDTO toResponse(Employe employe) {
        Agence agence = employe.getAgence();
        return new EmployeResponseDTO(
                employe.getIdEmploye(),
                employe.getNom(),
                employe.getPrenom(),
                employe.getRole(),
                agence == null ? null : agence.getIdAgence(),
                agence == null ? null : agence.getNom());
    }
}
