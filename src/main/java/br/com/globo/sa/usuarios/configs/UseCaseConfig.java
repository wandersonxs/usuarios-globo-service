package br.com.globo.sa.usuarios.configs;

import br.com.globo.sa.usuarios.internal.interactors.UsuarioRepositoryPort;
import br.com.globo.sa.usuarios.internal.usecases.BuscarTodosUsuarioUseCase;
import br.com.globo.sa.usuarios.internal.usecases.BuscarUsuarioUseCase;
import br.com.globo.sa.usuarios.internal.usecases.CriarUsuarioUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public CriarUsuarioUseCase criarUsuarioUseCase(
            UsuarioRepositoryPort usuarioRepositoryPort
    ) {
        return new CriarUsuarioUseCase(usuarioRepositoryPort);
    }

    @Bean
    public BuscarUsuarioUseCase buscarUsuarioUseCase(
            UsuarioRepositoryPort usuarioRepositoryPort
    ) {
        return new BuscarUsuarioUseCase(usuarioRepositoryPort);
    }

    @Bean
    public BuscarTodosUsuarioUseCase buscarTodosUsuarioUseCase(
            UsuarioRepositoryPort usuarioRepositoryPort
    ) {
        return new BuscarTodosUsuarioUseCase(usuarioRepositoryPort);
    }

}