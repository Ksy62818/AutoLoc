package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.web.dto.ClientRequestDTO;
import tn.esprit.autoloc.web.dto.ClientResponseDTO;
import tn.esprit.autoloc.web.dto.TopClientDTO;

public interface IClientService {

    ClientResponseDTO create(ClientRequestDTO request);

    ClientResponseDTO findById(Long id);

    List<ClientResponseDTO> findAll();

    ClientResponseDTO update(Long id, ClientRequestDTO request);

    void deleteById(Long id);

    List<TopClientDTO> findTopClients();
}
