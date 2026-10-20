package com.ghydrobackend.ghydro;

import com.ghydrobackend.ghydro.controller.AuthController;
import com.ghydrobackend.ghydro.dto.MeResponseDTO;
import com.ghydrobackend.ghydro.model.Proprietario;
import com.ghydrobackend.ghydro.model.Usuario;
import com.ghydrobackend.ghydro.model.enums.UserRole;
import com.ghydrobackend.ghydro.repository.ProprietarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthControllerProfileTest {

    private final AuthController controller = new AuthController();

    @Test
    void perfilUsaNomeECpfDoProprietarioSemExporSenha() {
        Proprietario proprietario = new Proprietario();
        proprietario.setNome("Ana Silva");
        proprietario.setCpf("12345678900");
        Usuario usuario = new Usuario(7L, "ana@example.com", "hash-privado", UserRole.PRODUTOR, proprietario);

        MeResponseDTO perfil = controller.me(usuario).getBody();

        assertEquals(7L, perfil.id());
        assertEquals("Ana Silva", perfil.nome());
        assertEquals("ana@example.com", perfil.email());
        assertEquals(UserRole.PRODUTOR, perfil.role());
        assertEquals("12345678900", perfil.cpf());
        assertEquals(Set.of("id", "nome", "email", "role", "cpf"),
                Arrays.stream(MeResponseDTO.class.getRecordComponents())
                        .map(component -> component.getName())
                        .collect(Collectors.toSet()));
    }

    @Test
    void perfilSemNomeDeProprietarioUsaEmail() {
        Proprietario proprietario = new Proprietario();
        proprietario.setNome("  ");
        Usuario usuario = new Usuario(8L, "sem-nome@example.com", "hash-privado", UserRole.PRODUTOR, proprietario);

        MeResponseDTO perfil = controller.me(usuario).getBody();

        assertEquals("sem-nome@example.com", perfil.nome());
        assertNull(perfil.cpf());
    }

    @Test
    void perfilSemProprietarioUsaEmail() {
        Usuario usuario = new Usuario(9L, "tecnico@example.com", "hash-privado", UserRole.TECNICO, null);
        ProprietarioRepository proprietarios = mock(ProprietarioRepository.class);
        when(proprietarios.findByUsuarioId(9L)).thenReturn(Optional.empty());
        ReflectionTestUtils.setField(controller, "proprietarioRepository", proprietarios);

        MeResponseDTO perfil = controller.me(usuario).getBody();

        assertEquals("tecnico@example.com", perfil.nome());
        assertNull(perfil.cpf());
    }
}
