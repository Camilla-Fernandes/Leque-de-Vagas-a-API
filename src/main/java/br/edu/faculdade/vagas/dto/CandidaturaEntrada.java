package br.edu.faculdade.vagas.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Frente 3 · o corpo do POST. Só a vaga: a pessoa vem da URL
 * (/pessoas/{id}/candidaturas), e a data quem põe é a API.
 */
public record CandidaturaEntrada(
        @NotNull(message = "a vaga é obrigatória")
        Long vagaId
) { }
