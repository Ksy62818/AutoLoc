package tn.esprit.autoloc.mapper;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ContratRequestDTO;
import tn.esprit.autoloc.web.dto.PaiementRequestDTO;
import tn.esprit.autoloc.web.dto.PaiementResponseDTO;

@Component
@RequiredArgsConstructor
public class ContratMapper {

    private final PaiementMapper paiementMapper;

    public Contrat toEntity(ContratRequestDTO request) {
        Contrat contrat = new Contrat();
        update(request, contrat);
        List<Paiement> paiements = new ArrayList<>();
        if (request.paiements() != null) {
            for (PaiementRequestDTO paiementRequest : request.paiements()) {
                Paiement paiement = paiementMapper.toEntity(paiementRequest);
                paiement.setContrat(contrat);
                paiements.add(paiement);
            }
        }
        contrat.setPaiements(paiements);
        return contrat;
    }

    public void update(ContratRequestDTO request, Contrat contrat) {
        contrat.setDateSignature(request.dateSignature());
        contrat.setMontantTotal(request.montantTotal());
        contrat.setValide(request.valide());
    }

    public ContratDTO toResponse(Contrat contrat) {
        List<PaiementResponseDTO> paiements = contrat.getPaiements() == null
                ? List.of()
                : contrat.getPaiements().stream().map(paiementMapper::toResponse).toList();
        Reservation reservation = contrat.getReservation();
        return new ContratDTO(
                contrat.getIdContrat(),
                contrat.getDateSignature(),
                contrat.getMontantTotal(),
                contrat.isValide(),
                reservation == null ? null : reservation.getIdReservation(),
                paiements);
    }
}
