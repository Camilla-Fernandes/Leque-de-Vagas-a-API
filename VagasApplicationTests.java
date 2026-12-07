package br.edu.faculdade.vagas;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * O teste que veio do Initializr. Parece vazio, e não é: o @SpringBootTest sobe
 * a aplicação inteira antes de chamar o método. Se um bean não encontra outro,
 * se uma entidade está mal mapeada ou se um @Query tem um campo que não
 * existe, a subida falha e o teste falha junto, sem precisar abrir o navegador.
 *
 * O banco do teste é um H2 em memória (src/test/resources/application.properties):
 * o ./mvnw test roda sem o Supabase e sem o .env.
 */
@SpringBootTest
class VagasApplicationTests {

    @Test
    void contextLoads() {
    }
}
