package com.example.boutique.service;

import com.example.boutique.entity.Produit;
import com.example.boutique.repository.ProduitRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProduitService {

    private final ProduitRepository repo;

    public ProduitService(ProduitRepository repo) {
        this.repo = repo;
    }

    public List<Produit> findAll() {
        return repo.findAll();
    }

    public Produit findById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit introuvable : " + id));
    }

    public void save(Produit produit) {
        repo.save(produit);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }

    public void toggleActif(Long id) {
        Produit p = findById(id);
        p.setActif(!p.isActif());
        repo.save(p);
    }

    public List<Produit> filtrer(String categorie, Boolean actif, Double min, Double max) {
        if (categorie != null && !categorie.isBlank() && actif != null)
            return repo.findByCategorieAndActif(categorie, actif);
        if (categorie != null && !categorie.isBlank())
            return repo.findByCategorie(categorie);
        if (actif != null)
            return repo.findByActif(actif);
        if (min != null && max != null)
            return repo.findByPrixBetween(min, max);
        return repo.findAll();
    }

    public List<String> findCategories() {
        return repo.findAll().stream()
                .map(Produit::getCategorie)
                .distinct()
                .sorted()
                .toList();
    }
}
