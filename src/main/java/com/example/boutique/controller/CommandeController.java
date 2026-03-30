package com.example.boutique.controller;

import com.example.boutique.entity.Commande;
import com.example.boutique.service.ClientService;
import com.example.boutique.service.CommandeService;
import com.example.boutique.service.ProduitService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/commandes")
public class CommandeController {

    private final CommandeService commandeService;
    private final ClientService clientService;
    private final ProduitService produitService;

    public CommandeController(CommandeService commandeService,
                               ClientService clientService,
                               ProduitService produitService) {
        this.commandeService = commandeService;
        this.clientService   = clientService;
        this.produitService  = produitService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Commande.Statut statut,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
                       Model model) {
        model.addAttribute("commandes", commandeService.filtrer(statut, debut, fin));
        model.addAttribute("statuts", Commande.Statut.values());
        model.addAttribute("statutSelect", statut);
        model.addAttribute("debut", debut);
        model.addAttribute("fin", fin);
        return "commandes/list";
    }

    @GetMapping("/nouvelle")
    public String nouvelleForm(Model model) {
        model.addAttribute("clients", clientService.findAll());
        model.addAttribute("produits", produitService.findAll().stream()
                .filter(p -> p.isActif() && p.getStock() > 0).toList());
        return "commandes/form";
    }

    @PostMapping("/nouvelle")
    public String creer(@RequestParam Long clientId,
                        @RequestParam List<Long> produitIds,
                        @RequestParam List<Integer> quantites) {
        commandeService.creerCommande(clientId, produitIds, quantites);
        return "redirect:/commandes";
    }

    @GetMapping("/statut/{id}")
    public String changerStatut(@PathVariable Long id,
                                @RequestParam Commande.Statut statut) {
        commandeService.changerStatut(id, statut);
        return "redirect:/commandes";
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("commande", commandeService.findById(id));
        model.addAttribute("statuts", Commande.Statut.values());
        return "commandes/detail";
    }

    @GetMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id) {
        commandeService.delete(id);
        return "redirect:/commandes";
    }

    @GetMapping("/stats")
    public String stats(@RequestParam(defaultValue = "0") int mois,
                        @RequestParam(defaultValue = "0") int annee,
                        Model model) {
        int m = mois == 0 ? LocalDate.now().getMonthValue() : mois;
        int a = annee == 0 ? LocalDate.now().getYear() : annee;
        model.addAttribute("ca", commandeService.chiffreAffairesMensuel(m, a));
        model.addAttribute("mois", m);
        model.addAttribute("annee", a);
        model.addAttribute("topProduits", commandeService.produitsPlusVendus());
        return "commandes/stats";
    }
}
