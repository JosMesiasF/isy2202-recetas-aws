package com.example.demo.controller;

import com.example.demo.service.RegistroUsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RegistroController {
    private final RegistroUsuarioService registro;

    RegistroController(RegistroUsuarioService registro) {
        this.registro = registro;
    }

    @GetMapping("/registro")
    public String formulario() {
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@RequestParam String nombre, @RequestParam String email,
            @RequestParam String password, Model model) {
        try {
            registro.registrar(nombre, email, password);
            return "redirect:/login?registrado";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("nombre", nombre);
            model.addAttribute("email", email);
            return "registro";
        }
    }
}
