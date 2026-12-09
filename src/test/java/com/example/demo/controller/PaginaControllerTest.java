
package com.example.demo.controller;

import com.example.demo.model.Receta;
import com.example.demo.repository.RecetaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class PaginaControllerTest {

    private RecetaRepository recetas;
    private MockMvc mvc;

    @BeforeEach
    void configurar() {
        recetas = mock(RecetaRepository.class);
        mvc = standaloneSetup(new PaginaController(recetas)).build();
    }

    @Test
    void mostrarPaginaPrincipal() throws Exception {
        List<Receta> recientes = List.of(new Receta());
        List<Receta> populares = List.of(new Receta());

        when(recetas.findTop3ByOrderByFechaCreacionDesc())
                .thenReturn(recientes);

        when(recetas.findTop3ByOrderByVisitasDesc())
                .thenReturn(populares);

        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("inicio"))
                .andExpect(model().attribute(
                        "titulo", "Recetas del Mundo"))
                .andExpect(model().attribute(
                        "recientes", recientes))
                .andExpect(model().attribute(
                        "populares", populares));

        verify(recetas).findTop3ByOrderByFechaCreacionDesc();
        verify(recetas).findTop3ByOrderByVisitasDesc();
    }

    @Test
    void mostrarPaginaRecetas() throws Exception {
        mvc.perform(get("/recetas"))
                .andExpect(status().isOk())
                .andExpect(view().name("inicio"));

        verify(recetas).findTop3ByOrderByFechaCreacionDesc();
        verify(recetas).findTop3ByOrderByVisitasDesc();
    }
}
