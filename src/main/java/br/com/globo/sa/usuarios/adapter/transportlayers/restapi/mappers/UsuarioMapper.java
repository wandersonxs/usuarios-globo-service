package br.com.globo.sa.usuarios.adapter.transportlayers.restapi.mappers;

import br.com.globo.sa.usuarios.adapter.transportlayers.restapi.dto.request.UsuarioCreateRequest;
import br.com.globo.sa.usuarios.adapter.transportlayers.restapi.dto.response.UsuarioResponse;
import br.com.globo.sa.usuarios.internal.domain.Usuario;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {
    UsuarioResponse toResponse(Usuario usuario);
    List<UsuarioResponse> toResponse(List<Usuario> usuario);
    Usuario toDomain(UsuarioCreateRequest usuario);
}