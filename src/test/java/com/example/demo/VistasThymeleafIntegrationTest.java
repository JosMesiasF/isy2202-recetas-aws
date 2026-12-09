
package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class VistasThymeleafIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void renderizarPaginaPrincipal() throws Exception {
        String html = mvc.perform(get("/recetas"))
                .andExpect(status().isOk())
                .andExpect(view().name("inicio"))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.TEXT_HTML))
                .andReturn().getResponse().getContentAsString();

        assertTrue(html.contains("<html"));
    }

    @Test
    void renderizarBusqueda() throws Exception {
        String html = mvc.perform(get("/recetas/buscar"))
                .andExpect(status().isOk())
                .andExpect(view().name("buscar"))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.TEXT_HTML))
                .andReturn().getResponse().getContentAsString();

        assertTrue(html.contains("<html"));
    }

    @Test
    void renderizarLogin() throws Exception {
        String html = mvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.TEXT_HTML))
                .andReturn().getResponse().getContentAsString();

        assertTrue(html.contains("<html"));
    }

    @Test
    void renderizarRegistro() throws Exception {
        String html = mvc.perform(get("/registro"))
                .andExpect(status().isOk())
                .andExpect(view().name("registro"))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.TEXT_HTML))
                .andReturn().getResponse().getContentAsString();

        assertTrue(html.contains("<html"));
    }

    @Test
    void renderizarFormularioPublicacionAutenticado()
            throws Exception {

        String html = mvc.perform(get("/recetas/nueva")
                .with(user("usuario@recetas.local")
                        .roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("publicar"))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.TEXT_HTML))
                .andReturn().getResponse().getContentAsString();

        assertTrue(html.contains("<html"));
    }

    @Test
    void mostrarMenuParaVisitante() throws Exception {
        String html = mvc.perform(get("/recetas"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertTrue(html.contains("header-contenedor"));
        assertTrue(html.contains("footer-contenedor"));
        assertTrue(html.contains("href=\"/registro\""));
        assertTrue(html.contains("href=\"/login\""));
    }

    @Test
    void mostrarMenuParaUsuarioAutenticado() throws Exception {
        String html = mvc.perform(get("/recetas")
                .with(user("usuario@recetas.local").roles("USER")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertTrue(html.contains("href=\"/recetas/nueva\""));
        assertTrue(html.contains("href=\"/recetas/mias\""));
        assertTrue(html.contains("action=\"/logout\""));
    }

}
