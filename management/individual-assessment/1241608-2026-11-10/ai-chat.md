# Registo de conversa com IA — USLP09 / sub-issue #136

* **Aluno:** 1241608 (Gonçalo Leite)
* **Data:** 2026-11-10 (≈ 16:47 – 17:35)
* **Ferramenta:** Claude (Anthropic), modelo Claude Opus 5.5
* **Âmbito:** USLP09 — *Import a test product catalogue for a shop from orders.csv*, sub-issue **#136 · Acceptance tests first (TDD)**
* **Ficheiro de referência:** `doc/USLP09/readme.md`

> Os pedidos do aluno estão transcritos tal como foram escritos. As respostas da IA estão resumidas (pontos principais, código proposto e ficheiros alterados).

---

## 1. Orientação geral para a #136

**Pedido:**
> Estou a fazer a USLP09 a ver doc/USLP09/readme.md. Para a subtask #136 vou começar a criar o esqueleto dos ficheiros e dos testes, guia me para perceber se estou a fazer as coisas corretamente

**Resposta (resumo):**
* A IA leu o readme e verificou o que já existia: `CatalogueProduct`, `CatalogueReadResult`, `ProductCatalogueReader` e `ProductCatalogueReaderTest`, todos ainda vazios.
* Explicou o objetivo da #136: **testes escritos a sério e código de produção só para compilar** (records completos, métodos a lançar `UnsupportedOperationException`) e `@Disabled` em cada classe de teste.
* Fez uma tabela com o código de produção mínimo: `CatalogueProduct`, `CatalogueReadResult`, `CatalogueImportResult`, `ProductCatalogueReader`, `ProductCatalogueDao`, `JdbcProductCatalogueDao`, `ProductCatalogueImporter` e o construtor de 5 parâmetros do `BackOfficeConsoleUI`.
* Fez outra tabela com as classes de teste e a sub-issue em que cada uma é ativada: Reader → #137, DAO → #139, Importer e UI → #140.
* Apontou armadilhas a evitar:
  * não pôr `@Disabled` na classe `BackOfficeConsoleUITest`, que já tem testes;
  * no Mockito, os tipos têm de bater certo (`Integer` e não `Long`, cooling como `int` 1/0);
  * os parâmetros começam no índice 2;
  * o `RealDataFixture` é package-private;
  * a app-two não tem Mockito.
* Explicou o critério de "Done": `mvn -B clean verify` → BUILD SUCCESS com os testes *skipped*, e o Red confirmado quando se tira o `@Disabled`.

## 2. O que verificar no `ProductCatalogueImporterTest`

**Pedido:**
> tendo em conta a issue #136 estou a começar pelo ProductCatalogueImporterTest, que vou ter q verificar o que?

**Resposta (resumo):**
* Montagem: o DAO é um mock do Mockito e o reader é o verdadeiro, a ler um ficheiro do `@TempDir`.
* Os 5 testes e as regras que cobrem: D2 (`unknownShopReadsAndSavesNothing`), AC5 (`savesWithPrice10AndStock5`), A5 (`returnsHowManyWereSaved`), `noProductsSavesNothing` e AC2 (`trimsTheShopName`).
* Dicas:
  * não misturar matchers com valores soltos;
  * comparar com os literais `eq(10.0)` e `eq(5)`, e não com as constantes;
  * usar um ficheiro inexistente para provar a D2.

## 3. Correção: o aluno estava no `ProductCatalogueReaderTest`

**Pedido:**
> enganei me estou a fazer o ProductCatalogueImporterTest, e ja fiz o realOrdersFile

**Resposta (resumo):**
* A IA leu o ficheiro e viu que o trabalho estava no `ProductCatalogueReaderTest`.
* Confirmou que o `realOrdersFile()` estava correto (procura `../data` e `data`, como o `RealDataFixture`).
* **Problema encontrado:** a classe chamava-se `ProductCatalogueReaderTest_Test`. O Surefire não a corria, e o build ficaria verde sem testar nada.
* Propôs o helper `write(...)`/`ordersFile(...)` e descreveu o que cada um dos 14 testes verifica.

## 4. Revisão do ficheiro e onde pôr os testes

**Pedido:**
> volta a rever o ficheiro, crio os próximos testes dentro da class apos o RealDataFixture certo?

**Resposta (resumo):**
* Sim, os testes vão dentro da classe, a seguir aos helpers.
* Correções pedidas:
  * o nome da classe continuava com `_Test`;
  * o método tinha passado a chamar-se `RealDataFixture()`. Devia ser `realOrdersFile()`, porque os métodos começam por minúscula e porque já existe uma classe com esse nome;
  * tirar o espaço em `@Disabled ("...")`.
* Lembrou que o código de produção ainda estava vazio e deu o código mínimo dos dois records e do `read(...)`.

## 5. Helpers

**Pedido:**
> fiz alguns helpers, vou precisar de mais?

**Resposta (resumo):**
* `ordersFile(...)` e `line(...)` estão bons. Foi boa ideia receber os valores como `String`, porque permite escrever `abc`, `0` e `maybe` nos testes de erro.
* Aviso: no `line(shop, product, ...)` a ordem é diferente da do CSV.
* Faltavam dois helpers: `product(result, name)` (falha com `AssertionError` se o produto não existir) e `names(result)`.
* O teste das colunas em falta escreve a linha má diretamente, porque o `line()` gera sempre 8 colunas.

## 6. Ajuda em cada teste do Reader

**Pedido:**
> facilita me a fazer cada um teste para este ficheiro

**Resposta (resumo):**
* A IA viu que os 14 testes já estavam escritos e de acordo com o readme.
* Propôs três melhorias:
  * `findsTheShopWhateverTheCase` verificar `assertEquals(20, expected.size())`, porque senão passa com um reader que não faz nada;
  * os testes de erro incluírem uma linha válida e verificarem `"Line 2"` (D4);
  * verificar o tamanho da lista antes do `get(0)`.
* Notou a diferença `errors` (nos testes) / `problems` (no readme): as duas palavras têm de ficar iguais.

## 7. Correção do `ProductCatalogueReaderTest`

**Pedido:**
> corrige me o ficheiro e envia o teste completo e corrigido e indica as alterações que fizeste para perceber

**Resposta (resumo):**
* A IA reescreveu `JavaApp/shared-library/src/test/java/com/example/importer/ProductCatalogueReaderTest.java` (14 testes):
  1. `assertEquals(20, expected.size())` no `findsTheShopWhateverTheCase`;
  2. uma linha válida (*Gelado*) e a verificação de `"Line 2"` nos testes de peso inválido, volume zero e cooling inválido;
  3. `assertEquals(1, size())` antes do `get(0)` em dois testes;
  4. Javadoc na classe e nos helpers.

## 8. Erro de compilação

**Pedido:**
> ok o que eu tenho que fazer para o erro desaparecer?

**Resposta (resumo):**
* Os erros vinham das classes de produção vazias.
* A IA deu o código completo de:
  * `CatalogueProduct`, um record `(String name, double weight, double volume, boolean refrigerated)`;
  * `CatalogueReadResult`, um record `(List<CatalogueProduct> products, List<String> errors)`;
  * `ProductCatalogueReader.read(Path, String) throws IOException`, a lançar `UnsupportedOperationException`.

## 9. Dúvida: só foram criados os parâmetros?

**Pedido:**
> somente se criou os parametros dentro da class para que o ficheiro de teste que estou a trabalhar nao de problemas certo?

**Resposta (resumo):**
* Quase. Os records ficam já completos e definitivos: o Java gera o construtor, os getters, o `equals` e o `toString`.
* O reader só tem a assinatura. A lógica é feita na #137.
* Isto é a fase Red do TDD.

## 10. A #136 ainda não estava completa

**Pedido:**
> ok, mas a task #136 ainda nao esta completa certo? ainda faltam os outros ficheiros de teste

**Resposta (resumo):**
* Faltavam o `ProductCatalogueImporterTest`, o `JdbcProductCatalogueDaoTest` e os 6 testes do `BackOfficeConsoleUITest`, cada um com o código de produção mínimo de que precisa.
* Ordem sugerida: Importer → DAO → UI. No fim: 32 testes skipped e um commit.

## 11. Início do `ProductCatalogueImporterTest`

**Pedido:**
> ok entao ajuda me a começar a fazer os testes da ProductCatalogueImporterTest

**Resposta (resumo):**
* O `ProductCatalogueDao` estava como `class` e tinha de passar a `interface`.
* Código dado:
  * a interface `ProductCatalogueDao`;
  * o record `CatalogueImportResult`, com `shopNotFound()`;
  * o `ProductCatalogueImporter`, com as constantes, o construtor e o método vazio;
  * a montagem do teste (`@BeforeEach` com o mock e um ficheiro da Worten);
  * os dois primeiros testes completos.
* Os outros três ficaram descritos numa tabela, para o aluno escrever.

## 12. Porquê preço 10 e stock 5

**Pedido:**
> no productcatalogueimporter porque colocaste default price a 10 e o stock a 5?

**Resposta (resumo):**
* São valores obrigatórios do enunciado: a user story e o **AC5**.
* A decisão **D3** põe-nos como constantes no `ProductCatalogueImporter`. Assim a regra fica num só sítio, pode ser testada com Mockito e não se mistura com a leitura do CSV, o DAO ou o PL/SQL.

## 13. Revisão do `ProductCatalogueImporterTest`

**Pedido:**
> fiz os outros testes ve o ficheiro e confirma me se estão corretos

**Resposta (resumo):**
* **Erro:** o campo `Path file` nunca recebia valor (ficava `null`) e era usado em três testes. Correção: apagá-lo e usar o `wortenFile`.
* Melhorias:
  * no `returnsHowManyWereSaved`, o mock devolver 1 em vez de 2, para provar que o importador usa o valor do DAO (A5);
  * no `noProductsSavesNothing`, acrescentar `assertTrue(result.shopFound())`.
* O resto estava correto.

## 14. Início do `JdbcProductCatalogueDaoTest`

**Pedido:**
> ajuda me entao para o JdbcProductCatalogueDaoTest

**Resposta (resumo):**
* A IA leu o `PlsqlDao` e o `JdbcShopDaoTest`, que serviu de modelo.
* Código dado:
  * o esqueleto de `JdbcProductCatalogueDao extends PlsqlDao implements ProductCatalogueDao`;
  * a montagem do teste, com mocks de `DataSource`, `Connection` e `CallableStatement`;
  * dois testes do `findShopId`.
* Os outros cinco ficaram numa tabela.
* Cuidados explicados: `times(2)` nos parâmetros repetidos, os tipos no `setObject` (cooling 1/0 como `int`) e o `thenReturn(7, 0)`.

## 15. Testes restantes do DAO e a ligação à base de dados

**Pedido:**
> ajuda me a fazer os testes restantes e explica me a associação á base de dados

**Resposta (resumo):**
* A IA acrescentou 5 testes a `JavaApp/shared-library/src/test/java/com/example/dao/JdbcProductCatalogueDaoTest.java`, que ficou com 7:
  * `saveCatalogueCallsTheFunctionOncePerProduct`
  * `saveCatalogueCountsOnlyTheNewProducts`
  * `saveCatalogueCommitsOnce`
  * `saveCatalogueRollsBackAndThrowsOnError`, que verifica também `never().commit()`
  * `findShopIdWrapsSqlException`
* Explicou a ligação à base de dados:
  * em produção, o caminho é Importer → DAO → `PlsqlDao`/JDBC → função PL/SQL no Oracle XE;
  * o DataSource abre a ligação, `prepareCall("{? = call fn(?, …)}")` prepara a chamada, o `?` nº 1 é o retorno e os parâmetros começam no 2;
  * `execute()` e `getInt(1)` correm a função e leem o valor, e no fim há commit ou rollback.
  * cada camada tem o seu papel, e o Java nunca escreve SQL (NFR08);
  * nos testes, os mocks substituem as peças JDBC. O `verify` confirma o pedido que seria enviado (NFR11) e as funções SQL são testadas por blocos anónimos na #138 (NFR10).

## 16. Testes da UI

**Pedido:**
> ajuda me a fazer esses 6 testes que faltam para conseguir fechar corretamente esta subtask

**Resposta (resumo):**
* Alterações em `JavaApp/app-two/src/main/java/com/example/apptwo/ui/BackOfficeConsoleUI.java`:
  * a constante `PRODUCTS_FLAG = "feature.importProducts"`;
  * o campo `catalogueImporter`;
  * um construtor de 5 parâmetros;
  * o construtor de 4 parâmetros passou a chamar o de 5 com `null`, por isso os testes antigos não mudam;
  * a opção 6 no menu fica para a #140.
* Alterações em `JavaApp/app-two/src/test/java/com/example/apptwo/ui/BackOfficeConsoleUITest.java`:
  * o fake `FAKE_CATALOGUE_DAO`, que só encontra a Worten;
  * os helpers `runWithCatalogue(...)` e `wortenOrdersFile()`, este com um `@TempDir`;
  * um `@AfterEach` que limpa a flag;
  * os 6 testes, cada um com `@Disabled` no método:
    * `menuShowsOption6`
    * `option6ImportsTheCatalogue`, que verifica também que *Casaco*, da Zara, não aparece
    * `option6ShopNotFound`
    * `option6EmptyName`, que verifica também o `Goodbye!`
    * `option6HiddenByTheFlag`
    * `option6NotAvailableWithoutImporter`
* Passos para fechar a #136:
  * correr `mvn -B clean verify`, que tem de dar BUILD SUCCESS com 32 testes skipped e sem falhas nos testes antigos;
  * fazer a prova do Red;
  * fazer o commit `#136 ...` e fechar a issue.

## 17. Registo da conversa

**Pedido:**
> cria me um ficheiro com o registo da nossa conversa deste chat! para criar aqui management/individual-assessment/1241608-2026-11-10/ai-chat.md

**Resposta:** este ficheiro.

---

## Ficheiros criados ou alterados pela IA nesta sessão

| Ficheiro | Alteração |
| :--- | :--- |
| `JavaApp/shared-library/src/test/java/com/example/importer/ProductCatalogueReaderTest.java` | Revisto e corrigido (14 testes) |
| `JavaApp/shared-library/src/test/java/com/example/dao/JdbcProductCatalogueDaoTest.java` | Acrescentados 5 testes (7 no total) |
| `JavaApp/app-two/src/main/java/com/example/apptwo/ui/BackOfficeConsoleUI.java` | `PRODUCTS_FLAG`, campo `catalogueImporter`, construtor de 5 parâmetros |
| `JavaApp/app-two/src/test/java/com/example/apptwo/ui/BackOfficeConsoleUITest.java` | Fake DAO, helpers, `@AfterEach` e 6 testes `@Disabled` |
| `management/individual-assessment/1241608-2026-11-10/ai-chat.md` | Este registo |

Os restantes ficheiros de produção (`CatalogueProduct`, `CatalogueReadResult`, `CatalogueImportResult`, `ProductCatalogueReader`, `ProductCatalogueDao`, `JdbcProductCatalogueDao` e `ProductCatalogueImporter`) e os testes do `ProductCatalogueImporterTest` foram escritos pelo aluno, com base no código e nas indicações da IA.

## Nota

A IA não conseguiu correr o Maven na máquina do aluno. A verificação final (`mvn -B clean verify`) fica a cargo do aluno.
