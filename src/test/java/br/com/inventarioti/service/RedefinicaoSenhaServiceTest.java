package br.com.inventarioti.service;

import br.com.inventarioti.model.Usuario;
import br.com.inventarioti.repository.UsuarioRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RedefinicaoSenhaServiceTest {

    private UsuarioRepository usuarioRepository;
    private BCryptPasswordEncoder passwordEncoder;
    private RedefinicaoSenhaService service;
    private Usuario usuario;

    @BeforeEach
    void configurar() {

        usuarioRepository = mock(UsuarioRepository.class);
        passwordEncoder = new BCryptPasswordEncoder();

        service = new RedefinicaoSenhaService(
                usuarioRepository,
                passwordEncoder
        );

        usuario = new Usuario();
        usuario.setNome("Usuário de teste");
        usuario.setEmail("teste@example.com");
        usuario.setSenhaHash(passwordEncoder.encode("senha-anterior"));
        usuario.setTentativasFalhas(5);
        usuario.setBloqueadoAte(
                java.time.LocalDateTime.now().plusMinutes(10)
        );

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));
    }

    @Test
    void deveRedefinirSenhaEArmazenarHash() {

        service.redefinir(1L, "admin@example.com");

        assertTrue(
                passwordEncoder.matches(
                        "12345678",
                        usuario.getSenhaHash()
                )
        );

        assertFalse(
                passwordEncoder.matches(
                        "12345678",
                        "12345678"
                )
        );

        assertEquals(0, usuario.getTentativasFalhas());
        assertNull(usuario.getBloqueadoAte());

        verify(usuarioRepository).save(usuario);
    }

    @Test
    void deveRecusarUsuarioInexistente() {

        when(usuarioRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.redefinir(99L, "admin@example.com")
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveRecusarAdministradorNaoIdentificado() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.redefinir(1L, "")
        );

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveRecusarIdInvalido() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.redefinir(null, "admin@example.com")
        );

        verify(usuarioRepository, never()).save(any());
    }
}
