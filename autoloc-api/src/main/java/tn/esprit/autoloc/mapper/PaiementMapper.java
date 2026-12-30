package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.PaiementRequest;
import tn.esprit.autoloc.web.dto.PaiementResponse;

@Component
public class PaiementMapper {

    public Paiement toEntity(PaiementRequest request) {
        Paiement paiement = new Paiement();
        update(request, paiement);
        return paiement;
    }

    private void update(PaiementRequest request, Paiement paiement) {
        paiement.setMontant(request.montant());
        paiement.setDatePaiement(request.datePaiement());
        paiement.setModePaiement(request.modePaiement());
    }

    public PaiementResponse toResponse(Paiement paiement) {
        Contrat contrat = paiement.getContrat();
        return new PaiementResponse(
                paiement.getIdPaiement(),
                paiement.getMontant(),
                paiement.getDatePaiement(),
                paiement.getModePaiement(),
                contrat == null ? null : contrat.getIdContrat());
    }
}
