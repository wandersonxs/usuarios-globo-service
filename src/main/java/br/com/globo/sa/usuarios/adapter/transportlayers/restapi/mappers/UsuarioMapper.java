package br.com.globo.sa.usuarios.adapter.transportlayers.restapi.mappers;

import br.com.globo.sa.usuarios.adapter.transportlayers.restapi.dto.request.UsuarioCreateRequest;
import br.com.globo.sa.usuarios.adapter.transportlayers.restapi.dto.response.UsuarioResponse;
import br.com.globo.sa.usuarios.internal.domain.Usuario;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {
    UsuarioResponse toResponse(Usuario usuario);
    Usuario toDomain(UsuarioCreateRequest usuario);
}