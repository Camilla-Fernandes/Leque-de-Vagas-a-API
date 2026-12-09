package br.edu.faculdade.vagas.repository;

import br.edu.faculdade.vagas.model.Candidatura;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Frente 3. O nome findByPessoaId atravessa a relação: o Spring Data lê
 * "pessoa" (o campo) e "Id" (o id dela), e escreve where pessoa_id = ?.
 *
 * A resposta mostra o título da vaga e o slug da empresa, então a vaga e a
 * empresa dela vêm no mesmo select. Sem o grafo: 1 select das candidaturas +
 * 1 por vaga + 1 por empresa.
 */
public interface CandidaturaRepository extends JpaRepository<Candidatura, Long> {

    @EntityGraph(attributePaths = {"vaga", "vaga.empresa"})
    List<Candidatura> findByPessoaIdOrderByCriadaEm(Long pessoaId);

    Optional<Candidatura> findByIdAndPessoaId(Long id, Long pessoaId);

    // Aula 08 · frente 3. Um delete só, direto no banco, para todas as
    // candidaturas da pessoa. O deleteByPessoaId derivado do nome também
    // funciona, mas carrega cada candidatura e apaga uma por uma.
    // @Modifying: avisa o Spring Data que esta consulta muda dados (sem ele,
    // ele tenta ler um resultado e recusa).
    @Modifying
    @Query("delete from Candidatura c where c.pessoa.id = :pessoaId")
    int apagarTodasDaPessoa(@Param("pessoaId") Long pessoaId);
}
