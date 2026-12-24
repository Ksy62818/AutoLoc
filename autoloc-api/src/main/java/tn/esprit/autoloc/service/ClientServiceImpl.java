package tn.esprit.autoloc.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class ClientServiceImpl implements IClientService {

    private final IClientRepository clientRepository;

    @Override
    public Client create(Client e) {
        if (e.getIdClient() != null) {
            throw new IllegalArgumentException("Un nouvel objet ne doit pas avoir d'identifiant");
        }
        validate(e);
        return clientRepository.save(e);
    }

    @Override
    @Transactional(readOnly = true)
    public Client findById(Long id) {
        return findExisting(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Client> findAll() {
        return clientRepository.findAll();
    }

    @Override
    public Client update(Long id, Client e) {
        Client existing = findExisting(id);
        validate(e);
        existing.setNom(e.getNom());
        existing.setPrenom(e.getPrenom());
        existing.setEmail(e.getEmail());
        existing.setTelephone(e.getTelephone());
        existing.setNumPermis(e.getNumPermis());
        existing.setDateInscription(e.getDateInscription());
        return clientRepository.save(existing);
    }

    @Override
    public void deleteById(Long id) {
        clientRepository.delete(findExisting(id));
    }

    private void validate(Client e) {
        if ((e.getNom() == null || e.getNom().isBlank()) || (e.getEmail() == null || e.getEmail().isBlank())) {
            throw new IllegalArgumentException("Le nom et l'e-mail sont obligatoires");
        }
    }

    private Client findExisting(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
    }
}
