package com.example.boutique.service;

import com.example.boutique.entity.Client;
import com.example.boutique.repository.ClientRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ClientService {

    private final ClientRepository repo;

    public ClientService(ClientRepository repo) {
        this.repo = repo;
    }

    public List<Client> findAll() {
        return repo.findAll();
    }

    public Client findById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Client introuvable : " + id));
    }

    public void save(Client client) {
        repo.save(client);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }
}
