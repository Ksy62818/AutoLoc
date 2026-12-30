package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.web.dto.EmployeRequestDTO;
import tn.esprit.autoloc.web.dto.EmployeResponseDTO;

public interface IEmployeService {

    EmployeResponseDTO create(EmployeRequestDTO request);

    EmployeResponseDTO findById(Long id);

    List<EmployeResponseDTO> findAll();

    EmployeResponseDTO update(Long id, EmployeRequestDTO request);

    void deleteById(Long id);
}
