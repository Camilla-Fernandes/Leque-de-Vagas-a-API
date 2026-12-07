package br.edu.faculdade.vagas.service;

import br.edu.faculdade.vagas.dto.CandidaturaEntrada;
import br.edu.faculdade.vagas.dto.CandidaturaResposta;
import br.edu.faculdade.vagas.dto.LoteDeCandidaturas;
import br.edu.faculdade.vagas.exception.CampoInvalido;
import br.edu.faculdade.vagas.model.Candidatura;
import br.edu.faculdade.vagas.model.Vaga;
import br.edu.faculdade.vagas.repository.CandidaturaRepository;
import br.edu.faculdade.vagas.repository.PessoaRepository;
import br.edu.faculdade.vagas.repository.VagaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Frente 3 · candidaturas de uma pessoa. Optional vazio = a pessoa da URL não
 * existe (404). A vaga do corpo não existir é outro erro: 400, no campo vagaId.
 */
@Service
public class CandidaturaService {

    private final CandidaturaRepository repositorio;
    private final PessoaRepository pessoas;
    private final VagaRepository vagas;

    public CandidaturaService(CandidaturaRepository repositorio, PessoaRepository pessoas,
                              VagaRepository vagas) {
        this.repositorio = repositorio;
        this.pessoas = pessoas;
        this.vagas = vagas;
    }

    public Optional<List<CandidaturaResposta>> listarDa(Long pessoaId) {
        if (!pessoas.existsById(pessoaId)) {
            return Optional.empty();
        }
        return Optional.of(repositorio.findByPessoaIdOrderByCriadaEm(pessoaId).stream()
                .map(CandidaturaResposta::de)
                .toList());
    }

    // Candidatar-se duas vezes à mesma vaga: ninguém confere aqui. O unique do
    // par recusa, e o TratadorDeErros já transforma a recusa em 409.
    public Optional<CandidaturaResposta> candidatar(Long pessoaId, CandidaturaEntrada entrada) {
        return pessoas.findById(pessoaId).map(pessoa -> {
            Vaga vaga = vagas.findById(entrada.vagaId())
                    .orElseThrow(() -> new CampoInvalido("vagaId", "não existe a vaga " + entrada.vagaId()));
            return CandidaturaResposta.de(repositorio.save(new Candidatura(pessoa, vaga)));
        });
    }

    // Aula 08 · várias candidaturas num pedido só. Ou entram todas, ou nenhuma.
    // Sem @Transactional, cada save é uma transação própria: a vaga 999 falha
    // DEPOIS de as duas primeiras já estarem gravadas, e a API responde 400
    // com dado pela metade no banco. Com ele, a exceção desfaz tudo (rollback).
    @Transactional
    public Optional<List<CandidaturaResposta>> candidatarEmLote(Long pessoaId, LoteDeCandidaturas lote) {
        return pessoas.findById(pessoaId).map(pessoa -> lote.vagaIds().stream()
                .map(vagaId -> {
                    Vaga vaga = vagas.findById(vagaId)
                            .orElseThrow(() -> new CampoInvalido("vagaIds", "não existe a vaga " + vagaId));
                    return CandidaturaResposta.de(repositorio.save(new Candidatura(pessoa, vaga)));
                })
                .toList());
    }

    // Desistir: só a candidatura DESTA pessoa. Pedir a de outra pessoa pelo id
    // dá 404, como se não existisse — e para quem pediu, não existe.
    public boolean desistir(Long pessoaId, Long candidaturaId) {
        return repositorio.findByIdAndPessoaId(candidaturaId, pessoaId)
                .map(c -> {
                    repositorio.delete(c);
                    return true;
                })
                .orElse(false);
    }
}
