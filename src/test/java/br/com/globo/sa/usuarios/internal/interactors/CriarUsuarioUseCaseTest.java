package br.com.globo.sa.usuarios.internal.interactors;

import br.com.globo.sa.usuarios.internal.domain.Usuario;
import br.com.globo.sa.usuarios.internal.exceptions.ConflictException;
import br.com.globo.sa.usuarios.internal.repositories.UsuarioRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class CriarUsuarioUseCaseTest {

    @Mock
    UsuarioRepositoryPort usuarioRepositoryPort;

    @InjectMocks
    CriarUsuarioUseCase useCase;

    @Captor
    ArgumentCaptor<Usuario> usuarioCaptor;

    @Test
    @DisplayName("Dado e-mail inexistente quando criar usuário então deve cadastrar com sucesso")
    void givenEmailInexistenteWhenCriarUsuarioThenCreateUser() {
        UUID usuarioId = UUID.randomUUID();
        String nome = "Alice";
        String email = "alice@globo.com";

        given(usuarioRepositoryPort.buscarPorEmail(email))
                .willReturn(Optional.empty());

        given(usuarioRepositoryPort.salvar(any(Usuario.class)))
                .willReturn(new Usuario(usuarioId, nome, email));

        Usuario usuarioSalvo = useCase.execute(new Usuario(null, nome, email));

        then(usuarioRepositoryPort).should().salvar(usuarioCaptor.capture());

        var enviado = usuarioCaptor.getValue();
        assertThat(enviado.id()).isNull();
        assertThat(enviado.nome()).isEqualTo(nome);
        assertThat(enviado.email()).isEqualTo(email);

        assertThat(usuarioSalvo.id()).isEqualTo(usuarioId);
        assertThat(usuarioSalvo.nome()).isEqualTo(nome);
        assertThat(usuarioSalvo.email()).isEqualTo(email);
    }

    @ParameterizedTest
    @MethodSource("nomesInvalidos")
    @DisplayName("Dado nome inválido quando criar usuário então deve lançar IllegalArgumentException")
    void givenNomeInvalidoWhenCriarUsuarioThenLancarIllegalArgumentException(String nomeInvalido) {
        String email = "alice@globo.com";

        assertThatThrownBy(() -> useCase.execute(new Usuario(null, nomeInvalido, email)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Nome é obrigatório");

        then(usuarioRepositoryPort).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("Dado e-mail existente quando criar usuário então deve lançar ConflictException")
    void givenEmailExistenteWhenCriarUsuarioThenLancarConflictException() {
        String nome = "Alice";
        String email = "alice@globo.com";
        UUID usuarioId = UUID.randomUUID();

        given(usuarioRepositoryPort.buscarPorEmail(email))
                .willReturn(Optional.of(new Usuario(usuarioId, "Outra", email)));

        assertThatThrownBy(() -> useCase.execute(new Usuario(null, nome, email)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Já existe usuário cadastrado");

        then(usuarioRepositoryPort).should(never()).salvar(any());
    }

    static Stream<String> nomesInvalidos() {
        return Stream.of(null, "", " ", "   ", "\t", "\n");
    }
}