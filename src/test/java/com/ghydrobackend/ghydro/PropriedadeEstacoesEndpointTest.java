package com.ghydrobackend.ghydro;

import com.ghydrobackend.ghydro.model.EstacaoMetereologica;
import com.ghydrobackend.ghydro.model.Propriedade;
import com.ghydrobackend.ghydro.model.Proprietario;
import com.ghydrobackend.ghydro.model.Usuario;
import com.ghydrobackend.ghydro.model.enums.TipoEstacao;
import com.ghydrobackend.ghydro.model.enums.UserRole;
import com.ghydrobackend.ghydro.repository.EstacaoMetereologicaRepository;
import com.ghydrobackend.ghydro.repository.PropriedadeRepository;
import com.ghydrobackend.ghydro.repository.ProprietarioRepository;
import com.ghydrobackend.ghydro.repository.UsuarioRepository;
import com.ghydrobackend.ghydro.security.TokenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:propriedade-estacoes;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "debug=false",
        "logging.level.root=ERROR",
        "api.security.token.secret=test-only-stations-secret"
})
@AutoConfigureMockMvc
class PropriedadeEstacoesEndpointTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ProprietarioRepository proprietarios;

    @Autowired
    private PropriedadeRepository propriedades;

    @Autowired
    private EstacaoMetereologicaRepository estacoes;

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private TokenService tokenService;

    @Test
    @Transactional
    void devolveApenasReferenciasDaFazendaAutorizadaEmOrdemSemSegredos() throws Exception {
        Proprietario dono = proprietario("Dono da fazenda");
        Proprietario outroDono = proprietario("Outro dono");
        Usuario usuario = usuarios.save(new Usuario(null, "estacoes@example.com", "hash",
                UserRole.PRODUTOR, dono));

        EstacaoMetereologica primeira = estacao("Primeira", "-16.5", "-49.2");
        EstacaoMetereologica segunda = estacao("Segunda", "-17.0", "-50.0");
        EstacaoMetereologica alheia = estacao("Alheia", "-20.0", "-40.0");
        Propriedade fazenda = propriedade("Fazenda autorizada", dono, List.of(segunda, primeira));
        Propriedade semEstacoes = propriedade("Fazenda sem estacoes", dono, List.of());
        Propriedade outraFazenda = propriedade("Fazenda de outro produtor", outroDono, List.of(alheia));
        propriedades.flush();

        String rota = "/propriedade/" + fazenda.getId() + "/estacoes";
        mvc.perform(get(rota)).andExpect(status().is4xxClientError());

        String token = "Bearer " + tokenService.gerarToken(usuario);
        mvc.perform(get(rota).header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(primeira.getId()))
                .andExpect(jsonPath("$[0].nome").value("Primeira"))
                .andExpect(jsonPath("$[0].tipo").value("VIRTUAL"))
                .andExpect(jsonPath("$[0].latitude").value("-16.5"))
                .andExpect(jsonPath("$[0].longitude").value("-49.2"))
                .andExpect(jsonPath("$[0].apiKey").doesNotExist())
                .andExpect(jsonPath("$[0].leiturasClimaticas").doesNotExist())
                .andExpect(jsonPath("$[1].id").value(segunda.getId()));

        mvc.perform(get("/propriedade/" + semEstacoes.getId() + "/estacoes")
                        .header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mvc.perform(get("/propriedade/" + outraFazenda.getId() + "/estacoes")
                        .header("Authorization", token))
                .andExpect(status().isForbidden());
    }

    private Proprietario proprietario(String nome) {
        Proprietario proprietario = new Proprietario();
        proprietario.setNome(nome);
        return proprietarios.save(proprietario);
    }

    private EstacaoMetereologica estacao(String nome, String latitude, String longitude) {
        EstacaoMetereologica estacao = new EstacaoMetereologica();
        estacao.setNome(nome);
        estacao.setTipo(TipoEstacao.VIRTUAL);
        estacao.setLatitude(latitude);
        estacao.setLongitude(longitude);
        estacao.setApiKey("segredo-de-teste");
        return estacoes.save(estacao);
    }

    private Propriedade propriedade(String nome, Proprietario proprietario,
                                    List<EstacaoMetereologica> estacoesVinculadas) {
        Propriedade propriedade = new Propriedade();
        propriedade.setNome(nome);
        propriedade.setLocalizacao("Localizacao de teste");
        propriedade.setProprietario(proprietario);
        propriedade.setEstacoes(estacoesVinculadas);
        return propriedades.save(propriedade);
    }
}
