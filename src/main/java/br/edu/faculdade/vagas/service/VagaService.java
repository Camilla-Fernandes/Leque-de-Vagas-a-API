package br.edu.faculdade.vagas.service;

import br.edu.faculdade.vagas.dto.Pagina;
import br.edu.faculdade.vagas.dto.VagaEntrada;
import br.edu.faculdade.vagas.dto.VagaResposta;
import br.edu.faculdade.vagas.exception.CampoInvalido;
import br.edu.faculdade.vagas.model.Empresa;
import br.edu.faculdade.vagas.model.Tecnologia;
import br.edu.faculdade.vagas.model.Vaga;
import br.edu.faculdade.vagas.repository.EmpresaRepository;
import br.edu.faculdade.vagas.repository.TecnologiaRepository;
import br.edu.faculdade.vagas.repository.VagaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Frente 1 · onde a decisão mora, e onde a tradução mora também: VagaEntrada
 * vira Vaga na hora de gravar, e Vaga vira VagaResposta (pelo VagaResposta.de)
 * na hora de responder.
 */
@Service
public class VagaService {

    private final VagaRepository repositorio;
    private final EmpresaRepository empresas;
    private final TecnologiaRepository tecnologias;

    public VagaService(VagaRepository repositorio, EmpresaRepository empresas,
                       TecnologiaRepository tecnologias) {
        this.repositorio = repositorio;
        this.empresas = empresas;
        this.tecnologias = tecnologias;
    }

    // readOnly: só leitura. O Hibernate não vigia o que leu (não há o que
    // comparar no fim), e o banco pode otimizar. É documentação que executa.
    @Transactional(readOnly = true)
    public Pagina<VagaResposta> listar(Pageable pageable) {
        return Pagina.de(repositorio.findAll(pageable).map(VagaResposta::de));
    }

    public Optional<VagaResposta> buscarPorId(Long id) {
        return repositorio.findById(id).map(VagaResposta::de);
    }

    // A Vaga nasce com id null, e o save devolve a mesma vaga já numerada.
    public VagaResposta criar(VagaEntrada entrada) {
        Vaga nova = new Vaga(
                entrada.titulo(), entrada.descricao(), entrada.area(),
                entrada.senioridade(), entrada.local(),
                Boolean.TRUE.equals(entrada.aceitaIniciante()), empresaDo(entrada.empresaSlug()));
        nova.trocarTecnologias(tecnologiasDe(entrada.tecnologias()));
        return VagaResposta.de(repositorio.save(nova));
    }

    // Busca e troca os dados. Id que não existe: Optional vazio, 404.
    //
    // Aula 08 · cadê o save? Dentro de uma transação, a vaga que o findById
    // trouxe é VIGIADA pelo Hibernate. No fim do método, ele compara com o que
    // tinha lido e escreve o update sozinho (dirty checking). Chamar save aqui
    // não está errado — só não faz nada a mais.
    @Transactional
    public Optional<VagaResposta> trocar(Long id, VagaEntrada nova) {
        return repositorio.findById(id).map(existente -> {
            existente.trocarDados(
                    nova.titulo(), nova.descricao(), nova.area(),
                    nova.senioridade(), nova.local(),
                    Boolean.TRUE.equals(nova.aceitaIniciante()), empresaDo(nova.empresaSlug()));
            existente.trocarTecnologias(tecnologiasDe(nova.tecnologias()));
            return VagaResposta.de(existente);
        });
    }

    // deleteById não avisa quando o id não existe. Quem precisa distinguir
    // 204 de 404 pergunta antes.
    public boolean apagar(Long id) {
        if (!repositorio.existsById(id)) {
            return false;
        }
        repositorio.deleteById(id);
        return true;
    }

    // O contrato não mudou: o cliente continua mandando o slug. Quem o troca
    // pela empresa de verdade é o service — e slug que não existe é erro de
    // quem chamou, 400, e não 500 vindo da chave estrangeira.
    private Empresa empresaDo(String slug) {
        return empresas.findBySlug(slug)
                .orElseThrow(() -> new CampoInvalido("empresaSlug", "não existe empresa com o slug " + slug));
    }

    // Cada nome vira a entidade correspondente. Um nome desconhecido é 400, e
    // não "cria a tecnologia na hora": quem decide o catálogo não é o POST de
    // vaga — senão "Java", "java " e "JAVA" viram três tecnologias.
    private Set<Tecnologia> tecnologiasDe(List<String> nomes) {
        if (nomes == null) {
            return Set.of();
        }
        return nomes.stream()
                .map(String::strip)
                .map(nome -> tecnologias.findByNomeIgnoreCase(nome)
                        .orElseThrow(() -> new CampoInvalido("tecnologias", "não existe a tecnologia " + nome)))
                .collect(Collectors.toSet());
    }
}
