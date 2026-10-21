package com.ghydrobackend.ghydro;

import com.ghydrobackend.ghydro.controller.AuthController;
import com.ghydrobackend.ghydro.model.Proprietario;
import com.ghydrobackend.ghydro.model.Usuario;
import com.ghydrobackend.ghydro.model.enums.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthProfileControllerTest {
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new AuthController()).build();
    }

    @Test
    void returnsOnlyPublicProfileOfAuthenticatedProducer() throws Exception {
        Proprietario proprietario = new Proprietario();
        proprietario.setNome("Produtora Maria");
        proprietario.setCpf("00000000000");
        Usuario usuario = usuario(UserRole.PRODUTOR, proprietario);

        mvc.perform(get("/auth/me").principal(authentication(usuario)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.id").value(12))
                .andExpect(jsonPath("$.nome").value("Produtora Maria"))
                .andExpect(jsonPath("$.email").value("maria@example.com"))
                .andExpect(jsonPath("$.role").value("PRODUTOR"))
                .andExpect(jsonPath("$.cpf").value("00000000000"))
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.token").doesNotExist())
                .andExpect(jsonPath("$.proprietario").doesNotExist());
    }

    @Test
    void usesEmailWhenStaffHasNoProprietario() throws Exception {
        Usuario usuario = usuario(UserRole.TECNICO, null);

        mvc.perform(get("/auth/me").principal(authentication(usuario)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("maria@example.com"))
                .andExpect(jsonPath("$.role").value("TECNICO"))
                .andExpect(jsonPath("$.length()").value(5));
    }

    @Test
    void usesEmailWhenLinkedNameIsBlank() throws Exception {
        Proprietario proprietario = new Proprietario();
        proprietario.setNome("  ");
        Usuario usuario = usuario(UserRole.PRODUTOR, proprietario);

        mvc.perform(get("/auth/me").principal(authentication(usuario)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("maria@example.com"));
    }

    private Usuario usuario(UserRole role, Proprietario proprietario) {
        Usuario usuario = new Usuario();
        usuario.setId(12L);
        usuario.setEmail("maria@example.com");
        usuario.setRole(role);
        usuario.setProprietario(proprietario);
        return usuario;
    }

    private UsernamePasswordAuthenticationToken authentication(Usuario usuario) {
        return new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities());
    }
}
