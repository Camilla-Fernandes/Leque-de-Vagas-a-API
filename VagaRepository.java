package br.edu.faculdade.vagas.repository;

import br.edu.faculdade.vagas.dto.Contagem;
import br.edu.faculdade.vagas.model.Vaga;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Frente 1. Na subida, o Spring Data lê esta declaração e escreve a
 * implementação sozinho: findAll, findById, save, existsById, deleteById, count.
 *
 * Aula 07: toda vaga que sai pela API mostra a empresa (VagaResposta.de lê
 * v.empresa()). Então quem busca vaga busca a empresa JUNTO, no mesmo select,
 * com um join. Sem isto: 1 select das vagas + 1 por empresa (o N+1), ou, com
 * o open-in-view desligado, LazyInitializationException.
 *
 * Os dois métodos já existem no JpaRepository. Declarar de novo, com o
 * @EntityGraph em cima, só muda COMO eles buscam.
 */
public interface VagaRepository extends JpaRepository<Vaga, Long> {

    @Override
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    List<Vaga> findAll();

    @Override
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    Optional<Vaga> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    Page<Vaga> findAll(Pageable pageable);

    // Aula 08 · a busca dentro do banco. Cada filtro opcional vira um
    // "(:x is null or ...)": filtro que não veio não restringe nada.
    // O cast: no PostgreSQL, um parâmetro null chega sem tipo (o Hibernate o
    // manda como bytea), e lower(bytea) não existe. O cast diz que é texto.
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    @Query("""
            select v from Vaga v
            where (:area is null or lower(v.area) = lower(cast(:area as String)))
              and (:senioridade is null or lower(v.senioridade) = lower(cast(:senioridade as String)))
              and (:aceitaIniciante is null or v.aceitaIniciante = :aceitaIniciante)
              and (:empresa is null or v.empresa.slug = :empresa)
              and (:tecnologia is null or exists (
                    select t from v.tecnologias t
                    where lower(t.nome) = lower(cast(:tecnologia as String))))
            order by v.id
            """)
    List<Vaga> buscar(@Param("area") String area,
                      @Param("senioridade") String senioridade,
                      @Param("aceitaIniciante") Boolean aceitaIniciante,
                      @Param("empresa") String empresa,
                      @Param("tecnologia") String tecnologia);

    // Aula 08 · contar dentro do banco. Voltam 4 linhas (uma por área), e não
    // as 12 vagas. O "select new" monta um Contagem por linha.
    @Query("""
            select new br.edu.faculdade.vagas.dto.Contagem(v.area, count(v))
            from Vaga v
            group by v.area
            order by v.area
            """)
    List<Contagem> contarPorArea();

    // Aula 08 · frente 2. As vagas de uma empresa, pelo lado da vaga, com o
    // grafo: um select só. Pelo e.vagas() da aula 07 eram 1 + 1 por vaga.
    // "EmpresaSlug" atravessa a relação: where empresa.slug = ?.
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    List<Vaga> findByEmpresaSlugOrderById(String slug);

    // Aula 08 · frente 2. Contar sem carregar: o banco devolve um número, e
    // nenhuma vaga atravessa a rede.
    long countByEmpresaSlug(String slug);

    // Aula 08 · frente 4. As outras contagens das estatísticas, no banco.
    long countByAceitaInicianteTrue();

    @Query("""
            select new br.edu.faculdade.vagas.dto.Contagem(v.senioridade, count(v))
            from Vaga v
            group by v.senioridade
            order by v.senioridade
            """)
    List<Contagem> contarPorSenioridade();

    @Query("""
            select new br.edu.faculdade.vagas.dto.Contagem(v.empresa.slug, count(v))
            from Vaga v
            group by v.empresa.slug
            order by v.empresa.slug
            """)
    List<Contagem> contarPorEmpresa();
}
