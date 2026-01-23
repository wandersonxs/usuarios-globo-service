package br.com.globo.sa.usuarios.adapter.transportlayers.restapi.resources.impl;

import br.com.globo.sa.usuarios.adapter.transportlayers.restapi.dto.request.UsuarioCreateRequest;
import br.com.globo.sa.usuarios.adapter.transportlayers.restapi.dto.response.UsuarioResponse;
import br.com.globo.sa.usuarios.adapter.transportlayers.restapi.mappers.UsuarioMapper;
import br.com.globo.sa.usuarios.adapter.transportlayers.restapi.resources.spec.UsuariosResourceSpec;
import br.com.globo.sa.usuarios.internal.usecases.BuscarTodosUsuarioUseCase;
import br.com.globo.sa.usuarios.internal.usecases.BuscarUsuarioUseCase;
import br.com.globo.sa.usuarios.internal.usecases.CriarUsuarioUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class UsuariosResource implements UsuariosResourceSpec {

    private final CriarUsuarioUseCase criarUsuarioUseCase;
    private final BuscarUsuarioUseCase buscarUsuarioUseCase;
    private final BuscarTodosUsuarioUseCase buscarTodosUsuarioUseCase;
    private final UsuarioMapper usuarioMapper;

    public UsuariosResource(
            CriarUsuarioUseCase criarUsuarioUseCase,
            BuscarUsuarioUseCase buscarUsuarioUseCase,
            BuscarTodosUsuarioUseCase buscarTodosUsuarioUseCase,
            UsuarioMapper usuarioMapper
    ) {
        this.criarUsuarioUseCase = criarUsuarioUseCase;
        this.buscarUsuarioUseCase = buscarUsuarioUseCase;
        this.buscarTodosUsuarioUseCase = buscarTodosUsuarioUseCase;
        this.usuarioMapper = usuarioMapper;
    }

    @Override
    public ResponseEntity<UsuarioResponse> criar(UsuarioCreateRequest request) {
        var salvo = criarUsuarioUseCase.execute(usuarioMapper.toDomain(request));
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(usuarioMapper.toResponse(salvo));
    }

    @Override
    public ResponseEntity<UsuarioResponse> buscarPorId(UUID usuarioId) {
        var usuario = buscarUsuarioUseCase.execute(usuarioId);
        return ResponseEntity.ok(usuarioMapper.toResponse(usuario));
    }

    @Override
    public ResponseEntity<List<UsuarioResponse>> todos() {
        var usuarios = buscarTodosUsuarioUseCase.execute();
        return ResponseEntity.ok(usuarioMapper.toResponse(usuarios));
    }
}