package br.com.globo.sa.usuarios.internal.interactors;

import br.com.globo.sa.usuarios.internal.domain.Usuario;
import br.com.globo.sa.usuarios.internal.repositories.UsuarioRepositoryPort;

import java.util.List;

public class BuscarTodosUsuarioUseCase {

    private final UsuarioRepositoryPort usuarioRepositoryPort;

    public BuscarTodosUsuarioUseCase(UsuarioRepositoryPort usuarioRepositoryPort) {
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    public List<Usuario> execute() {
        return usuarioRepositoryPort.buscarTodos();
    }
}