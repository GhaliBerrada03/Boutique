package com.example.boutique.repository;

import com.example.boutique.entity.Commande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface CommandeRepository extends JpaRepository<Commande, Long> {
    List<Commande> findByStatut(Commande.Statut statut);
    List<Commande> findByDateCreationBetween(LocalDate debut, LocalDate fin);

    @Query("SELECT COALESCE(SUM(c.total), 0) FROM Commande c WHERE MONTH(c.dateCreation) = :mois AND YEAR(c.dateCreation) = :annee")
    Double chiffreAffairesMensuel(@Param("mois") int mois, @Param("annee") int annee);

    @Query("SELECT l.produit.nom, SUM(l.quantite) as total FROM LigneCommande l GROUP BY l.produit.nom ORDER BY total DESC")
    List<Object[]> produitsPlusVendus();
}
