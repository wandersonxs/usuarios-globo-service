package br.com.globo.sa.usuarios.internal.interactors;

import br.com.globo.sa.usuarios.internal.domain.Usuario;
import br.com.globo.sa.usuarios.internal.exceptions.ConflictException;
import br.com.globo.sa.usuarios.internal.repositories.UsuarioRepositoryPort;


public class CriarUsuarioUseCase {

    private final UsuarioRepositoryPort usuarioRepositoryPort;

    public CriarUsuarioUseCase(UsuarioRepositoryPort usuarioRepositoryPort) {
        this.usuarioRepositoryPort = usuarioRepositoryPort;
    }

    public Usuario execute(Usuario request) {

        if (request == null || request.nome() == null || request.nome().isBlank()) {
            throw new IllegalArgumentException("Nome é obrigatório");
        }
        if (request.email() == null || request.email().isBlank()) {
            throw new IllegalArgumentException("E-mail é obrigatório");
        }

        usuarioRepositoryPort.buscarPorEmail(request.email())
                .ifPresent(u -> { throw new ConflictException("Já existe usuário cadastrado com este email."); });

        var usuario = new Usuario(
                null,
                request.nome(),
                request.email()
        );

        return usuarioRepositoryPort.salvar(usuario);

    }
}