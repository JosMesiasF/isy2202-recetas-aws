
package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SeguridadRutasIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void permitirConsultarApiPublica() throws Exception {
        mvc.perform(get("/api/recetas"))
                .andExpect(status().isOk());
    }

    @Test
    void rechazarApiPrivadaSinToken() throws Exception {
        mvc.perform(get("/api/recetas/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rechazarAdministradorSinAutenticacion()
            throws Exception {
        mvc.perform(get("/api/auth/administrador"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void impedirAccesoAdministradorAUsuarioNormal()
            throws Exception {
        mvc.perform(get("/api/auth/administrador")
                .with(jwt()
                        .jwt(token -> token
                                .subject("usuario@recetas.local")
                                .claim("rol", "ROLE_USER"))
                        .authorities(
                                new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void permitirAccesoAlAdministrador()
            throws Exception {
        mvc.perform(get("/api/auth/administrador")
                .with(jwt()
                        .jwt(token -> token
                                .subject("admin@recetas.local")
                                .claim("rol", "ROLE_ADMIN"))
                        .authorities(
                                new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje")
                        .value("Acceso autorizado"))
                .andExpect(jsonPath("$.usuario")
                        .value("admin@recetas.local"));
    }

    @Test
    void permitirPaginaPublicaDeLogin() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    void redirigirUsuarioNoAutenticadoAlLogin()
            throws Exception {
        mvc.perform(get("/recetas/nueva"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void bloquearFormularioSinProteccionCsrf()
            throws Exception {
        mvc.perform(post("/registro")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("nombre", "Jose")
                .param("email", "jose@correo.cl")
                .param("password", "Clave12345"))
                .andExpect(status().isForbidden());
    }

    @Test
    void aceptarFormularioConCsrfYValidarDatos()
            throws Exception {
        mvc.perform(post("/registro")
                .with(csrf())
                .param("nombre", "Jo")
                .param("email", "jose@correo.cl")
                .param("password", "Clave12345"))
                .andExpect(status().isOk())
                .andExpect(view().name("registro"))
                .andExpect(model().attributeExists("error"));
    }
}
