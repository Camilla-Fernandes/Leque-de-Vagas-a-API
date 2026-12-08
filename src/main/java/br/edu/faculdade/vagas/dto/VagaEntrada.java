package br.edu.faculdade.vagas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Frente 1 · o que o cliente MANDA.
 *
 * Sem id: quem numera é o banco, e aqui o cliente não tem onde escrever um.
 * As anotações só valem com @Valid no controller. Sem ele, são decoração.
 */
public record VagaEntrada(
        @NotBlank(message = "o título é obrigatório")
        @Size(max = 120, message = "o título passa de 120 caracteres")
        String titulo,

        @NotBlank(message = "a área é obrigatória")
        String area,

        @NotBlank(message = "a senioridade é obrigatória")
        String senioridade,

        @NotBlank(message = "o slug da empresa é obrigatório")
        String empresaSlug,

        String descricao,
        String local,

        // Boolean, e não boolean: com o primitivo, um corpo sem este campo
        // morre no parse do Jackson 3, antes da validação. Com o objeto,
        // "não respondeu" chega como null, e o service decide.
        Boolean aceitaIniciante,

        // Aula 07 · os NOMES das tecnologias, como o cliente os conhece. Quem
        // os troca pelas entidades é o service. Ausente ou [] = nenhuma.
        @Size(max = 10, message = "no máximo 10 tecnologias por vaga")
        List<@NotBlank(message = "nome de tecnologia em branco") String> tecnologias
) { }
