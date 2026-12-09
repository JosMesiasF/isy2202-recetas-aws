
package com.example.demo;

import com.example.demo.model.Receta;
import com.example.demo.model.Usuario;
import com.example.demo.repository.ComentarioRepository;
import com.example.demo.repository.RecetaRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.RecetaService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class VistasRestantesThymeleafIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private RecetaRepository recetas;

    @MockitoBean
    private UsuarioRepository usuarios;

    @MockitoBean
    private ComentarioRepository comentarios;

    @MockitoBean
    private RecetaService servicio;

    private Usuario autor() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("Autor de prueba");
        usuario.setEmail("autor@correo.cl");
        usuario.setRol("ROLE_USER");
        return usuario;
    }

    private Receta recetaEjemplo() {
        Receta receta = new Receta();
        receta.setId(7L);
        receta.setNombre("Completo italiano");
        receta.setTipoCocina("Chilena");
        receta.setPaisOrigen("Chile");
        receta.setIngredientes("Pan, tomate y palta");
        receta.setInstrucciones("Preparar los ingredientes");
        receta.setTiempoCoccionMin(15);
        receta.setDificultad("Baja");
        receta.setFotografia("https://ejemplo.cl/foto.jpg");
        receta.setVideoUrl("https://ejemplo.cl/video");
        receta.setVisitas(0);
        receta.setAutor(autor());
        return receta;
    }

    @Test
    void renderizarDetalleDeReceta() throws Exception {
        when(recetas.findById(7L))
                .thenReturn(Optional.of(recetaEjemplo()));

        when(comentarios.findByRecetaIdOrderByIdDesc(7L))
                .thenReturn(List.of());

        String html = mvc.perform(get("/recetas/7")
                .with(user("autor@correo.cl").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("detalle"))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.TEXT_HTML))
                .andReturn().getResponse().getContentAsString();

        assertTrue(html.contains("Completo italiano"));
    }

    @Test
    void renderizarEdicionDeReceta() throws Exception {
        when(servicio.recetaPropia("autor@correo.cl", 7L))
                .thenReturn(recetaEjemplo());

        String html = mvc.perform(get("/recetas/7/editar")
                .with(user("autor@correo.cl").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("editar-multimedia"))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.TEXT_HTML))
                .andReturn().getResponse().getContentAsString();

        assertTrue(html.contains("<html"));
    }

    @Test
    void renderizarMisRecetas() throws Exception {
        when(usuarios.findByEmail("autor@correo.cl"))
                .thenReturn(Optional.of(autor()));

        when(recetas.findByAutorIdOrderByIdDesc(1L))
                .thenReturn(List.of(recetaEjemplo()));

        String html = mvc.perform(get("/recetas/mias")
                .with(user("autor@correo.cl").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("mis-recetas"))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.TEXT_HTML))
                .andReturn().getResponse().getContentAsString();

        assertTrue(html.contains("Completo italiano"));
    }
}
