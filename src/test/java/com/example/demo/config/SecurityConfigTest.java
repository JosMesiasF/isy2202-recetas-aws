
package com.example.demo.config;

import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SecurityConfigTest {

    private SecurityConfig config;

    @BeforeEach
    void configurar() {
        config = new SecurityConfig();
    }

    @Test
    void cargarUsuarioExistente() {
        UsuarioRepository repositorio = mock(UsuarioRepository.class);

        Usuario usuario = new Usuario();
        usuario.setEmail("usuario@correo.cl");
        usuario.setPasswordHash("hash-prueba");
        usuario.setRol("ROLE_USER");

        when(repositorio.findByEmail("usuario@correo.cl"))
                .thenReturn(Optional.of(usuario));

        var detalles = config.userDetailsService(repositorio)
                .loadUserByUsername("usuario@correo.cl");

        assertEquals("usuario@correo.cl", detalles.getUsername());
        assertEquals("hash-prueba", detalles.getPassword());
        assertTrue(detalles.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void rechazarUsuarioInexistente() {
        UsuarioRepository repositorio = mock(UsuarioRepository.class);

        when(repositorio.findByEmail("noexiste@correo.cl"))
                .thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> config.userDetailsService(repositorio)
                        .loadUserByUsername("noexiste@correo.cl"));
    }

    @Test
    void aceptarClaveJwtDe32Bytes() {
        byte[] bytes = new byte[32];
        Arrays.fill(bytes, (byte) 42);

        String base64 = Base64.getEncoder().encodeToString(bytes);

        SecretKey clave = config.jwtSecretKey(base64);

        assertArrayEquals(bytes, clave.getEncoded());
        assertEquals("HmacSHA256", clave.getAlgorithm());
    }

    @Test
    void rechazarClavesJwtInvalidas() {
        String corta = Base64.getEncoder()
                .encodeToString(new byte[16]);

        assertThrows(IllegalArgumentException.class,
                () -> config.jwtSecretKey(corta));

        assertThrows(IllegalArgumentException.class,
                () -> config.jwtSecretKey("***no-es-base64***"));
    }

    @Test
    void autenticarYRechazarCredenciales() {
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = encoder.encode("Clave12345");

        var detalles = (org.springframework.security.core.userdetails.UserDetailsService) nombre -> User
                .withUsername(nombre)
                .password(hash)
                .roles("USER")
                .build();

        AuthenticationManager manager = config.authenticationManager(detalles, encoder);

        var autenticacion = manager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        "usuario@correo.cl", "Clave12345"));

        assertTrue(autenticacion.isAuthenticated());

        assertThrows(BadCredentialsException.class,
                () -> manager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                "usuario@correo.cl", "Incorrecta")));
    }

    @Test
    void generarYValidarJwtReal() {
        byte[] bytes = new byte[32];
        Arrays.fill(bytes, (byte) 42);

        SecretKey clave = config.jwtSecretKey(
                Base64.getEncoder().encodeToString(bytes));

        JwtEncoder encoder = config.jwtEncoder(clave);
        JwtDecoder decoder = config.jwtDecoder(clave);

        Instant ahora = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject("usuario@correo.cl")
                .issuedAt(ahora)
                .expiresAt(ahora.plusSeconds(3600))
                .claim("rol", "ROLE_USER")
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256)
                .build();

        String token = encoder.encode(
                JwtEncoderParameters.from(header, claims))
                .getTokenValue();

        Jwt validado = decoder.decode(token);

        assertEquals("usuario@correo.cl", validado.getSubject());
        assertEquals("ROLE_USER",
                validado.getClaimAsString("rol"));
    }

    @Test
    void convertirRolJwtEnAutoridad() {
        Jwt jwt = Jwt.withTokenValue("token-de-prueba")
                .header("alg", "HS256")
                .subject("admin@recetas.local")
                .claim("rol", "ROLE_ADMIN")
                .build();

        JwtAuthenticationConverter converter = config.jwtAuthenticationConverter();

        var autenticacion = converter.convert(jwt);

        assertNotNull(autenticacion);
        assertEquals("admin@recetas.local",
                autenticacion.getName());

        assertTrue(autenticacion.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority()
                        .equals("ROLE_ADMIN")));
    }
}
