package com.example.demo.service;

import com.example.demo.model.Receta;
import com.example.demo.model.Usuario;
import com.example.demo.repository.RecetaRepository;
import com.example.demo.repository.UsuarioRepository;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RecetaService {
    private final RecetaRepository recetas;
    private final UsuarioRepository usuarios;

    public RecetaService(RecetaRepository recetas, UsuarioRepository usuarios) {
        this.recetas = recetas;
        this.usuarios = usuarios;
    }

    @Transactional
    public Receta publicar(String email, String nombre, String ingredientes, String instrucciones,
                          String tipoCocina, String paisOrigen, Integer tiempo, String dificultad,
                          String fotografia, String videoUrl) {
        Usuario autor = usuarios.findByEmail(email).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
        Receta receta = new Receta();
        asignarCampos(receta, nombre, ingredientes, instrucciones, tipoCocina, paisOrigen,
                      tiempo, dificultad, fotografia, videoUrl);
        receta.setAutor(autor);
        receta.setVisitas(0);
        return recetas.save(receta);
    }

    @Transactional(readOnly = true)
    public Receta recetaPropia(String email, Long id) {
        Receta receta = recetas.findById(id).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Receta no encontrada"));
        if (receta.getAutor() == null || !email.equals(receta.getAutor().getEmail())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo el autor puede editar esta receta");
        }
        return receta;
    }

    @Transactional
    public void actualizar(String email, Long id, String nombre, String ingredientes,
                           String instrucciones, String tipoCocina, String paisOrigen,
                           Integer tiempo, String dificultad, String fotografia, String videoUrl) {
        Receta receta = recetaPropia(email, id);
        asignarCampos(receta, nombre, ingredientes, instrucciones, tipoCocina, paisOrigen,
                      tiempo, dificultad, fotografia, videoUrl);
        // JPA guarda los cambios del objeto administrado al terminar la transacción.
    }

    private void asignarCampos(Receta receta, String nombre, String ingredientes,
                               String instrucciones, String tipoCocina, String paisOrigen,
                               Integer tiempo, String dificultad, String fotografia, String videoUrl) {
        comprobarTexto(nombre, 150, "Nombre");
        comprobarTexto(ingredientes, 4000, "Ingredientes");
        comprobarTexto(instrucciones, 8000, "Instrucciones");
        comprobarTexto(tipoCocina, 100, "Tipo de cocina");
        comprobarTexto(paisOrigen, 100, "País de origen");
        if (tiempo == null || tiempo < 1 || tiempo > 1440) {
            throw new IllegalArgumentException("El tiempo debe estar entre 1 y 1440 minutos");
        }
        if (!"Baja".equals(dificultad) && !"Media".equals(dificultad) && !"Alta".equals(dificultad)) {
            throw new IllegalArgumentException("Dificultad no válida");
        }
        String imagenValidada = validarUrl(fotografia, true);
        String videoValidado = validarUrl(videoUrl, false);
        receta.setNombre(nombre.trim());
        receta.setIngredientes(ingredientes.trim());
        receta.setInstrucciones(instrucciones.trim());
        receta.setTipoCocina(tipoCocina.trim());
        receta.setPaisOrigen(paisOrigen.trim());
        receta.setTiempoCoccionMin(tiempo);
        receta.setDificultad(dificultad);
        receta.setFotografia(imagenValidada);
        receta.setVideoUrl(videoValidado);
    }

    private void comprobarTexto(String texto, int max, String campo) {
        if (texto == null || texto.isBlank() || texto.trim().length() > max) {
            throw new IllegalArgumentException(campo + " es obligatorio (máximo " + max + " caracteres)");
        }
    }

    private String validarUrl(String valor, boolean permiteLocal) {
        if (valor == null || valor.isBlank()) return null;
        String url = valor.trim();
        if (url.length() > 500) throw new IllegalArgumentException("La URL no puede superar 500 caracteres");
        if (permiteLocal && url.matches("/img/[A-Za-z0-9._-]+")) return url;
        try {
            URI uri = URI.create(url);
            if ("https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null
                    && uri.getUserInfo() == null) {
                return url;
            }
        } catch (IllegalArgumentException ignored) {
            // Se devuelve un mensaje uniforme de validación.
        }
        throw new IllegalArgumentException("Utiliza una URL HTTPS válida para la imagen o video");
    }
}
