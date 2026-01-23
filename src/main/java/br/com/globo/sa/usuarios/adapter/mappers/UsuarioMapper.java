package br.com.globo.sa.usuarios.adapter.mappers;

import br.com.globo.sa.usuarios.adapter.datasources.entities.UsuarioEntity;
import br.com.globo.sa.usuarios.adapter.transportlayers.restapi.dto.request.UsuarioCreateRequest;
import br.com.globo.sa.usuarios.adapter.transportlayers.restapi.dto.response.UsuarioResponse;
import br.com.globo.sa.usuarios.internal.domain.Usuario;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    UsuarioResponse toResponse(Usuario usuario);

    List<UsuarioResponse> toResponse(List<Usuario> usuario);

    Usuario toDomain(UsuarioCreateRequest usuario);

    @Mapping(target = "id", ignore = true)
    UsuarioEntity toEntitySemId(Usuario usuario);

    Usuario toDomain(UsuarioEntity entity);

    @AfterMapping
    default void preencherIdSeExistir(Usuario usuario, @MappingTarget UsuarioEntity entity) {
        if (usuario.id() != null) {
            entity.setId(usuario.id());
        }
    }
}