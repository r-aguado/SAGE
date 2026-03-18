package es.gob.sage.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import es.gob.sage.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);
}
