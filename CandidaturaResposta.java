package br.edu.faculdade.vagas.dto;

import br.edu.faculdade.vagas.model.Candidatura;

import java.time.LocalDateTime;

/**
 * Frente 3 · a candidatura como o cliente a vê: achatada, sem objeto dentro de
 * objeto. Uma Vaga inteira aqui dentro traria a empresa, que traria as vagas,
 * que trariam... — é a serialização circular, e o DTO é o que a impede.
 */
public record CandidaturaResposta(
        Long id,
        Long vagaId,
        String vagaTitulo,
        String empresaSlug,
        LocalDateTime criadaEm
) {

    public static CandidaturaResposta de(Candidatura c) {
        return new CandidaturaResposta(c.id(), c.vaga().id(), c.vaga().titulo(),
                c.vaga().empresa().slug(), c.criadaEm());
    }
}
