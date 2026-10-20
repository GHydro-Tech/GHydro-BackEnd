package com.ghydrobackend.ghydro;

import com.ghydrobackend.ghydro.model.*;
import com.ghydrobackend.ghydro.model.enums.*;
import com.ghydrobackend.ghydro.repository.*;
import com.ghydrobackend.ghydro.security.TokenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:producer-resource-scope;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "debug=false",
        "logging.level.root=ERROR",
        "api.security.token.secret=test-only-producer-scope-secret"
})
@AutoConfigureMockMvc
@Transactional
class ProducerResourceScopeIntegrationTest {
    @Autowired private MockMvc mvc;
    @Autowired private TokenService tokenService;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private ProprietarioRepository proprietarios;
    @Autowired private PropriedadeRepository propriedades;
    @Autowired private TipoSoloRepository solos;
    @Autowired private SetorRepository setores;
    @Autowired private CulturaRepository culturas;
    @Autowired private PlantioRepository plantios;
    @Autowired private DispositivoIrrigacaoRepository dispositivos;
    @Autowired private SensorRepository sensores;
    @Autowired private LeituraSensorRepository leiturasSensor;
    @Autowired private EstacaoMetereologicaRepository estacoes;
    @Autowired private LeituraClimaticaRepository leiturasClimaticas;
    @Autowired private RecomendacaoRepository recomendacoes;
    @Autowired private ExecucaoManejoRepository execucoes;
    @Autowired private ConfiguracaoCustoRepository custos;

    @Test
    void produtorRecebeSomenteRecursosDasPropriasFazendas() throws Exception {
        Fixture propria = fixture("propria", false);
        fixture("alheia", false);
        String token = token(propria.usuario());

        assertSingle("/propriedade", token, propria.propriedade().getId());
        assertSingle("/proprietario", token, propria.proprietario().getId());
        assertSingle("/tipoSolo", token, propria.solo().getId());
        assertSingle("/dispositivoIrrigacao", token, propria.dispositivo().getId());
        assertSingle("/sensor", token, propria.sensor().getId());
        assertSingle("/leituraSensor", token, propria.leituraSensor().getId());
        assertSingle("/recomendacao", token, propria.recomendacao().getId());
        assertSingle("/execucaoManejo", token, propria.execucao().getId());
        assertSingle("/configuracaoCusto", token, propria.custo().getId());
        assertSingle("/estacaoMetereologica", token, propria.estacao().getId());
        assertSingle("/leituraClimatica", token, propria.leituraClimatica().getId());
        mvc.perform(get("/estacaoMetereologica").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].apiKey").doesNotExist())
                .andExpect(jsonPath("$[0].leiturasClimaticas").doesNotExist());
    }

    @Test
    void vinculoLegadoInversoTambemAutorizaSomenteAFazendaAssociada() throws Exception {
        Fixture legada = fixture("legada", true);
        Fixture alheia = fixture("outra", false);
        String token = token(legada.usuario());

        assertSingle("/propriedade", token, legada.propriedade().getId());
        assertSingle("/dispositivoIrrigacao", token, legada.dispositivo().getId());
        assertSingle("/sensor", token, legada.sensor().getId());
        mvc.perform(get("/propriedade/{id}/estacoes", alheia.propriedade().getId())
                        .header("Authorization", token))
                .andExpect(status().isForbidden());
    }

    @Test
    void produtorNaoPodeAlterarRecursosGenericosComIdsManipulados() throws Exception {
        Fixture propria = fixture("propria-escrita", false);
        Fixture alheia = fixture("alheia-escrita", false);
        String token = token(propria.usuario());

        for (String caminho : List.of("/proprietario", "/tipoSolo", "/recomendacao",
                "/execucaoManejo", "/leituraSensor", "/leituraClimatica")) {
            mvc.perform(post(caminho).header("Authorization", token)
                            .contentType(MediaType.APPLICATION_JSON).content("{}"))
                    .andExpect(status().isForbidden());
        }
        mvc.perform(put("/recomendacao/{id}", alheia.recomendacao().getId())
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/proprietario/{id}/", alheia.proprietario().getId())
                        .header("Authorization", token))
                .andExpect(status().isForbidden());
    }

    @Test
    void preflightRespeitaListaGlobalDeOrigens() throws Exception {
        mvc.perform(options("/propriedade")
                        .header("Origin", "http://localhost:8080")
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "Authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:8080"));
        mvc.perform(options("/propriedade")
                        .header("Origin", "https://origem-nao-autorizada.example")
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "Authorization"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    private void assertSingle(String path, String token, Long expectedId) throws Exception {
        mvc.perform(get(path).header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(expectedId));
    }

    private String token(Usuario usuario) {
        return "Bearer " + tokenService.gerarToken(usuario);
    }

    private Fixture fixture(String nome, boolean vinculoInverso) {
        Proprietario proprietario = new Proprietario();
        proprietario.setNome("Proprietario " + nome);
        proprietario.setCpf(nome);
        proprietario = proprietarios.save(proprietario);

        Usuario usuario = usuarios.save(new Usuario(null, nome + "@example.com", "hash-teste",
                UserRole.PRODUTOR, vinculoInverso ? null : proprietario));
        if (vinculoInverso) {
            proprietario.setUsuarioId(usuario.getId());
            proprietario = proprietarios.saveAndFlush(proprietario);
        }

        EstacaoMetereologica estacao = new EstacaoMetereologica();
        estacao.setNome("Estacao " + nome);
        estacao.setTipo(TipoEstacao.VIRTUAL);
        estacao.setLatitude("-16.0");
        estacao.setLongitude("-49.0");
        estacao.setApiKey("segredo-de-teste");
        estacao = estacoes.save(estacao);

        Propriedade propriedade = new Propriedade();
        propriedade.setNome("Fazenda " + nome);
        propriedade.setLocalizacao("Local " + nome);
        propriedade.setProprietario(proprietario);
        propriedade.setEstacoes(List.of(estacao));
        propriedade = propriedades.saveAndFlush(propriedade);

        TipoSolo solo = new TipoSolo();
        solo.setDescricao("Solo " + nome);
        solo = solos.save(solo);

        Setor setor = new Setor();
        setor.setNome("Setor " + nome);
        setor.setPropriedade(propriedade);
        setor.setTipoSolo(solo);
        setor = setores.save(setor);

        Cultura cultura = new Cultura();
        cultura.setNomePopular("Milho");
        cultura = culturas.save(cultura);

        Plantio plantio = new Plantio();
        plantio.setCultura(cultura);
        plantio.setSetor(setor);
        plantio.setDataPlantio(LocalDate.now().minusDays(10));
        plantio.setStatusPlantio(StatusPlantio.EM_ANDAMENTO);
        plantio = plantios.save(plantio);

        DispositivoIrrigacao dispositivo = new DispositivoIrrigacao();
        dispositivo.setNome("Dispositivo " + nome);
        dispositivo.setSetor(setor);
        dispositivo.setTipoDispositivo(TipoDispositivo.GOTEJAMENTO);
        dispositivo = dispositivos.save(dispositivo);

        Sensor sensor = new Sensor();
        sensor.setSetor(setor);
        sensor.setStatus(StatusSensor.ATIVO);
        sensor.setTipos(List.of(TipoSensor.UMIDADE));
        sensor.setDataInstalacao(LocalDateTime.now().minusDays(1));
        sensor = sensores.save(sensor);

        LeituraSensor leituraSensor = new LeituraSensor();
        leituraSensor.setSensor(sensor);
        leituraSensor.setTimestamp(LocalDateTime.now().minusHours(1));
        leituraSensor.setValorBruto(40);
        leituraSensor.setValorTratado(40);
        leituraSensor.setUnidadeMedida(UnidadeMedida.PORCENTAGEM);
        leituraSensor = leiturasSensor.save(leituraSensor);

        Recomendacao recomendacao = new Recomendacao();
        recomendacao.setPlantio(plantio);
        recomendacao.setStatus(StatusRecomendacao.PENDENTE);
        recomendacao.setTipoAcao(TipoAcao.IRRIGACAO);
        recomendacao = recomendacoes.save(recomendacao);

        ExecucaoManejo execucao = new ExecucaoManejo();
        execucao.setPlantio(plantio);
        execucao.setRecomendacao(recomendacao);
        execucao.setInicio(LocalDateTime.now().minusHours(2));
        execucao.setOrigem(Origem.MANUAL);
        execucao = execucoes.save(execucao);

        ConfiguracaoCusto custo = new ConfiguracaoCusto();
        custo.setPropriedade(propriedade);
        custo.setCustoM3Agua(1.0);
        custo.setCustoKWh(1.0);
        custo.setMoeda(Moeda.BRL);
        custo = custos.save(custo);

        LeituraClimatica leituraClimatica = new LeituraClimatica();
        leituraClimatica.setEstacaoMetereologica(estacao);
        leituraClimatica.setDataHora(LocalDateTime.now().minusHours(1));
        leituraClimatica = leiturasClimaticas.saveAndFlush(leituraClimatica);

        return new Fixture(usuario, proprietario, propriedade, solo, dispositivo,
                sensor, leituraSensor, estacao, leituraClimatica, recomendacao, execucao, custo);
    }

    private record Fixture(Usuario usuario, Proprietario proprietario, Propriedade propriedade,
                           TipoSolo solo, DispositivoIrrigacao dispositivo, Sensor sensor,
                           LeituraSensor leituraSensor, EstacaoMetereologica estacao,
                           LeituraClimatica leituraClimatica, Recomendacao recomendacao,
                           ExecucaoManejo execucao, ConfiguracaoCusto custo) {
    }
}
