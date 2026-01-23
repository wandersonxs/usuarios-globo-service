package br.com.globo.sa.usuarios.adapter.datasources.adapters;

import br.com.globo.sa.usuarios.adapter.datasources.repositories.UsuarioRepository;
import br.com.globo.sa.usuarios.adapter.mappers.UsuarioMapper;
import br.com.globo.sa.usuarios.internal.domain.Usuario;
import br.com.globo.sa.usuarios.internal.repositories.UsuarioRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class UsuarioAdapter implements UsuarioRepositoryPort {

    private final UsuarioRepository repository;
    private final UsuarioMapper usuarioMapper;

    public UsuarioAdapter(UsuarioRepository repository, UsuarioMapper usuarioMapper) {
        this.repository = repository;
        this.usuarioMapper = usuarioMapper;
    }

    @Override
    public Usuario salvar(Usuario usuario) {
        var entity = usuarioMapper.toEntitySemId(usuario);
        var salvo = repository.save(entity);
        return usuarioMapper.toDomain(salvo);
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