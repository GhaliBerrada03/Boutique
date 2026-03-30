package com.example.boutique.controller;

import com.example.boutique.entity.Produit;
import com.example.boutique.service.ProduitService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/produits")
public class ProduitController {

    private final ProduitService service;

    public ProduitController(ProduitService service) {
        this.service = service;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String categorie,
                       @RequestParam(required = false) Boolean actif,
                       @RequestParam(required = false) Double min,
                       @RequestParam(required = false) Double max,
                       Model model) {
        model.addAttribute("produits", service.filtrer(categorie, actif, min, max));
        model.addAttribute("categories", service.findCategories());
        model.addAttribute("categorieSelect", categorie);
        model.addAttribute("actifSelect", actif);
        model.addAttribute("min", min);
        model.addAttribute("max", max);
        return "produits/list";
    }

    @GetMapping("/nouveau")
    public String nouveauForm(Model model) {
        model.addAttribute("produit", new Produit());
        return "produits/form";
    }

    @PostMapping("/nouveau")
    public String creer(@Valid @ModelAttribute Produit produit,
                        BindingResult result, Model model) {
        if (result.hasErrors()) return "produits/form";
        service.save(produit);
        return "redirect:/produits";
    }

    @GetMapping("/modifier/{id}")
    public String modifierForm(@PathVariable Long id, Model model) {
        model.addAttribute("produit", service.findById(id));
        return "produits/form";
    }

    @PostMapping("/modifier/{id}")
    public String modifier(@PathVariable Long id,
                           @Valid @ModelAttribute Produit produit,
                           BindingResult result) {
        if (result.hasErrors()) return "produits/form";
        produit.setId(id);
        service.save(produit);
        return "redirect:/produits";
    }

    @GetMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/produits";
    }

    @GetMapping("/toggle/{id}")
    public String toggle(@PathVariable Long id) {
        service.toggleActif(id);
        return "redirect:/produits";
    }
}
