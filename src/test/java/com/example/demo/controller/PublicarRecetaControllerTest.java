
package com.example.demo.controller;

import com.example.demo.model.Receta;
import com.example.demo.model.Usuario;
import com.example.demo.repository.RecetaRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.RecetaService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.ui.ExtendedModelMap;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PublicarRecetaControllerTest {

    private static final String EMAIL = "autor@correo.cl";

    private RecetaService servicio;
    private RecetaRepository recetas;
    private UsuarioRepository usuarios;
    private Authentication auth;
    private PublicarRecetaController controlador;

    @BeforeEach
    void configurar() {
        servicio = mock(RecetaService.class);
        recetas = mock(RecetaRepository.class);
        usuarios = mock(UsuarioRepository.class);
        auth = mock(Authentication.class);

        controlador = new PublicarRecetaController(
                servicio, recetas, usuarios);

        when(auth.getName()).thenReturn(EMAIL);
    }

    private String enviarPublicacion(ExtendedModelMap modelo) {
        return controlador.publicar(
                "Completo italiano",
                "Pan, tomate y palta",
                "Preparar los ingredientes",
                "Chilena",
                "Chile",
                15,
                "Baja",
                "",
                "",
                auth,
                modelo);
    }

    private String enviarEdicion(ExtendedModelMap modelo) {
        return controlador.guardarEdicion(
                7L,
                "Completo actualizado",
                "Ingredientes nuevos",
                "Preparacion nueva",
                "Chilena",
                "Chile",
                20,
                "Media",
                "",
                "",
                auth,
                modelo);
    }

    @Test
    void mostrarFormularioPublicacion() {
        assertEquals("publicar", controlador.formulario());
    }

    @Test
    void publicarRecetaCorrectamente() {
        Receta receta = new Receta();
        receta.setId(7L);

        when(servicio.publicar(
                EMAIL,
                "Completo italiano",
                "Pan, tomate y palta",
                "Preparar los ingredientes",
                "Chilena",
                "Chile",
                15,
                "Baja",
                "",
                ""))
                .thenReturn(receta);

        String resultado = enviarPublicacion(new ExtendedModelMap());

        assertEquals("redirect:/recetas/7", resultado);

        verify(servicio).publicar(
                EMAIL,
                "Completo italiano",
                "Pan, tomate y palta",
                "Preparar los ingredientes",
                "Chilena",
                "Chile",
                15,
                "Baja",
                "",
                "");
    }

    @Test
    void mostrarErrorAlPublicarRecetaInvalida() {
        when(servicio.publicar(
                EMAIL,
                "Completo italiano",
                "Pan, tomate y palta",
                "Preparar los ingredientes",
                "Chilena",
                "Chile",
                15,
                "Baja",
                "",
                ""))
                .thenThrow(new IllegalArgumentException(
                        "Datos invalidos"));

        ExtendedModelMap modelo = new ExtendedModelMap();

        String vista = enviarPublicacion(modelo);

        assertEquals("publicar", vista);
        assertEquals("Datos invalidos",
                modelo.get("error"));
    }

    @Test
    void mostrarMisRecetas() {
        Usuario usuario = new Usuario();
        usuario.setId(2L);
        usuario.setEmail(EMAIL);

        Receta receta = new Receta();
        receta.setId(7L);

        List<Receta> lista = List.of(receta);

        when(usuarios.findByEmail(EMAIL))
                .thenReturn(Optional.of(usuario));

        when(recetas.findByAutorIdOrderByIdDesc(2L))
                .thenReturn(lista);

        ExtendedModelMap modelo = new ExtendedModelMap();

        String vista = controlador.mias(auth, modelo);

        assertEquals("mis-recetas", vista);
        assertSame(lista, modelo.get("misRecetas"));

        verify(recetas).findByAutorIdOrderByIdDesc(2L);
    }

    @Test
    void rechazarListadoSiUsuarioNoExiste() {
        when(usuarios.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> controlador.mias(
                        auth, new ExtendedModelMap()));

        verifyNoInteractions(recetas);
    }

    @Test
    void mostrarFormularioDeEdicion() {
        Receta receta = new Receta();
        receta.setId(7L);

        when(servicio.recetaPropia(EMAIL, 7L))
                .thenReturn(receta);

        ExtendedModelMap modelo = new ExtendedModelMap();

        String vista = controlador.formularioEditar(
                7L, auth, modelo);

        assertEquals("editar-multimedia", vista);
        assertSame(receta, modelo.get("receta"));

        verify(servicio).recetaPropia(EMAIL, 7L);
    }

    @Test
    void guardarEdicionCorrectamente() {
        String resultado = enviarEdicion(new ExtendedModelMap());

        assertEquals("redirect:/recetas/7", resultado);

        verify(servicio).actualizar(
                EMAIL,
                7L,
                "Completo actualizado",
                "Ingredientes nuevos",
                "Preparacion nueva",
                "Chilena",
                "Chile",
                20,
                "Media",
                "",
                "");
    }

    @Test
    void mostrarErrorAlEditarRecetaInvalida() {
        Receta receta = new Receta();
        receta.setId(7L);

        doThrow(new IllegalArgumentException(
                "Datos invalidos"))
                .when(servicio).actualizar(
                        EMAIL,
                        7L,
                        "Completo actualizado",
                        "Ingredientes nuevos",
                        "Preparacion nueva",
                        "Chilena",
                        "Chile",
                        20,
                        "Media",
                        "",
                        "");

        when(servicio.recetaPropia(EMAIL, 7L))
                .thenReturn(receta);

        ExtendedModelMap modelo = new ExtendedModelMap();

        String vista = enviarEdicion(modelo);

        assertEquals("editar-multimedia", vista);
        assertEquals("Datos invalidos",
                modelo.get("error"));
        assertSame(receta, modelo.get("receta"));
    }

    @Test
    void redirigirEdicionAnterior() {
        String vista = controlador.redirigirEdicionAnterior(
                7L, auth);

        assertEquals(
                "redirect:/recetas/7/editar",
                vista);

        verify(servicio).recetaPropia(EMAIL, 7L);
    }
}
