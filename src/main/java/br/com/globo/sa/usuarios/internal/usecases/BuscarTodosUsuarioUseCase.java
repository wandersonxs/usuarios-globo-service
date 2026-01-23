package br.com.globo.sa.usuarios.internal.usecases;

import br.com.globo.sa.usuarios.internal.domain.Usuario;
import br.com.globo.sa.usuarios.internal.exceptions.NotFoundException;
import br.com.globo.sa.usuarios.internal.interactors.UsuarioRepositoryPort;

import java.util.List;
import java.util.UUID;

public class BuscarTodosUsuarioUseCase {

    private final UsuarioRepositoryPort usuarioRepositoryPort;

    public BuscarTodosUsuarioUseCase(UsuarioRepositoryPort usuarioRepositoryPort) {
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    public List<Usuario> execute() {
        return usuarioRepositoryPort.buscarTodos();
    }
}