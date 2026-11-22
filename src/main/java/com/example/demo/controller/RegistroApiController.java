package com.example.demo.controller;

import com.example.demo.service.RegistroUsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class RegistroApiController {
    private final RegistroUsuarioService registro;

    RegistroApiController(RegistroUsuarioService registro) {
        this.registro = registro;
    }

    public record RegistroRequest(String nombre, String email, String password) {
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> registrar(@RequestBody RegistroRequest datos) {
        try {
            var usuario = registro.registrar(datos.nombre(), datos.email(), datos.password());
            return Map.of("mensaje", "Usuario registrado", "email", usuario.getEmail());
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }
}
