package com.example.boutique.repository;

import com.example.boutique.entity.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProduitRepository extends JpaRepository<Produit, Long> {
    List<Produit> findByCategorie(String categorie);
    List<Produit> findByActif(boolean actif);
    List<Produit> findByPrixBetween(Double min, Double max);
    List<Produit> findByCategorieAndActif(String categorie, boolean actif);
}
