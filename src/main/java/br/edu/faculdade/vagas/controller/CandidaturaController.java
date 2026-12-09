package br.edu.faculdade.vagas.controller;

import br.edu.faculdade.vagas.dto.CandidaturaEntrada;
import br.edu.faculdade.vagas.dto.CandidaturaResposta;
import br.edu.faculdade.vagas.dto.LoteDeCandidaturas;
import br.edu.faculdade.vagas.service.CandidaturaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Frente 3 · a candidatura mora DENTRO da pessoa: /pessoas/{id}/candidaturas.
 * Outro arquivo, e não o PessoaController, pelo mesmo motivo do BuscaController:
 * é outro recurso, e cada controller fala de um.
 */
@RestController
@RequestMapping("/pessoas/{pessoaId}/candidaturas")
public class CandidaturaController {

    private final CandidaturaService servico;

    public CandidaturaController(CandidaturaService servico) {
        this.servico = servico;
    }

    @GetMapping
    public ResponseEntity<List<CandidaturaResposta>> listar(@PathVariable Long pessoaId) {
        return servico.listarDa(pessoaId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<CandidaturaResposta> candidatar(@PathVariable Long pessoaId,
                                                          @Valid @RequestBody CandidaturaEntrada entrada) {
        return servico.candidatar(pessoaId, entrada)
                .map(c -> ResponseEntity
                        .created(URI.create("/pessoas/" + pessoaId + "/candidaturas/" + c.id()))
                        .body(c))
                .orElse(ResponseEntity.notFound().build());
    }

    // Aula 08 · 201 sem Location: são várias criadas, e não há um endereço só.
    @PostMapping("/lote")
    public ResponseEntity<List<CandidaturaResposta>> candidatarEmLote(@PathVariable Long pessoaId,
                                                                      @Valid @RequestBody LoteDeCandidaturas lote) {
        return servico.candidatarEmLote(pessoaId, lote)
                .map(criadas -> ResponseEntity.status(HttpStatus.CREATED).body(criadas))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{candidaturaId}")
    public ResponseEntity<Void> desistir(@PathVariable Long pessoaId, @PathVariable Long candidaturaId) {
        return servico.desistir(pessoaId, candidaturaId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
