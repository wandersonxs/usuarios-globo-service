package br.com.globo.sa.usuarios.adapter.datasources.repositories;

import br.com.globo.sa.usuarios.adapter.datasources.entities.UsuarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepository extends JpaRepository<UsuarioEntity, UUID> {
    Optional<UsuarioEntity> findByEmail(String email);
}