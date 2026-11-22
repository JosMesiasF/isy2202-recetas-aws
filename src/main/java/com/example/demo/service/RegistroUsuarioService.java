package com.example.demo.service;

import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistroUsuarioService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public RegistroUsuarioService(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @Transactional
    public Usuario registrar(String nombre, String email, String password) {
        String nombreLimpio = nombre == null ? "" : nombre.trim();
        String correo = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (nombreLimpio.length() < 3 || nombreLimpio.length() > 100) {
            throw new IllegalArgumentException("El nombre debe tener entre 3 y 100 caracteres");
        }
        if (correo.length() > 150 || !correoValido(correo)) {
            throw new IllegalArgumentException("Ingresa un correo válido");
        }
        if (password == null || password.length() < 8 || password.length() > 72) {
            throw new IllegalArgumentException("La contraseña debe tener entre 8 y 72 caracteres");
        }
        if (usuarios.findByEmail(correo).isPresent()) {
            throw new IllegalArgumentException("El correo ya está registrado");
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(nombreLimpio);
        usuario.setEmail(correo);
        usuario.setPasswordHash(encoder.encode(password));
        usuario.setRol("ROLE_USER");
        try {
            return usuarios.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("El correo ya está registrado", ex);
        }
    }

    private static boolean correoValido(String correo) {
        int arroba = correo.indexOf('@');
        int punto = correo.lastIndexOf('.');

        if (arroba <= 0 ||
                punto <= arroba + 1 ||
                punto >= correo.length() - 1 ||
                correo.indexOf('@', arroba + 1) != -1) {
            return false;
        }

        for (int i = 0; i < correo.length(); i++) {
            if (Character.isWhitespace(correo.charAt(i))) {
                return false;
            }
        }

        return true;
    }
}
