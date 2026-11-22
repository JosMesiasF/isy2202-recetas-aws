
package com.example.demo.controller;

import com.example.demo.model.Receta;
import com.example.demo.repository.RecetaRepository;
import com.example.demo.repository.ComentarioRepository;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class DetalleRecetaController {

    private final RecetaRepository recetaRepository;
    private final ComentarioRepository comentarioRepository;
    private final String publicBaseUrl;

    public DetalleRecetaController(
            RecetaRepository recetaRepository, ComentarioRepository comentarioRepository,
            @Value("${app.public-base-url:http://localhost:8080}") String publicBaseUrl) {
        this.recetaRepository = recetaRepository;
        this.comentarioRepository = comentarioRepository;
        String baseUrl = publicBaseUrl;

        while (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }

        this.publicBaseUrl = baseUrl;
    }

    @GetMapping("/recetas/{id}")
    public String detalle(
            @PathVariable Long id,
            Model model) {

        Receta receta = recetaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Receta no encontrada"));

        model.addAttribute("receta", receta);
        var comentarios = comentarioRepository.findByRecetaIdOrderByIdDesc(id);
        model.addAttribute("comentarios", comentarios);
        double promedio = comentarios.stream().mapToInt(c -> c.getValoracion()).average().orElse(0);
        model.addAttribute("promedio", Math.round(promedio * 10.0) / 10.0);
        String url = publicBaseUrl + "/recetas/" + id;
        model.addAttribute("enlace", url);
        model.addAttribute("whatsappUrl", "https://api.whatsapp.com/send?text=" +
                URLEncoder.encode("Mira esta receta: " + url, StandardCharsets.UTF_8));
        model.addAttribute("facebookUrl", "https://www.facebook.com/sharer/sharer.php?u=" +
                URLEncoder.encode(url, StandardCharsets.UTF_8));

        return "detalle";
    }
}
