package br.edu.faculdade.vagas.exception;

/**
 * Aula 07 · o recurso existe, mas outro depende dele: a empresa que ainda tem
 * vagas. O TratadorDeErros responde 409, com o motivo na mensagem — o 409
 * genérico da chave estrangeira não diz ao cliente o que ele precisa fazer.
 */
public class RecursoEmUso extends RuntimeException {

    public RecursoEmUso(String mensagem) {
        super(mensagem);
    }
}
