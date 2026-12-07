package br.edu.faculdade.vagas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.List;

/**
 * Frente 2 · quem publica as vagas.
 *
 * O id é gerado pelo banco e não aparece nas URLs: quem identifica a empresa é
 * o slug, que o cliente escolhe ao criar. Por isso o slug é unique na tabela.
 */
@Entity
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true, length = 60)
    private String slug;

    private String site;

    @Column(length = 1000)
    private String descricao;

    // O outro lado do @ManyToOne da Vaga. mappedBy = "empresa" diz: "a coluna
    // já existe, é o campo empresa da Vaga que manda nela". Sem o mappedBy, o
    // Hibernate cria uma TERCEIRA tabela (empresa_vagas) para guardar o mesmo
    // vínculo duas vezes. Esta lista não vira coluna nenhuma.
    @OneToMany(mappedBy = "empresa")
    private List<Vaga> vagas = new ArrayList<>();

    protected Empresa() { }

    public Empresa(String nome, String slug, String site, String descricao) {
        this.nome = nome;
        this.slug = slug;
        this.site = site;
        this.descricao = descricao;
    }

    public Long id() { return id; }
    public String nome() { return nome; }
    public String slug() { return slug; }
    public String site() { return site; }
    public String descricao() { return descricao; }

    // Só leitura: quem cria o vínculo é a vaga, que é o lado dono.
    public List<Vaga> vagas() { return List.copyOf(vagas); }
}
