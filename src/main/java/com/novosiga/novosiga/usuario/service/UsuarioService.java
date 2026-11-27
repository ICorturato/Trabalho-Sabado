package com.novosiga.novosiga.usuario.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novosiga.novosiga.usuario.entity.Usuario;
import com.novosiga.novosiga.usuario.repository.UsuarioRepository;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional
    public Usuario save(Usuario usuario) {
        if (usuario.getSenhaUsuario() != null && !usuario.getSenhaUsuario().isBlank()) {
            usuario.setSenhaUsuario(passwordEncoder.encode(usuario.getSenhaUsuario()));
        }
        if (usuario.getRole() == null || usuario.getRole().isBlank()) {
            usuario.setRole("ROLE_USER");
        }
        return usuarioRepository.save(usuario);
    }

    public List<Usuario> findAll() {
        return usuarioRepository.findAll();
    }

    public Usuario findById(Integer id) {
        return usuarioRepository.findById(id).orElse(null);
    }

    public Optional<Usuario> findByLogin(String login) {
        return usuarioRepository.findByLoginUsuario(login);
    }

    public boolean existsByLogin(String login) {
        return usuarioRepository.existsByLoginUsuario(login);
    }

    public boolean existsByCpf(String cpf) {
        return usuarioRepository.existsByCpfUsuario(cpf);
    }
}
