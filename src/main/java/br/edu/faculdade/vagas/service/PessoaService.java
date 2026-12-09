package br.edu.faculdade.vagas.service;

import br.edu.faculdade.vagas.dto.PessoaEntrada;
import br.edu.faculdade.vagas.dto.PessoaResposta;
import br.edu.faculdade.vagas.model.Pessoa;
import br.edu.faculdade.vagas.repository.CandidaturaRepository;
import br.edu.faculdade.vagas.repository.PessoaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Frente 3 · o CRUD completo da pessoa. */
@Service
public class PessoaService {

    private final PessoaRepository repositorio;
    private final CandidaturaRepository candidaturas;

    public PessoaService(PessoaRepository repositorio, CandidaturaRepository candidaturas) {
        this.repositorio = repositorio;
        this.candidaturas = candidaturas;
    }

    // Sort.by("id"): sem order by, o banco não promete ordem nenhuma, e a
    // lista poderia mudar de ordem de um GET para o outro.
    public List<PessoaResposta> listar() {
        return repositorio.findAll(Sort.by("id")).stream()
                .map(PessoaResposta::de)
                .toList();
    }

    public Optional<PessoaResposta> buscarPorId(Long id) {
        return repositorio.findById(id).map(PessoaResposta::de);
    }

    // Nenhuma checagem de e-mail repetido aqui, de propósito: o unique da
    // coluna recusa, e o TratadorDeErros transforma a recusa em 409.
    public PessoaResposta criar(PessoaEntrada entrada) {
        Pessoa nova = new Pessoa(
                entrada.nome(), entrada.email(), entrada.area(), entrada.senioridade());
        return PessoaResposta.de(repositorio.save(nova));
    }

    public Optional<PessoaResposta> trocar(Long id, PessoaEntrada nova) {
        return repositorio.findById(id).map(existente -> {
            existente.trocarDados(nova.nome(), nova.email(), nova.area(), nova.senioridade());
            return PessoaResposta.de(repositorio.save(existente));
        });
    }

    // Aula 08 · apagar a pessoa leva as candidaturas dela junto, e as duas
    // coisas acontecem ou não acontecem. Sem @Transactional, o delete das
    // candidaturas nem roda: 500, "No active transaction for update or delete
    // query". Com ele, se o delete da pessoa falhar, as candidaturas voltam.
    @Transactional
    public boolean apagar(Long id) {
        if (!repositorio.existsById(id)) {
            return false;
        }
        candidaturas.apagarTodasDaPessoa(id);
        repositorio.deleteById(id);
        return true;
    }
}
