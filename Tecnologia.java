package br.edu.faculdade.vagas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Uma tecnologia que a vaga pede: Java, React, SQL...
 *
 * Uma vaga pede várias tecnologias, e uma tecnologia aparece em várias vagas:
 * muitos-para-muitos. Nenhuma das duas tabelas tem onde guardar isso numa
 * coluna, então o vínculo mora numa terceira, vaga_tecnologia, que só tem as
 * duas chaves. Quem declara essa tabela é a Vaga (@ManyToMany + @JoinTable).
 */
@Entity
public class Tecnologia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String nome;

    protected Tecnologia() { }

    public Tecnologia(String nome) {
        this.nome = nome;
    }

    public Long id() { return id; }
    public String nome() { return nome; }
}
