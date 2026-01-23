package br.com.globo.sa.usuarios.adapter.datasources.adapters;

import br.com.globo.sa.usuarios.adapter.datasources.entities.UsuarioEntity;
import br.com.globo.sa.usuarios.adapter.datasources.mappers.UsuarioEntityMapper;
import br.com.globo.sa.usuarios.adapter.datasources.repositories.UsuarioRepository;
import br.com.globo.sa.usuarios.adapter.transportlayers.restapi.mappers.UsuarioMapper;
import br.com.globo.sa.usuarios.internal.domain.Usuario;
import br.com.globo.sa.usuarios.internal.interactors.UsuarioRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class UsuarioAdapter implements UsuarioRepositoryPort {

    private final UsuarioRepository repository;
    private final UsuarioEntityMapper usuarioEntityMapper;

    public UsuarioAdapter(UsuarioRepository repository, UsuarioEntityMapper usuarioEntityMapper) {
        this.repository = repository;
        this.usuarioEntityMapper = usuarioEntityMapper;
    }

    @Override
    public Usuario salvar(Usuario usuario) {
        var entity = usuarioEntityMapper.toEntitySemId(usuario);
        var salvo = repository.save(entity);
        return usuarioEntityMapper.toDomain(salvo);
    }

    @Override
    public Optional<Usuario> buscarPorId(UUID id) {
        return repository.findById(id)
                .map(e -> new Usuario(e.getId(), e.getNome(), e.getEmail()));
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return repository.findByEmail(email)
                .map(e -> new Usuario(e.getId(), e.getNome(), e.getEmail()));
    }

    @Override
    public List<Usuario> buscarTodos() {
        return repository.findAll().stream().map(e -> new Usuario(
                        e.getId(),
                        e.getNome(),
                        e.getEmail())).toList();
    }
}