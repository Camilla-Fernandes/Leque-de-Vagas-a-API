package br.edu.faculdade.vagas.service;

import br.edu.faculdade.vagas.dto.VagaResposta;
import br.edu.faculdade.vagas.repository.VagaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Frente 4 · a única sem recurso próprio: ela consulta o que a frente 1 guarda.
 * O repository da frente 1, e não o service dela — regra não chama regra.
 *
 * Desde a aula 08 o filtro é do banco: um @Query com os cinco filtros
 * opcionais no where, no VagaRepository.
 */
@Service
public class BuscaService {

    private final VagaRepository repositorio;

    public BuscaService(VagaRepository repositorio) {
        this.repositorio = repositorio;
    }

    // Boolean, e não boolean: null é como "o filtro não foi enviado" chega.
    //
    // Aula 08: os cinco filtros estão no where. Volta do banco só o que sai na
    // resposta — na aula 05 eram 12 linhas para devolver 3.
    public List<VagaResposta> buscar(String area, String senioridade, Boolean aceitaIniciante,
                                     String empresa, String tecnologia) {
        return repositorio.buscar(area, senioridade, aceitaIniciante, empresa, tecnologia).stream()
                .map(VagaResposta::de)
                .toList();
    }
}
