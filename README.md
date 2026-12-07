# Leque de Vagas — API

API REST em **Spring Boot 4 + Java 21** de um mural de vagas de tecnologia: guarda
vagas, empresas, pessoas e candidaturas num **PostgreSQL (Supabase)** e as
entrega em JSON.

O que a API faz:

- tudo guardado num **PostgreSQL de verdade, no Supabase**, com a senha fora
  do Git;
- as tabelas **ligadas**: a vaga aponta para a empresa, a vaga tem
  tecnologias, e a candidatura liga a pessoa à vaga;
- o banco **filtra, conta e pagina**, e o que grava várias coisas grava
  **tudo ou nada**.

**Sumário:**
[Equipe](#equipe) ·
[Rodar pela primeira vez](#rodar-pela-primeira-vez) ·
[Usar o requisicoes.http](#usar-o-requisicoeshttp) ·
[Estrutura](#estrutura-uma-pasta-por-camada) ·
[As quatro frentes](#as-quatro-frentes) ·
[As rotas](#as-rotas) ·
[As decisões, aula por aula](#as-decisões-aula-por-aula) ·
[Mudanças de contrato](#mudanças-de-contrato) ·
[A tabela da frente 4](#a-tabela-da-frente-4) ·
[Boas práticas](#boas-práticas-que-valem-o-projeto-inteiro) ·
[Testes](#testes) ·
[O que ficou em aberto](#o-que-ficou-em-aberto) ·
[Detalhes que costumam pegar](#detalhes-que-costumam-pegar)

---

## Rodar pela primeira vez

Você precisa de:

- **JDK 21**;
- uma conta no **Supabase**, que é grátis;
- um cliente HTTP para o `requisicoes.http`: **VS Code com a extensão REST
  Client**, ou o IntelliJ.

**Nenhum comando de banco é digitado à mão.** As tabelas e os dados nascem
sozinhos na primeira subida, e o SQL Editor do Supabase não é usado.

### 1. Um banco seu, no Supabase

1. Entre em <https://supabase.com/dashboard> com a sua conta do GitHub.
2. Clique em **New project**. Use o nome `lequedevagas` e a região **South
   America (São Paulo)**.
3. Em **Database Password**, clique em **Generate a password** e **copie a
   senha agora**. O Supabase não mostra de novo.
4. Clique em **Create new project**. Leva uns dois minutos.
5. No topo do projeto, clique em **Connect**, escolha o **Session pooler** e
   anote o host, a porta, o database e o user.

Use o **Session pooler**, e não a conexão direta. A conexão direta do plano
grátis só funciona em rede com IPv6, e muita rede de casa e de faculdade ainda
é só IPv4.

### 2. O `.env`: a senha fica fora do Git

Copie o modelo e preencha com os dados do passo anterior:

```bash
cp .env.example .env        # Mac e Linux
copy .env.example .env      # Windows
```

```properties
DB_URL=jdbc:postgresql://HOST:PORTA/DATABASE
DB_USER=o-user-do-session-pooler
DB_PASSWORD=a-senha-que-voce-copiou
```

- A `DB_URL` é o host, a porta e o database, no formato
  `jdbc:postgresql://HOST:PORTA/DATABASE`.
- O user do pooler tem o formato `postgres.algumacoisa`: ele não é só
  `postgres`.
- A senha entra como está, mesmo com símbolos, porque não faz parte da URL.

O `.env` está no `.gitignore` e **nunca vai para o GitHub**. Confira: o
`git status` não pode mostrá-lo. Se ele já foi para o GitHub uma vez, apagar
depois não adianta, porque a senha fica no histórico. Nesse caso, troque a
senha no Supabase (Project Settings → Database → Reset database password).

### 3. Subir

```bash
./mvnw spring-boot:run     # Mac e Linux
mvnw.cmd spring-boot:run   # Windows
```

Espere a linha `Started VagasApplication` no log. A API fica em
<http://localhost:8080>.

Na **primeira** subida, num banco vazio, acontecem três coisas:

- **As tabelas nascem.** O `ddl-auto=update` cria o que falta: `vaga`,
  `empresa`, `pessoa`, `candidatura`, `tecnologia` e `vaga_tecnologia`.
- **A carga entra.** Os `.sql` de `src/main/resources/dados/` inserem 5
  empresas, 12 vagas, 10 tecnologias, 6 pessoas e 4 candidaturas.
- **Aparecem uns `WARN`** como `constraint "uk_..." of relation "..." does not
  exist, skipping`. É normal: o Hibernate tenta remover uma regra antes de
  criá-la, e na primeira vez não há o que remover.

Nas subidas seguintes, nada se repete. As tabelas já existem, e a carga só
insere o que falta. **O dado que você criou continua lá.**

Para ver as tabelas, abra no painel do Supabase o **Table Editor**. Ele só
serve para olhar: quem escreve no banco é a API.

### 4. Chamar a API

Abra o `requisicoes.http`. A próxima seção explica como usá-lo.

---

## Usar o `requisicoes.http`

É o roteiro de teste da API: cada chamada que ela atende, com o status que ela
deve responder. O cabeçalho do arquivo repete este passo a passo.

### Instalar o cliente

- **VS Code:** abra Extensions (`Ctrl+Shift+X`), procure **REST Client** e
  instale. Sem a extensão, o arquivo é só texto.
- **IntelliJ:** o cliente HTTP vem com a IDE. Um ▶ verde aparece ao lado de
  cada pedido.

### Mandar um pedido

1. Suba a API antes e espere o `Started VagasApplication`.
2. Cada pedido começa numa linha `###`. No VS Code, clique em **Send Request**,
   que aparece logo acima do `GET`/`POST`, ou ponha o cursor no pedido e
   aperte `Ctrl+Alt+R`. No IntelliJ, clique no ▶.
3. A resposta abre ao lado. A **primeira linha é o status** (`HTTP/1.1 201`),
   depois vêm os cabeçalhos, como o `Location`, e por último o corpo.
4. **Compare o status com o título do pedido** (`— 201`). É ali que está a
   entrega: o corpo pode estar certo e o status, errado.
5. O **SQL** aparece no **terminal da API**, e não na resposta. Limpe o
   terminal antes de um pedido, e o SQL dele fica sozinho na tela.

### As duas partes do arquivo

| Parte | O que tem | Como rodar |
| --- | --- | --- |
| **A · leitura** | só `GET` | quantas vezes quiser, em qualquer ordem: nada muda no banco |
| **B · escrita** | `POST`, `PUT`, `DELETE` | numa base nova, de cima para baixo, **uma vez** |

A Parte B muda o banco **de verdade**, e o banco guarda o que ela fez. Ela foi
escrita para desfazer o que cria: no fim, as contagens voltam às do começo.

Na **segunda** vez, os números mudam: a vaga criada não é mais a 13, e a
Helena não é mais a pessoa 7. Isso não é erro, é o banco lembrando, porque
número de id usado não volta. Para repetir a Parte B, troque as variáveis do
topo (`@novaVaga`, `@helena`, `@candidatura`) pelos ids que os `POST`
devolveram. Eles estão no `Location` e no `"id"` do corpo.

### Escrever um pedido seu

```http
### um título que diga o status esperado — 201
POST {{base}}/pessoas
Content-Type: application/json

{ "nome": "Maria", "email": "maria@exemplo.com" }
```

- O método e o endereço ficam **na mesma linha**.
- Os cabeçalhos vêm um por linha, e depois deles vem **uma linha em branco,
  obrigatória**. Sem ela, o corpo vira cabeçalho.
- Sem o `Content-Type: application/json`, a API responde **415**, porque não
  sabe que aquilo é JSON.
- `@base = http://localhost:8080` define uma variável, e `{{base}}` a usa.
  Trocou a porta? Troque só a linha do `@base`.

### Quando a resposta não é a esperada

| O que aparece | O que é |
| --- | --- |
| `Connection refused`, ou o pedido não volta | a API não está rodando, ou está em outra porta |
| `404` em **tudo** | o endereço está errado: confira o `@base` e o caminho |
| `415 Unsupported Media Type` | faltou o `Content-Type: application/json` |
| `400` num pedido com corpo | leia o `campos` da resposta: ele diz qual campo e por quê |
| um `POST` que deveria dar `201` deu `409` | o dado já existe, porque você rodou a Parte B duas vezes |
| `404` num id que existia | alguém apagou, num teste anterior; o `GET` da lista mostra os ids que existem |
| `500` | um defeito na API. A primeira linha do `Caused by:` no terminal diz qual |

### Voltar a base ao começo

Reiniciar a API **não** desfaz nada, porque a carga só insere o que falta.
Para ter a base do zero, **crie um projeto novo no Supabase** e aponte o
`.env` para ele. Na primeira subida, as tabelas nascem e a carga entra
inteira.

O mesmo vale para o **banco que veio da aula 05**. Ali a vaga guardava o slug
da empresa numa coluna de texto (`empresa_slug`), e o `ddl-auto=update` não
apaga coluna nem troca regra. Se a subida reclama de `empresa_slug` ou de
`empresa_id`, o caminho mais curto é um projeto novo.

---

## Estrutura: uma pasta por camada

```
src/main/java/br/edu/faculdade/vagas/
├── VagasApplication.java     o ponto de partida, na raiz, acima de tudo
├── controller/               @RestController: o único que fala HTTP
├── service/                  @Service: onde a regra mora, e onde a transação começa
├── repository/               interfaces JpaRepository: as consultas ao banco
├── dto/                      records de entrada e de saída: o contrato da API
├── model/                    @Entity: as linhas das tabelas, e as relações entre elas
└── exception/                o TratadorDeErros e as exceções da casa
src/main/resources/
├── application.properties    banco (lido do .env), SQL no log, carga, paginação
└── dados/                    a carga inicial, um arquivo por frente
src/test/
├── java/…/VagasApplicationTests.java   o teste que sobe a aplicação inteira
└── resources/application.properties    o banco do teste: H2 em memória
requisicoes.http              todas as rotas, com o status esperado
idempotencia.http             a evidência da frente 3 (aula 03)
.env.example                  o modelo do .env, sem senha
```

**Por que as pastas funcionam sem configuração.** O `@SpringBootApplication`
liga o `@ComponentScan`, que procura beans no pacote da `VagasApplication` e
em todos os subpacotes. Por isso ela fica na raiz.

**Quem pode depender de quem.** A seta só aponta para baixo:

```
controller  →  service  →  repository  →  model
     └──────── dto ────────┘
```

- O **controller** conhece o service e os DTOs, e nunca o repository nem o
  model.
- O **service** conhece o repository, o model e os DTOs, e é ele que traduz
  um no outro.
- O **repository** conhece o model. A exceção é o `dto/Contagem`, uma
  projeção que o `select new` monta direto do banco.
- O **dto** conhece o model só para traduzir (`VagaResposta.de(vaga)`), num
  lugar só.
- O **model** só conhece outro model, nas relações.

Se um `import ...repository...` aparecer num controller, a regra foi para o
lugar errado.

---

## As quatro frentes

O projeto é de equipe, e cada pessoa carrega uma frente o semestre inteiro.
Neste repositório, as quatro estão juntas.

| Frente | Recurso | Responsável | Arquivos |
| --- | --- | --- | --- |
| 1 | Vaga | Camilla | `model/Vaga`, `model/Tecnologia`, `dto/VagaEntrada`, `dto/VagaResposta`, `dto/Pagina`, `repository/VagaRepository`, `repository/TecnologiaRepository`, `service/VagaService`, `controller/VagaController`, `dados/vagas.sql`, `dados/tecnologias.sql` |
| 2 | Empresa | Bianca | `model/Empresa`, `dto/EmpresaEntrada`, `dto/EmpresaResposta`, `repository/EmpresaRepository`, `service/EmpresaService`, `controller/EmpresaController`, `dados/empresas.sql` |
| 3 | Pessoa e candidatura | Maria Eduarda | `model/Pessoa`, `model/Candidatura`, `dto/PessoaEntrada`, `dto/PessoaResposta`, `dto/CandidaturaEntrada`, `dto/CandidaturaResposta`, `dto/LoteDeCandidaturas`, `repository/PessoaRepository`, `repository/CandidaturaRepository`, `service/PessoaService`, `service/CandidaturaService`, `controller/PessoaController`, `controller/CandidaturaController`, `dados/pessoas.sql`, `dados/candidaturas.sql` |
| 4 | Busca e números | Jayne | `dto/Contagem`, `service/BuscaService`, `service/EstatisticasService`, `controller/BuscaController`, `controller/EstatisticasController` |

**Os arquivos compartilhados** são `pom.xml`, `application.properties`,
`exception/TratadorDeErros` e o `VagaRepository`, onde as frentes 1, 2 e 4
escrevem. Uma pessoa mexe por vez, com `git pull` antes. No `VagaRepository`,
cada frente escreve num bloco seu, marcado com `// Aula 08 · frente N`, e isso
evita conflito de merge.

A frente 4 não tem tabela própria: ela consulta o `VagaRepository` da frente
1. É de propósito, porque buscar é uma responsabilidade, e não uma tabela.

---

## As rotas

| Rota | Frente | Status |
| --- | --- | --- |
| `GET /vagas?page=&size=&sort=` | 1 | 200 com uma página · 400 se o `sort` não for um campo da vaga |
| `GET /vagas/{id}` | 1 | 200 · 404 · 400 se o id não for número |
| `POST /vagas` | 1 | 201 com `Location` · 400 (campo, empresa ou tecnologia que não existe) |
| `PUT /vagas/{id}` | 1 | 200 · 404 · 400 |
| `DELETE /vagas/{id}` | 1 | 204 · 404 · 409 se a vaga tem candidaturas |
| `GET /empresas?nome=` | 2 | 200, inclusive `[]` |
| `GET /empresas/{slug}` | 2 | 200 · 404 |
| `GET /empresas/{slug}/vagas` | 2 | 200, inclusive `[]` · 404 se a empresa não existe |
| `POST /empresas` | 2 | 201 com `Location` · 400 · 409 se o slug é repetido |
| `DELETE /empresas/{slug}` | 2 | 204 · 404 · 409 se a empresa tem vagas |
| `GET /pessoas` | 3 | 200 |
| `GET /pessoas/{id}` | 3 | 200 · 404 |
| `POST /pessoas` | 3 | 201 com `Location` · 400 · 409 se o e-mail é repetido |
| `PUT /pessoas/{id}` | 3 | 200 · 404 · 400 |
| `DELETE /pessoas/{id}` | 3 | 204, e as candidaturas vão junto · 404 |
| `GET /pessoas/{id}/candidaturas` | 3 | 200 · 404 se a pessoa não existe |
| `POST /pessoas/{id}/candidaturas` | 3 | 201 com `Location` · 400 se a vaga não existe · 404 · 409 se repetida |
| `POST /pessoas/{id}/candidaturas/lote` | 3 | 201 com todas · 400 e **nada gravado** se uma falhar · 404 |
| `DELETE /pessoas/{id}/candidaturas/{cid}` | 3 | 204 · 404, inclusive se a candidatura é de outra pessoa |
| `GET /vagas/busca?area=&senioridade=&aceitaIniciante=&empresa=&tecnologia=` | 4 | 200, inclusive `[]` · 400 se um filtro for comprido demais |
| `GET /estatisticas` | 4 | 200 |

Todo erro sai em **Problem Details** (`application/problem+json`), pelo
`TratadorDeErros`. Nenhuma rota devolve 500 nem a pilha do erro no corpo.

---

## As decisões, aula por aula

O porquê de cada escolha, para responder a pergunta "por que assim, e não do
outro jeito?". O comentário em cima de cada trecho do código diz a mesma
coisa, no lugar em que ela acontece.

### Aula 05 · o PostgreSQL no Supabase

| Decisão | Onde | Por quê |
| --- | --- | --- |
| A senha no `.env`, lido por `spring.config.import` | `application.properties`, `.gitignore`, `.env.example` | o `application.properties` vai para o GitHub, e a senha não pode ir junto. O `.env.example` mostra o formato sem o segredo |
| `ddl-auto=update` | `application.properties` | cria a tabela e a coluna que faltam e nunca apaga nada, por isso o dado sobrevive. Ele não renomeia, não troca tipo e não remove coluna |
| `spring.sql.init.mode=always` e `defer-datasource-initialization` | `application.properties` | num banco que não é de memória, a carga só roda se alguém mandar. E ela roda depois de o Hibernate criar as tabelas |
| A carga só insere o que falta (`ON CONFLICT DO NOTHING`, `WHERE NOT EXISTS`) | `dados/*.sql` | ela roda a cada subida: sem isso, cada reinício duplicaria os dados, ou traria de volta o que alguém apagou |
| Nenhum `id` escrito à mão na carga | `dados/*.sql` | quem numera é o banco. Com o id escrito, o primeiro `POST` colidiria com ele |
| No máximo 3 conexões (`hikari.maximum-pool-size`) | `application.properties` | o plano grátis aceita poucas conexões ao mesmo tempo, e a equipe inteira roda junta |

### Aula 07 · as tabelas ligadas

| Decisão | Onde | Por quê |
| --- | --- | --- |
| `@ManyToOne(fetch = LAZY)` da vaga para a empresa | `model/Vaga` | vira a coluna `empresa_id` com chave estrangeira: o banco recusa vaga de empresa que não existe. LAZY faz a empresa só vir quando alguém pede |
| `@OneToMany(mappedBy = "empresa")` | `model/Empresa` | o outro lado da mesma coluna. Sem o `mappedBy`, o Hibernate criaria uma terceira tabela para o mesmo vínculo |
| `@ManyToMany` com `Set`, e não `List` | `model/Vaga` | a tabela `vaga_tecnologia` só guarda as duas chaves. A mesma tecnologia duas vezes não faz sentido, e uma `List` é apagada e regravada inteira a cada mudança |
| A candidatura é uma entidade, e não um `@ManyToMany` | `model/Candidatura` | ela tem dado próprio, a data. A tabela do meio de um `@ManyToMany` não guarda nada além das chaves |
| `unique (pessoa_id, vaga_id)` | `model/Candidatura` | a regra "uma candidatura por pessoa por vaga" escrita no banco: vale até para dois cliques no mesmo instante |
| O cliente manda o **slug** e o **nome** da tecnologia, e não ids | `dto/VagaEntrada`, `service/VagaService` | o contrato não mudou para quem chama. Quem troca o texto pela entidade é o service, e um texto que não existe é 400, e não 500 |
| `open-in-view=false` | `application.properties` | ligado, um `v.empresa()` esquecido vira um select escondido (o N+1). Desligado, vira `LazyInitializationException` na hora, no seu teste |
| `@EntityGraph` nos métodos do repository | `repository/VagaRepository`, `repository/CandidaturaRepository` | busca a vaga e a empresa no mesmo select, com um join, em vez de 1 select mais 1 por vaga |
| Empresa com vagas não se apaga, e não há cascade | `service/EmpresaService` | apagar uma empresa não pode levar vagas e candidaturas junto sem ninguém decidir. A resposta é 409, com o motivo |
| Os DTOs de saída são achatados (`empresaSlug`, `vagaTitulo`) | `dto/*Resposta` | uma entidade com relação dentro de outra no JSON vira serialização circular. O DTO decide o que sai |

### Aula 08 · consultas, paginação e transações

| Decisão | Onde | Por quê |
| --- | --- | --- |
| Query methods (`findByEmpresaSlug`, `countBy…`, `ContainingIgnoreCase`) | `repository/*` | o Spring Data lê o nome do método e escreve o SQL. Atravessa relação: `EmpresaSlug` vira `where empresa.slug = ?` |
| `@Query` com os filtros opcionais `(:x is null or …)` | `repository/VagaRepository.buscar` | a busca filtra no banco: volta só o que sai na resposta |
| `cast(:area as String)` no `@Query` | `repository/VagaRepository.buscar` | no PostgreSQL, um parâmetro `null` chega sem tipo, e `lower()` dele dá erro. Sem o cast, a busca sem filtro responde 500 |
| `exists (…)` no filtro por tecnologia | `repository/VagaRepository.buscar` | um join repetiria a vaga uma vez por tecnologia que casasse. O `exists` só pergunta se existe |
| `select new …Contagem(…)` com `group by` | `repository/VagaRepository`, `dto/Contagem` | o banco conta e devolve uma linha por grupo, e nenhuma vaga atravessa a rede. Isso é uma projeção |
| `Pageable` com `@PageableDefault(size = 5, sort = "id")` | `controller/VagaController` | `?page=&size=&sort=` viram um `Pageable`, e o banco faz o `offset … fetch first`. Sem `sort`, a ordem é a do id, e a página não muda de um pedido para o outro |
| `max-page-size=20` | `application.properties` | sem teto, `?size=100000` traria a tabela inteira, que é o que a paginação existe para evitar |
| A resposta é um `Pagina<T>` nosso, e não o `Page` do Spring | `dto/Pagina` | o JSON do `Page` é detalhe interno do Spring Data e muda de versão para versão. O contrato da API é nosso |
| `?sort=salario` responde 400 | `exception/TratadorDeErros` | é erro de quem chamou. Sem o handler da `PropertyReferenceException`, seria 500 |
| `@Transactional` no lote | `service/CandidaturaService.candidatarEmLote` | sem ele, cada `save` é uma transação própria, e a vaga que não existe falha com as anteriores já gravadas. Com ele, a exceção desfaz tudo |
| `@Transactional` no `PUT` da vaga, sem `save` | `service/VagaService.trocar` | dentro da transação, a vaga lida é vigiada, e o Hibernate escreve o `update` sozinho no fim (dirty checking) |
| `@Transactional(readOnly = true)` na listagem | `service/VagaService.listar` | só lê: o Hibernate não precisa vigiar nada. É documentação que executa |
| `@Modifying @Query("delete …")` | `repository/CandidaturaRepository` | apaga todas as candidaturas da pessoa num `delete` só. O `deleteBy…` derivado do nome carregaria uma por uma |
| `@Transactional` no `DELETE` da pessoa | `service/PessoaService.apagar` | as candidaturas e a pessoa saem juntas, ou nenhuma sai. Sem transação, o `delete` do `@Modifying` nem roda |

---

## Mudanças de contrato

O que mudou para quem **chama** a API, como a tela do Next.js:

| Aula | Rota | Antes | Depois |
| --- | --- | --- | --- |
| 07 | `POST`/`PUT /vagas` | — | aceita `"tecnologias": ["Java", …]`, opcional. Ausente ou `[]` = nenhuma |
| 07 | `GET /vagas…` | — | cada vaga traz `"tecnologias"`, em ordem alfabética |
| 07 | `DELETE /empresas/{slug}` | 204 sempre | 409 se a empresa tem vagas |
| 07 | `GET /vagas/busca` | `area`, `senioridade`, `aceitaIniciante` | também `empresa` (slug) e `tecnologia` (nome), filtrados em Java até a aula 08 |
| 08 | `GET /vagas` | uma lista: `[ … ]` | uma página: `{ "conteudo": [ … ], "pagina", "tamanho", "totalDeElementos", "totalDePaginas" }`, 5 por página por padrão |
| 08 | `DELETE /pessoas/{id}` | 409 se a pessoa tinha candidaturas | 204, e as candidaturas vão junto |
| 08 | `GET /empresas` | todas | aceita `?nome=` |

---

## A tabela da frente 4

Quantas vagas atravessam a rede, do banco para o Java, para cada resposta
sair:

| Rota | aula 05 | aula 08 |
| --- | --- | --- |
| `GET /vagas/busca?area=Dados` | 12 vagas para devolver 3 | 3 |
| `GET /estatisticas` | 12 vagas para contar | 0: só números |

Com 12 vagas, a diferença não se sente. Com 12 mil, a coluna "aula 05" seria
a tabela inteira a cada pedido.

---

## Boas práticas que valem o projeto inteiro

| Prática | Como aparece aqui |
| --- | --- |
| **Camadas separadas** | nenhum controller tem `if` de regra nem `for`: cada método é uma linha de decisão, e o resto é do service |
| **Injeção por construtor, campo `final`** | nenhuma classe da casa faz `new` de outra. O Spring entrega as dependências no construtor |
| **Entidade não sai pela API** | o que entra é `…Entrada`, o que sai é `…Resposta`. A entidade fica do lado de dentro |
| **Validação na entrada** | `@Valid` no corpo e `@Validated` com `@Size` nos parâmetros. Sem `@Valid`, as anotações são decoração |
| **Erro num lugar só** | o `TratadorDeErros`, em Problem Details. Nenhum controller tem `try/catch` |
| **O status certo** | 201 com `Location` ao criar, 204 sem corpo ao apagar, 404 para o que não existe, 400 para o erro de quem chamou, e 409 para o conflito com o que já está gravado |
| **A regra no banco também** | `unique` no slug, no e-mail e no par da candidatura, e chave estrangeira na vaga: vale até para quem não passar pela API |
| **Detalhe interno fica no log** | o erro do banco vai para o log com a mensagem original. O cliente recebe uma frase que não ensina nada sobre as tabelas |
| **Ordem explícita** | toda lista tem `order by` ou `Sort`. Sem ele, o banco não promete ordem nenhuma |
| **Segredo fora do Git** | `.env` no `.gitignore` e `.env.example` no repositório |
| **Um commit por pessoa, e PR com revisão** | uma branch por frente (`frente-1/paginacao`), um PR por frente com a prova, e revisão cruzada antes do merge |

---

## Testes

```bash
./mvnw test     # Mac e Linux
mvnw.cmd test   # Windows
```

Tem um teste só, o `contextLoads` que veio do Initializr. Ele parece vazio e
não é: o `@SpringBootTest` sobe a aplicação inteira antes de chamá-lo. Se um
bean não encontra outro, se uma entidade está mal mapeada ou se um `@Query`
cita um campo que não existe, o teste falha.

O banco do teste é um **H2 em memória** (`src/test/resources/application.properties`
e a dependência `h2` com `<scope>test</scope>` no `pom.xml`). Ele nasce e morre
com o teste, e roda sem internet, sem `.env` e sem mexer no banco de ninguém.
A aplicação de verdade nunca usa o H2.

---

## O que ficou em aberto

- **Apagar uma vaga com candidaturas responde 409.** O banco recusa, pela
  chave estrangeira. A pessoa leva as candidaturas junto, e a empresa recusa
  se tem vagas. Para a vaga, a escolha entre apagar junto e recusar com uma
  mensagem própria, como a empresa, ficou para a equipe defender.
- **Não há login.** Qualquer um lista as pessoas e apaga uma vaga, e a
  `Pessoa` não tem senha.
- **O teste é só o `contextLoads`.** Nenhuma rota é testada automaticamente:
  quem confere é o `requisicoes.http`, à mão.
- **Não há documentação gerada do código.** O mapa das rotas é a tabela acima.

Os três últimos são as trilhas do **"Para continuar"** da aula 09, opcionais e
sem nota: testes com MockMvc, OpenAPI com o springdoc, Spring Security, e o
`./mvnw test` a cada push com o GitHub Actions.

---

## Detalhes que costumam pegar

**`Could not resolve placeholder 'DB_URL'`.** O `.env` não está na pasta de
onde a API subiu. Ele fica na raiz, ao lado do `pom.xml`, e o nome é `.env`,
com o ponto e sem extensão. Num clone novo, ele não vem: crie a partir do
`.env.example`.

**A subida para na conexão com o banco.** Há três causas comuns:

- o projeto do Supabase pausou: o grátis pausa depois de uma semana sem uso.
  Abra o painel e clique em **Restore**, que leva alguns minutos;
- você usou a conexão direta, e não o **Session pooler**;
- o user está só `postgres`, sem o `.algumacoisa` do pooler.

**`Port 8080 was already in use`.** Outra API está rodando, num terminal
esquecido ou na IDE. Pare a outra, ou suba com `--server.port=8081` e troque o
`@base` do `requisicoes.http`.

**`LazyInitializationException`.** Um método leu uma relação LAZY
(`v.empresa()`) depois de a conexão fechar. A correção é buscar junto: um
`@EntityGraph` no método do repository. Não é ligar o `open-in-view`.

**A busca sem filtro dá 500 e o log fala em `lower(bytea)`.** Falta o
`cast(:x as String)` no `@Query`.

**O starter mudou de nome no Spring Boot 4.** Os nomes são
`spring-boot-starter-webmvc` e `spring-boot-starter-webmvc-test`, e não
`spring-boot-starter-web` e `spring-boot-starter-test`.

**`GET /vagas/abc` dá 400, e não 404.** É o esperado: o id é `Long`, e o
texto nem chega ao controller. O 404 se confere com `/vagas/999`.

**O id pulou um número.** Um `INSERT` recusado, como um e-mail repetido ou o
lote desfeito, já tinha pedido um número ao banco, e número pedido não volta.
Id identifica, não conta.

**Mudei um `.sql` de carga e nada aconteceu.** A carga só insere com a tabela
vazia, ou o que ainda não está lá. Para ver a carga nova, use um projeto novo
no Supabase.

## Equipe

| Integrante | Frente | O que fez |
| --- | --- | --- |
| **Camilla Fernandes Oliveira de Lima Freire** | 1 · Vaga | O recurso principal: o CRUD, os DTOs, a validação, a entidade JPA, as tecnologias de cada vaga e o `GET /vagas` paginado. É a frente que puxa as outras: entregou o contrato primeiro. |
| **Bianca Nery Lima Sá** | 2 · Empresa | Quem publica as vagas: a empresa pelo slug, as vagas de uma empresa, a vaga ligada à empresa no banco e a regra de que empresa com vagas não se apaga. |
| **Maria Eduarda Vinagre Maroja Pedrosa Bezerra** | 3 · Pessoa e candidatura | Quem se candidata, e o ato de se candidatar: o CRUD da pessoa, a candidatura que liga a pessoa à vaga, o lote que grava tudo ou nada e a pessoa apagada levando as candidaturas junto. |
| **Jayne Hermínio Chaves** | 4 · Busca e números | Os filtros e as estatísticas do catálogo, feitos no banco com `@Query` e contagens. É a frente sem tabela própria: consulta o que as outras guardam. |
