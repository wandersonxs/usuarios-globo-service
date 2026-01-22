package br.com.globo.sa.usuarios.adapter.transportlayers.restapi.dto.response;

import java.util.UUID;

public record UsuarioResponse(
        UUID id,
        String nome,
        String email
) {}