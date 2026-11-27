package com.novosiga.novosiga.usuario.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.novosiga.novosiga.usuario.entity.Usuario;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByLoginUsuario(String loginUsuario);
    boolean existsByLoginUsuario(String loginUsuario);
    boolean existsByCpfUsuario(String cpfUsuario);
}
