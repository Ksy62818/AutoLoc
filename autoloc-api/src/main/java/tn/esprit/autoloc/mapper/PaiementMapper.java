package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.PaiementRequestDTO;
import tn.esprit.autoloc.web.dto.PaiementResponseDTO;

@Component
public class PaiementMapper {

    public Paiement toEntity(PaiementRequestDTO request) {
        Paiement paiement = new Paiement();
        update(request, paiement);
        return paiement;
    }

    private void update(PaiementRequestDTO request, Paiement paiement) {
        paiement.setMontant(request.montant());
        paiement.setDatePaiement(request.datePaiement());
        paiement.setModePaiement(request.modePaiement());
    }

    public PaiementResponseDTO toResponse(Paiement paiement) {
        Contrat contrat = paiement.getContrat();
        return new PaiementResponseDTO(
                paiement.getIdPaiement(),
                paiement.getMontant(),
                paiement.getDatePaiement(),
                paiement.getModePaiement(),
                contrat == null ? null : contrat.getIdContrat());
    }
}
