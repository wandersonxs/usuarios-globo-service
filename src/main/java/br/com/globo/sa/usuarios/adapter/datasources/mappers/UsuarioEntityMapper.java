package br.com.globo.sa.usuarios.adapter.datasources.mappers;

import br.com.globo.sa.usuarios.adapter.datasources.entities.UsuarioEntity;
import br.com.globo.sa.usuarios.internal.domain.Usuario;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UsuarioEntityMapper {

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