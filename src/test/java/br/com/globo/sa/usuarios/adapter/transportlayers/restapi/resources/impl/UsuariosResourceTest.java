package br.com.globo.sa.usuarios.adapter.transportlayers.restapi.resources.impl;

import br.com.globo.sa.usuarios.adapter.transportlayers.restapi.dto.request.UsuarioCreateRequest;
import br.com.globo.sa.usuarios.adapter.transportlayers.restapi.dto.response.UsuarioResponse;
import br.com.globo.sa.usuarios.adapter.transportlayers.restapi.handlers.ApiExceptionHandler;
import br.com.globo.sa.usuarios.adapter.transportlayers.restapi.mappers.UsuarioMapper;
import br.com.globo.sa.usuarios.internal.domain.Usuario;
import br.com.globo.sa.usuarios.internal.exceptions.BadRequestException;
import br.com.globo.sa.usuarios.internal.exceptions.ConflictException;
import br.com.globo.sa.usuarios.internal.exceptions.NotFoundException;
import br.com.globo.sa.usuarios.internal.usecases.BuscarTodosUsuarioUseCase;
import br.com.globo.sa.usuarios.internal.usecases.BuscarUsuarioUseCase;
import br.com.globo.sa.usuarios.internal.usecases.CriarUsuarioUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UsuariosResourceTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private CriarUsuarioUseCase criarUsuarioUseCase;
    private BuscarUsuarioUseCase buscarUsuarioUseCase;
    private BuscarTodosUsuarioUseCase buscarTodosUsuarioUseCase;
    private UsuarioMapper usuarioMapper;

    @BeforeEach
    void setUp() {
        // given
        this.criarUsuarioUseCase = mock(CriarUsuarioUseCase.class);
        this.buscarUsuarioUseCase = mock(BuscarUsuarioUseCase.class);
        this.usuarioMapper = mock(UsuarioMapper.class);

        var controller = new UsuariosResource(criarUsuarioUseCase, buscarUsuarioUseCase, buscarTodosUsuarioUseCase, usuarioMapper);

        this.objectMapper = new ObjectMapper();

        this.mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void givenRequestValida_whenCriar_thenRetorna201() throws Exception {
        var usuarioId = UUID.randomUUID();
        var request = new UsuarioCreateRequest("Alice", "alice@globo.com");

        var salvo = new Usuario(usuarioId, request.nome(), request.email());
        var response = new UsuarioResponse(usuarioId, request.nome(), request.email());

        stubToDomain(request);
        when(criarUsuarioUseCase.execute(any(Usuario.class))).thenReturn(salvo);
        when(usuarioMapper.toResponse(any(Usuario.class))).thenReturn(response);

        mockMvc.perform(post("/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(usuarioId.toString())))
                .andExpect(jsonPath("$.nome", is("Alice")))
                .andExpect(jsonPath("$.email", is("alice@globo.com")));
    }

    @Test
    void givenBodyNulo_whenCriar_thenRetorna400() throws Exception {
        mockMvc.perform(post("/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void givenNomeAusente_whenCriar_thenRetorna400ComMensagemDeValidacao() throws Exception {
        String json = """
                {
                  "email": "alice@globo.com"
                }
                """;

        mockMvc.perform(post("/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo", is("BAD_REQUEST")))
                .andExpect(jsonPath("$.mensagem", is("[nome] é obrigatório")));
    }

    @Test
    void givenNomeEmBranco_whenCriar_thenRetorna400ComErros() throws Exception {
        var request = new UsuarioCreateRequest("", "alice@globo.com");

        mockMvc.perform(post("/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo", is("BAD_REQUEST")))
                .andExpect(jsonPath("$.erros.nome", containsString("[nome] é obrigatório")));
    }

    @Test
    void givenEmailAusente_whenCriar_thenRetorna400ComMensagemDeValidacao() throws Exception {
        String json = """
                {
                  "nome": "Alice"
                }
                """;

        mockMvc.perform(post("/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo", is("BAD_REQUEST")))
                .andExpect(jsonPath("$.mensagem", is("[email] é obrigatório")));
    }

    @Test
    void givenEmailInvalido_whenCriar_thenRetorna400ComMensagemDeValidacao() throws Exception {
        var request = new UsuarioCreateRequest("Alice", "email-invalido");

        mockMvc.perform(post("/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo", is("BAD_REQUEST")))
                .andExpect(jsonPath("$.mensagem", is("[email] inválido")));
    }

    @Test
    void givenConflitoNoUseCase_whenCriar_thenRetorna409() throws Exception {
        var request = new UsuarioCreateRequest("Alice", "alice@globo.com");

        stubToDomain(request);
        when(criarUsuarioUseCase.execute(any(Usuario.class)))
                .thenThrow(new ConflictException("Já existe usuário cadastrado"));

        mockMvc.perform(post("/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo", is("CONFLICT")))
                .andExpect(jsonPath("$.mensagem", containsString("Já existe usuário cadastrado")));
    }

    @Test
    void givenBadRequestNoUseCase_whenCriar_thenRetorna400() throws Exception {

        var request = new UsuarioCreateRequest("Alice", "test-xpto");

        stubToDomain(request);
        when(criarUsuarioUseCase.execute(any(Usuario.class)))
                .thenThrow(new BadRequestException("[email] inválido"));

        mockMvc.perform(post("/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo", is("BAD_REQUEST")))
                .andExpect(jsonPath("$.mensagem", containsString("[email] inválido")));
    }

    @Test
    void givenIllegalArgumentNoUseCase_whenCriar_thenRetorna400() throws Exception {
        var request = new UsuarioCreateRequest("Alice", "alice@globo.com");

        stubToDomain(request);
        when(criarUsuarioUseCase.execute(any(Usuario.class)))
                .thenThrow(new IllegalArgumentException("Parâmetro inválido"));

        mockMvc.perform(post("/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo", is("BAD_REQUEST")))
                .andExpect(jsonPath("$.mensagem", containsString("Parâmetro inválido")));
    }

    @Test
    void givenUsuarioExistente_whenBuscarPorId_thenRetorna200() throws Exception {

        var usuarioId = UUID.randomUUID();
        var usuario = new Usuario(usuarioId, "Alice", "alice@globo.com");
        var response = new UsuarioResponse(usuarioId, "Alice", "alice@globo.com");

        when(buscarUsuarioUseCase.execute(usuarioId)).thenReturn(usuario);
        when(usuarioMapper.toResponse(usuario)).thenReturn(response);

        mockMvc.perform(get("/v1/usuarios/{usuarioId}", usuarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(usuarioId.toString())))
                .andExpect(jsonPath("$.nome", is("Alice")))
                .andExpect(jsonPath("$.email", is("alice@globo.com")));
    }

    @Test
    void givenUsuarioInexistente_whenBuscarPorId_thenRetorna404() throws Exception {
        var usuarioId = UUID.randomUUID();

        when(buscarUsuarioUseCase.execute(usuarioId))
                .thenThrow(new NotFoundException("Usuário não encontrado"));

        mockMvc.perform(get("/v1/usuarios/{usuarioId}", usuarioId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo", is("NOT_FOUND")))
                .andExpect(jsonPath("$.mensagem", containsString("Usuário não encontrado")));
    }

    @Test
    void givenUuidInvalido_whenBuscarPorId_thenRetorna400() throws Exception {
        mockMvc.perform(get("/v1/usuarios/{usuarioId}", "nao-e-uuid")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    private void stubToDomain(UsuarioCreateRequest request) {
        when(usuarioMapper.toDomain(any(UsuarioCreateRequest.class)))
                .thenReturn(new Usuario(null, request.nome(), request.email()));
    }
}