package tn.esprit.autoloc.mapper;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.ContratRequest;
import tn.esprit.autoloc.web.dto.ContratResponse;
import tn.esprit.autoloc.web.dto.PaiementRequest;
import tn.esprit.autoloc.web.dto.PaiementResponse;

@Component
@RequiredArgsConstructor
public class ContratMapper {

    private final PaiementMapper paiementMapper;

    public Contrat toEntity(ContratRequest request) {
        Contrat contrat = new Contrat();
        update(request, contrat);
        List<Paiement> paiements = new ArrayList<>();
        if (request.paiements() != null) {
            for (PaiementRequest paiementRequest : request.paiements()) {
                Paiement paiement = paiementMapper.toEntity(paiementRequest);
                paiement.setContrat(contrat);
                paiements.add(paiement);
            }
        }
        contrat.setPaiements(paiements);
        return contrat;
    }

    public void update(ContratRequest request, Contrat contrat) {
        contrat.setDateSignature(request.dateSignature());
        contrat.setMontantTotal(request.montantTotal());
        contrat.setValide(request.valide());
    }

    public ContratResponse toResponse(Contrat contrat) {
        List<PaiementResponse> paiements = contrat.getPaiements() == null
                ? List.of()
                : contrat.getPaiements().stream().map(paiementMapper::toResponse).toList();
        return new ContratResponse(
                contrat.getIdContrat(),
                contrat.getDateSignature(),
                contrat.getMontantTotal(),
                contrat.isValide(),
                paiements);
    }
}
