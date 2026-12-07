package br.edu.faculdade.vagas.service;

import br.edu.faculdade.vagas.dto.EmpresaEntrada;
import br.edu.faculdade.vagas.dto.EmpresaResposta;
import br.edu.faculdade.vagas.dto.VagaResposta;
import br.edu.faculdade.vagas.exception.RecursoEmUso;
import br.edu.faculdade.vagas.exception.RecursoJaExiste;
import br.edu.faculdade.vagas.model.Empresa;
import br.edu.faculdade.vagas.repository.EmpresaRepository;
import br.edu.faculdade.vagas.repository.VagaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Frente 2 · a empresa se busca pelo slug, que é o que vai na URL. */
@Service
public class EmpresaService {

    private final EmpresaRepository repositorio;
    private final VagaRepository vagas;

    public EmpresaService(EmpresaRepository repositorio, VagaRepository vagas) {
        this.repositorio = repositorio;
        this.vagas = vagas;
    }

    // Aula 08 · sem nome, todas; com nome, o filtro é do banco (like).
    // As duas em ordem de nome: sem order by, o banco não promete ordem nenhuma.
    public List<EmpresaResposta> listar(String nome) {
        List<Empresa> empresas = nome == null
                ? repositorio.findAll(Sort.by("nome"))
                : repositorio.findByNomeContainingIgnoreCaseOrderByNome(nome);
        return empresas.stream()
                .map(EmpresaResposta::de)
                .toList();
    }

    public Optional<EmpresaResposta> buscarPorSlug(String slug) {
        return repositorio.findBySlug(slug).map(EmpresaResposta::de);
    }

    // Aula 08 · as vagas pelo lado da vaga, num select só (era 1 + 1 por vaga
    // pelo e.vagas()). Primeiro confirma a empresa: empresa sem vaga é [],
    // empresa que não existe é 404.
    public Optional<List<VagaResposta>> vagasDa(String slug) {
        if (repositorio.findBySlug(slug).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(vagas.findByEmpresaSlugOrderById(slug).stream()
                .map(VagaResposta::de)
                .toList());
    }

    public EmpresaResposta criar(EmpresaEntrada entrada) {
        // A checagem devolve um 409 com mensagem. O unique da coluna é a rede
        // embaixo dela: vale também para o console, a carga e dois POST juntos.
        if (repositorio.findBySlug(entrada.slug()).isPresent()) {
            throw new RecursoJaExiste("Empresa", entrada.slug());
        }
        Empresa nova = new Empresa(
                entrada.nome(), entrada.slug(), entrada.site(), entrada.descricao());
        return EmpresaResposta.de(repositorio.save(nova));
    }

    // Aula 07 · empresa com vagas não se apaga. O banco já recusaria (a chave
    // estrangeira da vaga), mas com um 409 genérico; aqui a regra é dita antes,
    // com o motivo. E não há cascade: apagar uma empresa NÃO pode levar as vagas
    // e as candidaturas junto sem ninguém decidir isso.
    // Aula 08 · conta no banco, em vez de carregar a lista só para ver o tamanho.
    public boolean apagar(String slug) {
        return repositorio.findBySlug(slug)
                .map(e -> {
                    long total = vagas.countByEmpresaSlug(slug);
                    if (total > 0) {
                        throw new RecursoEmUso("A empresa " + slug + " tem " + total
                                + " vaga(s). Apague ou mova as vagas antes.");
                    }
                    repositorio.delete(e);
                    return true;
                })
                .orElse(false);
    }
}
