package tn.esprit.autoloc.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.EmployeMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEmployeRepository;
import tn.esprit.autoloc.web.dto.EmployeRequestDTO;
import tn.esprit.autoloc.web.dto.EmployeResponseDTO;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeServiceImpl implements IEmployeService {

    private final IEmployeRepository employeRepository;
    private final IAgenceRepository agenceRepository;
    private final EmployeMapper employeMapper;

    @Override
    public EmployeResponseDTO create(EmployeRequestDTO request) {
        Employe employe = employeMapper.toEntity(request);
        associer(request, employe);
        return employeMapper.toResponse(employeRepository.save(employe));
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeResponseDTO findById(Long id) {
        return employeMapper.toResponse(findExisting(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeResponseDTO> findAll() {
        return employeRepository.findAll().stream().map(employeMapper::toResponse).toList();
    }

    @Override
    public EmployeResponseDTO update(Long id, EmployeRequestDTO request) {
        Employe employe = findExisting(id);
        employeMapper.update(request, employe);
        associer(request, employe);
        return employeMapper.toResponse(employeRepository.save(employe));
    }

    @Override
    public void deleteById(Long id) {
        employeRepository.delete(findExisting(id));
    }

    private void associer(EmployeRequestDTO request, Employe employe) {
        employe.setAgence(request.idAgence() == null ? null : agenceRepository.findById(request.idAgence())
                .orElseThrow(() -> new ResourceNotFoundException("Agence", request.idAgence())));
    }

    private Employe findExisting(Long id) {
        return employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employe", id));
    }
}
