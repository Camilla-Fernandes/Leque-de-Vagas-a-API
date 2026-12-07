package br.edu.faculdade.vagas.service;

import br.edu.faculdade.vagas.dto.Contagem;
import br.edu.faculdade.vagas.repository.VagaRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Frente 4 · os números do catálogo, contados pelo banco (aula 08).
 */
@Service
public class EstatisticasService {

    private final VagaRepository vagas;

    public EstatisticasService(VagaRepository vagas) {
        this.vagas = vagas;
    }

    // LinkedHashMap, e não Map.of: as chaves saem na ordem em que foram
    // escritas, e a resposta não muda de forma a cada subida.
    //
    // Aula 08: quem conta é o banco. Cinco consultas pequenas, e nenhuma vaga
    // atravessa a rede — antes, as 12 vinham inteiras para o Java contar.
    public Map<String, Object> resumo() {
        Map<String, Object> resumo = new LinkedHashMap<>();
        resumo.put("totalDeVagas", vagas.count());
        resumo.put("aceitamIniciante", vagas.countByAceitaInicianteTrue());
        resumo.put("porArea", comoMapa(vagas.contarPorArea()));
        resumo.put("porSenioridade", comoMapa(vagas.contarPorSenioridade()));
        resumo.put("porEmpresa", comoMapa(vagas.contarPorEmpresa()));
        return resumo;
    }

    // LinkedHashMap: as chaves saem na ordem do "order by" da consulta.
    private Map<String, Long> comoMapa(List<Contagem> contagens) {
        Map<String, Long> mapa = new LinkedHashMap<>();
        contagens.forEach(c -> mapa.put(c.chave(), c.total()));
        return mapa;
    }
}
