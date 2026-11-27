package com.novosiga.novosiga.usuario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.novosiga.novosiga.usuario.entity.Usuario;
import com.novosiga.novosiga.usuario.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void saveEncodesPasswordAndSetsDefaultRole() {
        Usuario usuario = new Usuario();
        usuario.setNomeUsuario("Teste");
        usuario.setLoginUsuario("teste");
        usuario.setSenhaUsuario("1234");

        when(passwordEncoder.encode("1234")).thenReturn("encodedPassword");
        when(usuarioRepository.save(usuario)).thenReturn(usuario);

        Usuario saved = usuarioService.save(usuario);

        assertNotNull(saved);
        assertEquals("encodedPassword", usuario.getSenhaUsuario());
        assertEquals("ROLE_USER", usuario.getRole());
        verify(passwordEncoder).encode("1234");
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void findAllReturnsRepositoryResults() {
        List<Usuario> list = List.of(new Usuario());
        when(usuarioRepository.findAll()).thenReturn(list);

        assertEquals(list, usuarioService.findAll());
        verify(usuarioRepository).findAll();
    }

    @Test
    void findByIdReturnsUsuarioWhenFound() {
        Usuario usuario = new Usuario();
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario));

        assertEquals(usuario, usuarioService.findById(1));
        verify(usuarioRepository).findById(1);
    }

    @Test
    void findByIdReturnsNullWhenMissing() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.empty());

        assertNull(usuarioService.findById(1));
        verify(usuarioRepository).findById(1);
    }

    @Test
    void findByLoginReturnsMatchingUsuario() {
        Usuario usuario = new Usuario();
        usuario.setLoginUsuario("admin");
        when(usuarioRepository.findByLoginUsuario("admin")).thenReturn(Optional.of(usuario));

        Optional<Usuario> result = usuarioService.findByLogin("admin");
        assertTrue(result.isPresent());
        assertEquals("admin", result.get().getLoginUsuario());
        verify(usuarioRepository).findByLoginUsuario("admin");
    }

    @Test
    void existsByLoginReturnsTrue() {
        when(usuarioRepository.existsByLoginUsuario("admin")).thenReturn(true);

        assertTrue(usuarioService.existsByLogin("admin"));
        verify(usuarioRepository).existsByLoginUsuario("admin");
    }

    @Test
    void existsByCpfReturnsTrue() {
        when(usuarioRepository.existsByCpfUsuario("12345678901")).thenReturn(true);

        assertTrue(usuarioService.existsByCpf("12345678901"));
        verify(usuarioRepository).existsByCpfUsuario("12345678901");
    }
}
