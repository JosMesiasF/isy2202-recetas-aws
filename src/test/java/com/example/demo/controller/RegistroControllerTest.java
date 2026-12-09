
package com.example.demo.controller;

import com.example.demo.model.Usuario;
import com.example.demo.service.RegistroUsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.web.servlet.view.InternalResourceViewResolver;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class RegistroControllerTest {

    private RegistroUsuarioService registro;
    private MockMvc mvc;

    @BeforeEach
    void configurar() {
        registro = mock(RegistroUsuarioService.class);

        InternalResourceViewResolver resolver = new InternalResourceViewResolver();

        resolver.setPrefix("/WEB-INF/views/");
        resolver.setSuffix(".jsp");

        mvc = standaloneSetup(new RegistroController(registro))
                .setViewResolvers(resolver)
                .build();
    }

    @Test
    void mostrarFormularioRegistro() throws Exception {
        mvc.perform(get("/registro"))
                .andExpect(status().isOk())
                .andExpect(view().name("registro"));
    }

    @Test
    void registrarUsuarioCorrectamente() throws Exception {
        when(registro.registrar(
                "Jose", "jose@correo.cl", "Clave12345"))
                .thenReturn(new Usuario());

        mvc.perform(post("/registro")
                .param("nombre", "Jose")
                .param("email", "jose@correo.cl")
                .param("password", "Clave12345"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(
                        "/login?registrado"));

        verify(registro).registrar(
                "Jose", "jose@correo.cl", "Clave12345");
    }

    @Test
    void mostrarErrorCuandoRegistroEsInvalido()
            throws Exception {

        when(registro.registrar(
                "Jo", "jose@correo.cl", "Clave12345"))
                .thenThrow(new IllegalArgumentException(
                        "El nombre debe tener entre 3 y 100 caracteres"));

        mvc.perform(post("/registro")
                .param("nombre", "Jo")
                .param("email", "jose@correo.cl")
                .param("password", "Clave12345"))
                .andExpect(status().isOk())
                .andExpect(view().name("registro"))
                .andExpect(model().attribute(
                        "error",
                        "El nombre debe tener entre 3 y 100 caracteres"))
                .andExpect(model().attribute(
                        "nombre", "Jo"))
                .andExpect(model().attribute(
                        "email", "jose@correo.cl"));
    }
}
