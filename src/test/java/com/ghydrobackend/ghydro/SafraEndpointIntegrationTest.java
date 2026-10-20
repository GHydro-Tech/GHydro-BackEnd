package com.ghydrobackend.ghydro;

import com.ghydrobackend.ghydro.model.Cultura;
import com.ghydrobackend.ghydro.model.Plantio;
import com.ghydrobackend.ghydro.model.Propriedade;
import com.ghydrobackend.ghydro.model.Proprietario;
import com.ghydrobackend.ghydro.model.Setor;
import com.ghydrobackend.ghydro.model.Usuario;
import com.ghydrobackend.ghydro.model.enums.StatusPlantio;
import com.ghydrobackend.ghydro.model.enums.UserRole;
import com.ghydrobackend.ghydro.repository.CulturaRepository;
import com.ghydrobackend.ghydro.repository.PlantioRepository;
import com.ghydrobackend.ghydro.repository.PropriedadeRepository;
import com.ghydrobackend.ghydro.repository.ProprietarioRepository;
import com.ghydrobackend.ghydro.repository.SetorRepository;
import com.ghydrobackend.ghydro.repository.UsuarioRepository;
import com.ghydrobackend.ghydro.security.TokenService;
import com.ghydrobackend.ghydro.service.PlantioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:safra-endpoint;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "debug=false",
        "logging.level.root=ERROR",
        "api.security.token.secret=test-only-safra-endpoint-secret"
})
@AutoConfigureMockMvc
@Transactional
class SafraEndpointIntegrationTest {
    @Autowired private MockMvc mvc;
    @Autowired private ProprietarioRepository proprietarios;
    @Autowired private PropriedadeRepository propriedades;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private SetorRepository setores;
    @Autowired private PlantioRepository plantios;
    @Autowired private CulturaRepository culturas;
    @Autowired private TokenService tokenService;
    @Autowired private PlantioService plantioService;

    @Test
    void produtorVeSomenteSuaFazendaEIdsManipuladosSaoRejeitados() throws Exception {
        Usuario ana = usuario("ana-safra@example.com", "Ana");
        Usuario bia = usuario("bia-safra@example.com", "Bia");
        Propriedade fazendaAna = fazenda(ana, "Fazenda Ana");
        Propriedade fazendaBia = fazenda(bia, "Fazenda Bia");
        Setor setorAna = setor(fazendaAna, "Setor Ana");
        Setor setorBia = setor(fazendaBia, "Setor Bia");
        Cultura cultura = cultura("Milho");
        Plantio plantioAna = plantio(setorAna, cultura, LocalDate.now().minusDays(30),
                StatusPlantio.EM_ANDAMENTO);
        plantio(setorBia, cultura, LocalDate.now().minusDays(20), StatusPlantio.EM_ANDAMENTO);
        String token = tokenService.gerarToken(ana);

        mvc.perform(get("/propriedade").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(fazendaAna.getId()))
                .andExpect(jsonPath("$[1]").doesNotExist());
        mvc.perform(get("/setor").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(setorAna.getId()))
                .andExpect(jsonPath("$[1]").doesNotExist());
        mvc.perform(get("/plantio").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(plantioAna.getId()))
                .andExpect(jsonPath("$[1]").doesNotExist());
        mvc.perform(get("/plantio/{id}", plantioAna.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(plantioAna.getId()));
        Long plantioBiaId = plantios.findAllBySetorIdOrderByDataPlantioDescIdDesc(setorBia.getId())
                .getFirst().getId();
        mvc.perform(get("/plantio/{id}", plantioBiaId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mvc.perform(get("/propriedade/{id}/safras/setores", fazendaAna.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(setorAna.getId()))
                .andExpect(jsonPath("$[0].status").value("SAFRA_ATIVA"))
                .andExpect(jsonPath("$[1]").doesNotExist());
        mvc.perform(get("/propriedade/{id}/safras/setores", fazendaBia.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mvc.perform(get("/propriedade/{id}/safras/setores/{setorId}/historico",
                        fazendaAna.getId(), setorBia.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
        mvc.perform(post("/propriedade/{id}/safras/setores/{setorId}/plantios",
                        fazendaBia.getId(), setorBia.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"culturaId\":" + cultura.getId() +
                                ",\"dataPlantio\":\"" + LocalDate.now().minusDays(20) + "\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(put("/setor/{id}", setorAna.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/setor/{id}/", setorAna.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void produtorSemProprietarioVinculadoNaoRecebeDados() throws Exception {
        Usuario dono = usuario("dono-sem-vinculo@example.com", "Dono");
        Propriedade fazenda = fazenda(dono, "Fazenda do dono");
        Usuario semVinculo = usuarios.save(new Usuario(null, "sem-vinculo@example.com",
                "hash-teste", UserRole.PRODUTOR, null));
        String token = tokenService.gerarToken(semVinculo);

        mvc.perform(get("/propriedade").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        mvc.perform(get("/setor").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        mvc.perform(get("/plantio").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        mvc.perform(get("/propriedade/{id}/safras/setores", fazenda.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void produtorComVinculoInversoLegadoAcessaSuaSafra() throws Exception {
        Usuario legado = usuarios.save(new Usuario(null, "legado-safra@example.com",
                "hash-teste", UserRole.PRODUTOR, null));
        Proprietario dono = new Proprietario();
        dono.setNome("Produtor legado");
        dono.setUsuarioId(legado.getId());
        dono = proprietarios.save(dono);
        Propriedade fazenda = new Propriedade();
        fazenda.setNome("Fazenda do legado");
        fazenda.setLocalizacao("Localização teste");
        fazenda.setProprietario(dono);
        fazenda = propriedades.save(fazenda);
        Setor setor = setor(fazenda, "Setor legado");
        Plantio plantio = plantio(setor, cultura("Milho"), LocalDate.now().minusDays(7),
                StatusPlantio.EM_ANDAMENTO);
        String token = tokenService.gerarToken(legado);

        mvc.perform(get("/setor").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(setor.getId()))
                .andExpect(jsonPath("$[1]").doesNotExist());
        mvc.perform(get("/plantio").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(plantio.getId()))
                .andExpect(jsonPath("$[1]").doesNotExist());
        mvc.perform(get("/propriedade/{id}/safras/setores", fazenda.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("SAFRA_ATIVA"))
                .andExpect(jsonPath("$[0].plantioAtivo.id").value(plantio.getId()));
    }

    @Test
    void historicoExibeDataRealLegada() throws Exception {
        Usuario produtor = usuario("historico-legado@example.com", "Produtor");
        Propriedade fazenda = fazenda(produtor, "Fazenda histórica");
        Setor setor = setor(fazenda, "Setor histórico");
        Plantio plantio = plantio(setor, cultura("Soja"), LocalDate.now().minusDays(60),
                StatusPlantio.CONCLUIDO);
        plantio.setDataColheitaReal(LocalDate.now().minusDays(30));
        plantios.save(plantio);
        String token = tokenService.gerarToken(produtor);

        mvc.perform(get("/propriedade/{id}/safras/setores/{setorId}/historico",
                        fazenda.getId(), setor.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].dataColheita").value(plantio.getDataColheitaReal().toString()));
    }

    @Test
    void colheitaLegadaNaoPodeSerRegistradaNovamenteMesmoComStatusAtivo() throws Exception {
        Usuario produtor = usuario("colheita-legada@example.com", "Produtor");
        Propriedade fazenda = fazenda(produtor, "Fazenda legada");
        Setor setor = setor(fazenda, "Setor legado");
        Plantio plantio = plantio(setor, cultura("Milho"), LocalDate.now().minusDays(30),
                StatusPlantio.EM_ANDAMENTO);
        plantio.setDataColheitaReal(LocalDate.now().minusDays(10));
        plantios.save(plantio);
        String token = tokenService.gerarToken(produtor);

        mvc.perform(post("/propriedade/{id}/safras/setores/{setorId}/plantios/{plantioId}/colheita",
                        fazenda.getId(), setor.getId(), plantio.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dataColheita\":\"" + LocalDate.now().minusDays(5) + "\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void plantioLegadoSemDataRetornaErroControladoNaColheita() throws Exception {
        Usuario produtor = usuario("sem-data-safra@example.com", "Produtor");
        Propriedade fazenda = fazenda(produtor, "Fazenda sem data");
        Setor setor = setor(fazenda, "Setor sem data");
        Plantio plantio = plantio(setor, cultura("Soja"), null, StatusPlantio.EM_ANDAMENTO);
        String token = tokenService.gerarToken(produtor);

        mvc.perform(post("/propriedade/{id}/safras/setores/{setorId}/plantios/{plantioId}/colheita",
                        fazenda.getId(), setor.getId(), plantio.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dataColheita\":\"" + LocalDate.now() + "\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "O plantio não possui data de início. Solicite a correção do cadastro no sistema web."));
    }

    @Test
    void plantioColheitaEHistoricoPersistemComValidacaoDeDuplicidade() throws Exception {
        Usuario produtor = usuario("colheita-safra@example.com", "Produtor");
        Propriedade fazenda = fazenda(produtor, "Fazenda teste");
        Setor setor = setor(fazenda, "Setor Norte");
        Cultura cultura = cultura("Soja");
        String token = tokenService.gerarToken(produtor);
        String caminho = "/propriedade/" + fazenda.getId() + "/safras/setores/" + setor.getId();
        LocalDate dataPlantio = LocalDate.now().minusDays(20);
        LocalDate dataColheita = LocalDate.now().minusDays(10);
        LocalDate segundoPlantio = LocalDate.now().minusDays(5);
        String novoPlantio = "{\"culturaId\":" + cultura.getId() +
                ",\"dataPlantio\":\"" + dataPlantio +
                "\",\"dataColheitaEstimada\":\"" + LocalDate.now().plusDays(5) + "\"}";

        mvc.perform(post(caminho + "/plantios")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(novoPlantio))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statusPlantio").value("EM_ANDAMENTO"))
                .andExpect(jsonPath("$.culturaNome").value("Soja"));
        Long plantioId = plantios.findAllBySetorIdOrderByDataPlantioDescIdDesc(setor.getId()).getFirst().getId();

        mvc.perform(post(caminho + "/plantios")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(novoPlantio))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("O setor já possui um plantio ativo."));
        mvc.perform(get("/propriedade/{id}/safras/setores", fazenda.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("SAFRA_ATIVA"))
                .andExpect(jsonPath("$[0].plantioAtivo.id").value(plantioId));

        String colheita = "{\"dataColheita\":\"" + dataColheita + "\"}";
        mvc.perform(post(caminho + "/plantios/" + plantioId + "/colheita")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(colheita))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statusPlantio").value("CONCLUIDO"))
                .andExpect(jsonPath("$.dataColheita").value(dataColheita.toString()));
        org.junit.jupiter.api.Assertions.assertEquals(dataColheita,
                plantios.findById(plantioId).orElseThrow().getDataColheitaReal());
        mvc.perform(post(caminho + "/plantios/" + plantioId + "/colheita")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(colheita))
                .andExpect(status().isConflict());
        mvc.perform(get("/propriedade/{id}/safras/setores", fazenda.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("EM_DESCANSO"));
        mvc.perform(get(caminho + "/historico").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(plantioId))
                .andExpect(jsonPath("$[0].dataColheita").value(dataColheita.toString()));

        String segundo = "{\"culturaId\":" + cultura.getId() +
                ",\"dataPlantio\":\"" + segundoPlantio + "\"}";
        mvc.perform(post(caminho + "/plantios")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(segundo))
                .andExpect(status().isCreated());
        mvc.perform(get(caminho + "/historico").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].dataPlantio").value(segundoPlantio.toString()))
                .andExpect(jsonPath("$[0].dataColheita").doesNotExist())
                .andExpect(jsonPath("$[1].id").value(plantioId));
    }

    @Test
    void colheitaInvalidaEPlantioDeOutroSetorNaoAlteramDados() throws Exception {
        Usuario produtor = usuario("invalido-safra@example.com", "Produtor");
        Propriedade fazenda = fazenda(produtor, "Fazenda validação");
        Setor origem = setor(fazenda, "Origem");
        Setor outro = setor(fazenda, "Outro");
        Cultura cultura = cultura("Milho");
        Plantio plantio = plantio(origem, cultura, LocalDate.now().minusDays(20), StatusPlantio.EM_ANDAMENTO);
        String token = tokenService.gerarToken(produtor);
        String caminho = "/propriedade/" + fazenda.getId() + "/safras/setores/" + outro.getId() +
                "/plantios/" + plantio.getId() + "/colheita";
        String dados = "{\"dataColheita\":\"" + LocalDate.now().minusDays(10) + "\"}";

        mvc.perform(post(caminho).header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(dados))
                .andExpect(status().isNotFound());
        mvc.perform(post("/propriedade/" + fazenda.getId() + "/safras/setores/" + origem.getId() +
                        "/plantios/" + plantio.getId() + "/colheita")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        Plantio duplicadoPelaRotaAntiga = new Plantio();
        duplicadoPelaRotaAntiga.setSetor(origem);
        duplicadoPelaRotaAntiga.setCultura(cultura);
        duplicadoPelaRotaAntiga.setDataPlantio(LocalDate.now().minusDays(1));
        duplicadoPelaRotaAntiga.setStatusPlantio(StatusPlantio.EM_ANDAMENTO);
        assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> plantioService.salvarPlantio(duplicadoPelaRotaAntiga));
    }

    private Usuario usuario(String email, String nome) {
        Proprietario proprietario = new Proprietario();
        proprietario.setNome(nome);
        proprietario = proprietarios.save(proprietario);
        return usuarios.save(new Usuario(null, email, "hash-teste", UserRole.PRODUTOR, proprietario));
    }

    private Propriedade fazenda(Usuario usuario, String nome) {
        Propriedade propriedade = new Propriedade();
        propriedade.setNome(nome);
        propriedade.setLocalizacao("Localização teste");
        propriedade.setProprietario(usuario.getProprietario());
        return propriedades.save(propriedade);
    }

    private Setor setor(Propriedade propriedade, String nome) {
        Setor setor = new Setor();
        setor.setNome(nome);
        setor.setPropriedade(propriedade);
        return setores.save(setor);
    }

    private Cultura cultura(String nome) {
        Cultura cultura = new Cultura();
        cultura.setNomePopular(nome);
        cultura.setVariedade("Teste");
        return culturas.save(cultura);
    }

    private Plantio plantio(Setor setor, Cultura cultura, LocalDate data, StatusPlantio status) {
        Plantio plantio = new Plantio();
        plantio.setSetor(setor);
        plantio.setCultura(cultura);
        plantio.setDataPlantio(data);
        plantio.setStatusPlantio(status);
        return plantios.save(plantio);
    }
}
