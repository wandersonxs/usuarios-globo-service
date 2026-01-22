package br.com.globo.sa.usuarios.internal.domain;

import java.util.UUID;

public record Usuario(
        UUID id,
        String nome,
        String email
) {}