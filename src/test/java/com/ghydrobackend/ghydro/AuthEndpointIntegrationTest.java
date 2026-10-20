package com.ghydrobackend.ghydro;

import com.ghydrobackend.ghydro.model.Proprietario;
import com.ghydrobackend.ghydro.model.Usuario;
import com.ghydrobackend.ghydro.model.enums.UserRole;
import com.ghydrobackend.ghydro.repository.ProprietarioRepository;
import com.ghydrobackend.ghydro.repository.UsuarioRepository;
import com.ghydrobackend.ghydro.security.TokenService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:auth-endpoint;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "debug=false",
        "logging.level.root=ERROR",
        "api.security.token.secret=test-only-auth-endpoint-secret",
        "CORS_ORIGINS=http://localhost:8080,http://localhost:4200"
})
@AutoConfigureMockMvc
class AuthEndpointIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private ProprietarioRepository proprietarios;

    @Autowired
    private TokenService tokenService;

    @Test
    void perfilExigeTokenERetornaSomenteDadosPublicos() throws Exception {
        Proprietario proprietario = new Proprietario();
        proprietario.setNome("Ana Silva");
        proprietario.setCpf("12345678900");
        proprietario = proprietarios.save(proprietario);
        Usuario usuario = usuarios.save(new Usuario(null, "perfil@example.com", "hash-privado",
                UserRole.PRODUTOR, proprietario));

        mvc.perform(get("/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Sessão expirada. Entre novamente."));

        mvc.perform(get("/auth/me").header("Authorization", "Bearer token-invalido"))
                .andExpect(status().isUnauthorized());

        mvc.perform(get("/auth/me").header("Authorization", "Bearer " + tokenService.gerarToken(usuario)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(usuario.getId()))
                .andExpect(jsonPath("$.nome").value("Ana Silva"))
                .andExpect(jsonPath("$.email").value("perfil@example.com"))
                .andExpect(jsonPath("$.role").value("PRODUTOR"))
                .andExpect(jsonPath("$.cpf").value("12345678900"))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.proprietario").doesNotExist());
    }

    @Test
    void perfilConsultaVinculoLegadoDoProprietarioQuandoUsuarioNaoTemRelacaoDireta() throws Exception {
        Usuario usuario = usuarios.save(new Usuario(null, "legado@example.com", "hash-privado",
                UserRole.PRODUTOR, null));
        Proprietario proprietario = new Proprietario();
        proprietario.setNome("Produtor Legado");
        proprietario.setCpf("98765432100");
        proprietario.setUsuarioId(usuario.getId());
        proprietarios.save(proprietario);
        assertNotNull(proprietarios.findByUsuarioId(usuario.getId()).orElse(null));

        var resultado = mvc.perform(get("/auth/me")
                .header("Authorization", "Bearer " + tokenService.gerarToken(usuario))).andReturn();
        assertEquals(200, resultado.getResponse().getStatus());
        String perfil = resultado.getResponse().getContentAsString();
        assertEquals("Produtor Legado", JsonPath.read(perfil, "$.nome"));
        assertEquals("98765432100", JsonPath.read(perfil, "$.cpf"));
        assertEquals("PRODUTOR", JsonPath.read(perfil, "$.role"));
    }

    @Test
    void preflightDoFrontendLocalPermiteAutorizacao() throws Exception {
        mvc.perform(options("/auth/me")
                        .header("Origin", "http://localhost:8080")
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "Authorization,Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:8080"));
    }

    @Test
    void loginComSenhaIncorretaRetornaNaoAutorizado() throws Exception {
        usuarios.save(new Usuario(null, "senha-incorreta@example.com",
                new BCryptPasswordEncoder().encode("senhaCorreta123"), UserRole.PRODUTOR, null));

        mvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"senha-incorreta@example.com\",\"senha\":\"outraSenha123\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void cadastroPublicoIgnoraPerfilSolicitadoEPersisteNomeDoProdutor() throws Exception {
        for (String perfilSolicitado : List.of("ADMIN", "TECNICO")) {
            String email = "cadastro-" + perfilSolicitado.toLowerCase() + "@example.com";
            mvc.perform(post("/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"nome":"  Ana Silva  ","email":"  %s  ","senha":"senhaSegura123","role":"%s"}
                                    """.formatted(email.toUpperCase(), perfilSolicitado)))
                    .andExpect(status().isOk());

            Usuario usuario = (Usuario) usuarios.findByEmail(email);
            assertNotNull(usuario);
            assertEquals(UserRole.PRODUTOR, usuario.getRole());
            assertEquals("Ana Silva", usuario.getProprietario().getNome());
            assertTrue(new BCryptPasswordEncoder().matches("senhaSegura123", usuario.getSenha()));

            String token = JsonPath.read(mvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"email":"%s","senha":"senhaSegura123"}
                                    """.formatted(email)))
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString(), "$.token");

            mvc.perform(get("/auth/me").header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nome").value("Ana Silva"))
                    .andExpect(jsonPath("$.role").value("PRODUTOR"));
        }
    }

    @Test
    void cadastroValidaNomeESenhaSemCriarUsuario() throws Exception {
        mvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":" ","email":"cadastro-invalido@example.com","senha":"senhaSegura123","role":"ADMIN"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        mvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Ana Silva","email":"cadastro-invalido@example.com","senha":"curta","role":"ADMIN"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        assertNull(usuarios.findByEmail("cadastro-invalido@example.com"));
    }
}
