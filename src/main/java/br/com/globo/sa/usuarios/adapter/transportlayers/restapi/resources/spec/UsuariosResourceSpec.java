package br.com.globo.sa.usuarios.adapter.transportlayers.restapi.resources.spec;

import br.com.globo.sa.usuarios.adapter.transportlayers.restapi.dto.request.UsuarioCreateRequest;
import br.com.globo.sa.usuarios.adapter.transportlayers.restapi.dto.response.UsuarioResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Usuários")
@RequestMapping(value = "/v1")
public interface UsuariosResourceSpec {

    @Operation(summary = "Criar usuário")
    @PostMapping(value = "/usuarios", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<UsuarioResponse> criar(@Valid @RequestBody UsuarioCreateRequest request);

    @Operation(summary = "Buscar usuário por id")
    @GetMapping(value = "/usuarios/{usuarioId}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<UsuarioResponse> buscarPorId(@PathVariable UUID usuarioId);

    @Operation(summary = "Buscar todos usuários")
    @GetMapping(value = "/usuarios", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<UsuarioResponse>> todos();

}