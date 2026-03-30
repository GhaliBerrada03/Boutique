package com.example.boutique.service;

import com.example.boutique.entity.*;
import com.example.boutique.repository.*;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class CommandeService {

    private final CommandeRepository commandeRepo;
    private final ProduitRepository produitRepo;
    private final ClientRepository clientRepo;

    public CommandeService(CommandeRepository commandeRepo,
                           ProduitRepository produitRepo,
                           ClientRepository clientRepo) {
        this.commandeRepo = commandeRepo;
        this.produitRepo  = produitRepo;
        this.clientRepo   = clientRepo;
    }

    public List<Commande> findAll() {
        return commandeRepo.findAll();
    }

    public Commande findById(Long id) {
        return commandeRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Commande introuvable : " + id));
    }

    public void changerStatut(Long id, Commande.Statut statut) {
        Commande c = findById(id);
        c.setStatut(statut);
        commandeRepo.save(c);
    }

    public void delete(Long id) {
        commandeRepo.deleteById(id);
    }

    public Commande creerCommande(Long clientId, List<Long> produitIds,
                                   List<Integer> quantites) {
        Client client = clientRepo.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client introuvable"));

        Commande commande = new Commande();
        commande.setClient(client);
        commande.setDateCreation(LocalDate.now());

        double total = 0.0;
        for (int i = 0; i < produitIds.size(); i++) {
            Produit produit = produitRepo.findById(produitIds.get(i))
                    .orElseThrow(() -> new RuntimeException("Produit introuvable"));
            int qte = quantites.get(i);

            LigneCommande ligne = new LigneCommande();
            ligne.setCommande(commande);
            ligne.setProduit(produit);
            ligne.setQuantite(qte);
            ligne.setPrixUnitaire(produit.getPrix());

            commande.getLignes().add(ligne);
            total += produit.getPrix() * qte;

            produit.setStock(produit.getStock() - qte);
            produitRepo.save(produit);
        }

        commande.setTotal(total);
        return commandeRepo.save(commande);
    }

    public Double chiffreAffairesMensuel(int mois, int annee) {
        return commandeRepo.chiffreAffairesMensuel(mois, annee);
    }

    public List<Object[]> produitsPlusVendus() {
        return commandeRepo.produitsPlusVendus();
    }

    public List<Commande> filtrer(Commande.Statut statut, LocalDate debut, LocalDate fin) {
        if (statut != null) return commandeRepo.findByStatut(statut);
        if (debut != null && fin != null)
            return commandeRepo.findByDateCreationBetween(debut, fin);
        return commandeRepo.findAll();
    }
}
