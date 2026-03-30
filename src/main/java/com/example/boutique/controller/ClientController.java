package com.example.boutique.controller;

import com.example.boutique.entity.Client;
import com.example.boutique.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/clients")
public class ClientController {

    private final ClientService service;

    public ClientController(ClientService service) {
        this.service = service;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("clients", service.findAll());
        return "clients/list";
    }

    @GetMapping("/nouveau")
    public String nouveauForm(Model model) {
        model.addAttribute("client", new Client());
        return "clients/form";
    }

    @PostMapping("/nouveau")
    public String creer(@Valid @ModelAttribute Client client,
                        BindingResult result) {
        if (result.hasErrors()) return "clients/form";
        service.save(client);
        return "redirect:/clients";
    }

    @GetMapping("/modifier/{id}")
    public String modifierForm(@PathVariable Long id, Model model) {
        model.addAttribute("client", service.findById(id));
        return "clients/form";
    }

    @PostMapping("/modifier/{id}")
    public String modifier(@PathVariable Long id,
                           @Valid @ModelAttribute Client client,
                           BindingResult result) {
        if (result.hasErrors()) return "clients/form";
        client.setId(id);
        service.save(client);
        return "redirect:/clients";
    }

    @GetMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/clients";
    }
}
