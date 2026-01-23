package br.com.globo.sa.usuarios.internal.interactors;

import br.com.globo.sa.usuarios.internal.domain.Usuario;
import br.com.globo.sa.usuarios.internal.exceptions.NotFoundException;
import br.com.globo.sa.usuarios.internal.repositories.UsuarioRepositoryPort;

import java.util.UUID;

public class BuscarUsuarioUseCase {

    private final UsuarioRepositoryPort usuarioRepositoryPort;

    public BuscarUsuarioUseCase(UsuarioRepositoryPort usuarioRepositoryPort) {
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    public Usuario execute(UUID usuarioId) {
        return usuarioRepositoryPort.buscarPorId(usuarioId)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado."));
    }
}