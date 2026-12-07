package br.edu.faculdade.vagas.dto;

/**
 * Aula 08 · uma linha de "group by": a chave (a área, a senioridade...) e
 * quantas vagas têm aquela chave. Não é entidade e não tem tabela — é o
 * formato de uma resposta do banco. Isso se chama projeção.
 *
 * O "select new" chama este construtor uma vez por linha, na ordem dos
 * argumentos: primeiro a chave, depois o count(). O nome da classe vai
 * completo, com o pacote — sem ele, a aplicação não sobe.
 */
public record Contagem(String chave, Long total) { }
