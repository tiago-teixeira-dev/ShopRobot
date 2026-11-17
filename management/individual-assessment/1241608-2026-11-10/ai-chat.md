SEM3PI-26-27-2DH04
Pasta

Estou a fazer a USLP09 a ver doc/USLP09/readme.md. Para a subtask #136 vou começar a criar o esqueleto dos ficheiros e dos testes, guia me para perceber se estou a fazer as coisas corretamente

Vou ler o readme da USLP09 e ver o estado atual do projeto.

Já começaste bem: os 4 ficheiros que criaste (CatalogueProduct, CatalogueReadResult, ProductCatalogueReader e ProductCatalogueReaderTest) têm os nomes e os pacotes que o readme pede. Mas ainda não consegui ler o que está lá dentro, porque a shell do teu computador ainda está a ser instalada e os ficheiros estão em pastas demasiado fundas para os copiar para aqui. Pelo tamanho (63 a 75 bytes cada), devem ter só o package e a declaração vazia. Por isso, isto é o mapa do que a #136 tem de ter no fim, para ires comparando.

O que a #136 tem de entregar

A ideia do passo 1 é simples: os testes ficam escritos a sério, e o código de produção só existe o suficiente para compilar.

1. Código de produção (só para compilar)
   Ficheiro	O que tem na #136
   domain/CatalogueProduct	record completo: String name, double weight, double volume, boolean refrigerated
   importer/CatalogueReadResult	record completo: List<CatalogueProduct> products, List<String> problems
   importer/CatalogueImportResult	record completo: boolean shopFound, List<CatalogueProduct> products, int saved, List<String> problems, mais o método estático shopNotFound() (ainda te falta este ficheiro)
   importer/ProductCatalogueReader	public CatalogueReadResult read(Path ordersFile, String shopName) throws IOException → throw new UnsupportedOperationException();
   dao/ProductCatalogueDao	interface com int findShopId(String shopName) e int saveCatalogue(int shopId, List<CatalogueProduct> products, double price, int stock)
   dao/JdbcProductCatalogueDao	extends PlsqlDao, com o mesmo construtor que o JdbcShopDao, e os dois métodos a lançar UnsupportedOperationException
   importer/ProductCatalogueImporter	as constantes DEFAULT_PRICE = 10.0 e DEFAULT_STOCK = 5, um construtor (ProductCatalogueDao, ProductCatalogueReader) e importCatalogue(String shopName, Path file) vazio
   apptwo/ui/BackOfficeConsoleUI	só o construtor novo de 5 parâmetros e a constante PRODUCTS_FLAG = "feature.importProducts". A opção 6 ainda não, porque é da #140

Duas coisas a ter em conta:

Define já as assinaturas finais, com o throws IOException incluído. Se as mudares depois, tens de mexer outra vez nos testes.
Os records têm de ficar completos porque os testes os constroem e leem (p.weight(), r.problems()…).
2. Os testes (o centro da #136)
   Classe de teste	Módulo / pacote	@Disabled
   ProductCatalogueReaderTest (14 testes)	shared-library, importer	"USLP09 in progress: enabled in #137"
   JdbcProductCatalogueDaoTest (7 testes)	shared-library, dao	"... enabled in #139"
   ProductCatalogueImporterTest (5 testes)	shared-library, importer	"... enabled in #140"
   6 testes novos em BackOfficeConsoleUITest	app-two, ui	"... enabled in #140"

Cada teste tem de ter as asserções verdadeiras, com os valores da tabela “Expected catalogue of Worten” (20 produtos, Televisor 55 = 18.0 / 145.0, Queijo = 0.45 / 0.7 / refrigerado). Um teste vazio passa sempre e não serve para o Red.

Um exemplo de como deve ficar o cabeçalho:

java
@Disabled("USLP09 in progress: enabled in #137")
class ProductCatalogueReaderTest {

    @TempDir Path tmp;
    private final ProductCatalogueReader reader = new ProductCatalogueReader();

    @Test
    void importsARepeatedProductOnce() throws IOException {
        Path f = write("""
            order_id,customer_id,item_name,store_name,weight_kg,volume_l,needs_cooling,delivery_time
            O1,C1,Livros,Worten,3.2,5.0,false,2026-10-06 18:30
            O2,C1,Livros,Worten,6.4,10.0,false,2026-10-06 18:30
            O3,C1,Livros,Worten,9.6,15.0,false,2026-10-06 18:30
            """);
        CatalogueReadResult r = reader.read(f, "Worten");
        assertEquals(1, r.products().size());
        assertEquals(3.2, r.products().get(0).weight(), 1e-9);
    }
    // helper write(String) -> Files.writeString(tmp.resolve("orders.csv"), ...)
}
Armadilhas a evitar
Não ponhas @Disabled na classe BackOfficeConsoleUITest. Essa classe já tem testes que passam e ficavam desligados também. Põe o @Disabled em cada um dos 6 métodos novos, ou junta-os numa @Nested class Uslp09 com @Disabled.
Tipos exatos no Mockito: verify(cs).setObject(2, 1) compara com um Integer. Se o DAO passar um long, um Long ou um BigDecimal, o verify falha. O mesmo vale para setObject(7, 10.0) (tem de ser Double) e para setObject(6, 1): a refrigeração vai como int 1/0, não como boolean.
Os inputs começam no índice 2, porque o 1 é o valor de retorno ({? = call ...}). Copia a montagem dos mocks do JdbcShopDaoTest ou do template em doc/NFR08/readme.md.
RealDataFixture está no pacote planning. Se for package-private, não a consegues usar a partir de importer. Nesse caso faz um pequeno helper que procura ../data/orders.csv e depois data/orders.csv.
Em app-two não há Mockito. O fake do DAO é uma classe escrita à mão dentro do teste (só encontra Worten → 1, e o saveCatalogue devolve products.size()).
Não mexas no database/ nesta subtask. Os testes SQL com blocos anónimos são da #138.
Como saber que está certo (“Done when”)
A partir de JavaApp/, corre mvn -B clean verify: tem de dar BUILD SUCCESS, com os testes novos contados como Skipped.
Faz a prova do Red: tira por momentos o @Disabled de uma classe e corre mvn -B -pl shared-library test -Dtest=ProductCatalogueReaderTest. Os testes têm de falhar com UnsupportedOperationException. Se falharem por erro de compilação, o esqueleto está incompleto. Volta a pôr o @Disabled.
Faz um só commit para a #136 (por exemplo #136 USLP09 acceptance tests (skipped) and skeletons).

Se quiseres, quando a shell do teu computador acabar de instalar, leio os ficheiros que já escreveste (e o PlsqlDao, para confirmar o construtor) e digo-te o que falta em cada um. Também posso escrever eu um dos esqueletos para servir de modelo.

tendo em conta a issue #136 estou a começar pelo ProductCatalogueImporterTest, que vou ter q verificar o que?

O ProductCatalogueImporterTest testa só a lógica do importador: a ordem dos passos, as regras do preço e do stock e a decisão de gravar ou não. A base de dados não entra (o DAO é um mock do Mockito) e o parsing do CSV também não (é verificado no ProductCatalogueReaderTest).

Montagem do teste
DAO: mock(ProductCatalogueDao.class), a que dizes o que responder com when(...).thenReturn(...).
Reader: o verdadeiro (new ProductCatalogueReader()), a ler um ficheiro pequeno escrito num @TempDir.
Importer: new ProductCatalogueImporter(dao, new ProductCatalogueReader()).
Ficheiro de teste: um CSV pequeno com o cabeçalho e 2 ou 3 linhas da Worten, por exemplo Livros e Queijo.
Os 5 testes e o que cada um verifica
Teste	Preparas (when)	Verificas	Regra
unknownShopReadsAndSavesNothing	findShopId("Nope") → 0	result.shopFound() é false e verify(dao, never()).saveCatalogue(anyInt(), anyList(), anyDouble(), anyInt())	D2: loja inexistente → nada é gravado
savesWithPrice10AndStock5	findShopId("Worten") → 1	verify(dao).saveCatalogue(eq(1), anyList(), eq(10.0), eq(5))	AC5: preço 10 e stock 5
returnsHowManyWereSaved	findShopId → 1, saveCatalogue(...) → 2	result.saved() é 2 (o importador devolve o que o DAO disse, não o tamanho da lista)	A5: os repetidos não contam
noProductsSavesNothing	findShopId("Zara") → 5, mas o ficheiro só tem linhas da Worten	saveCatalogue nunca chamado, result.saved() é 0 e shopFound() é true	ficheiro sem produtos da loja
trimsTheShopName	findShopId("Worten") → 1	chamas com "  Worten " e fazes verify(dao).findShopId("Worten")	AC2: o nome vai sem espaços para o DAO
Detalhes que fazem a diferença
No Mockito, ou usas matchers em todos os argumentos ou em nenhum. saveCatalogue(1, anyList(), 10.0, 5) dá InvalidUseOfMatchersException, por isso escreve eq(1), eq(10.0) e eq(5).
No savesWithPrice10AndStock5, compara com os números literais (eq(10.0)), não com as constantes. Se usares ProductCatalogueImporter.DEFAULT_PRICE e alguém mudar a constante para 12, o teste continua a passar e deixa de proteger a AC5.
No unknownShopReadsAndSavesNothing podes ir mais longe. Passa um caminho que não existe (tmp.resolve("nope.csv")). Se o importador lesse o ficheiro antes de procurar a loja, levava uma IOException. Assim o teste prova mesmo a D2 (“não lê o ficheiro”).
Se quiseres, confirma também o que foi enviado ao DAO. Com um ArgumentCaptor<List<CatalogueProduct>> vês que a lista tem os produtos certos (2 produtos, Livros com 3.2). Não é obrigatório, mas reforça o teste.
Os métodos de teste levam throws IOException, porque o importCatalogue vai declarar essa exceção.
Mete o @Disabled("USLP09 in progress: enabled in #140") na classe.
O que tem de existir para compilar
O record CatalogueImportResult(boolean shopFound, List<CatalogueProduct> products, int saved, List<String> problems), já completo.
A interface ProductCatalogueDao com findShopId e saveCatalogue.
A classe ProductCatalogueImporter com o construtor e o método importCatalogue(String shopName, Path file) a lançar UnsupportedOperationException.
Confirma que o pom.xml do shared-library tem a dependência mockito-core (e mockito-junit-jupiter, se usares @Mock / @ExtendWith).

Quando tirares o @Disabled por momentos para ver o Red, os 5 testes têm de falhar com UnsupportedOperationException. Se algum passar, é sinal de que não está a verificar nada.

enganei me estou a fazer o ProductCatalogueImporterTest, e ja fiz o realOrdersFile

Verificando a correção sobre o ficheiro de catálogo.

Vou tentar ler o teu ficheiro para ver o realOrdersFile.

Pelo que está no teu disco, estás a trabalhar no ProductCatalogueReaderTest: o ProductCatalogueImporterTest ainda está vazio. Respondo para o Reader.

O que já fizeste está bem

O realOrdersFile() está correto. Procura ../data/orders.csv (quando o Maven corre a partir de shared-library) e data/orders.csv (quando o IDE corre a partir de JavaApp), tal como o RealDataFixture. As constantes HEADER e DELTA, o @TempDir e o reader como campo também estão certos.

Um problema a corrigir já

O ficheiro chama-se ProductCatalogueReaderTest.java, mas a classe chama-se ProductCatalogueReaderTest_Test. Compila na mesma, porque a classe não é public. Só que o Surefire só corre classes cujo nome acabe em Test, e esta acaba em _Test. Quando tirasses o @Disabled na #137, os testes nunca correriam e o build dava verde sem testar nada. Muda o nome para class ProductCatalogueReaderTest.

(Pormenor: tira o espaço em @Disabled ("...").)

Falta um helper para os ficheiros pequenos

Quase todos os testes escrevem um CSV no @TempDir. Junta um helper ao lado do realOrdersFile():

java
private Path write(String... lines) throws IOException {
Path f = tempDir.resolve("orders.csv");
Files.writeString(f, HEADER + String.join("\n", lines) + "\n");
return f;
}
O que cada um dos 14 testes verifica

Com o ficheiro real (realOrdersFile()):

Teste	Verifica
readsTheWortenCatalogueFromTheRealFile	"Worten" dá 20 produtos. Televisor 55 tem 18.0 kg, 145.0 L e refrigerated false. Queijo tem 0.45 kg, 0.7 L e refrigerated true. Usa assertEquals(..., DELTA) nos double
findsTheShopWhateverTheCase	"worten", "WORTEN" e "  Worten " dão a mesma lista. Se os records forem iguais, assertEquals(lista1, lista2) compara tudo

Com ficheiros pequenos (write(...)):

Teste	Linhas do ficheiro	Verifica
importsARepeatedProductOnce	Livros com 3.2, 6.4 e 9.6 kg	1 produto, com 3.2 kg
keepsTheVolumeOfTheLightestLine	(6.4 kg, 10 L) e depois (3.2 kg, 5 L)	3.2 kg e 5 L. A linha mais leve vem em segundo de propósito
refrigeratedIfAnyLineNeedsCooling	o mesmo produto, primeiro false e depois true	refrigerated() é true
sameProductWhateverTheCase	Livros e LIVROS	1 produto
ignoresTheLinesOfOtherShops	linhas da Zara e da Worten	com a loja Worten, só aparecem os produtos da Worten
unknownShopGivesNoProductsAndNoProblems	qualquer ficheiro, loja Nope	products() e problems() vazios
reportsALineWithMissingColumns	linha 3 com 7 colunas	1 problema que contém "Line 3", e as outras linhas são lidas
reportsAnInvalidWeight	peso abc	1 problema, e esse produto não aparece
reportsAZeroVolume	volume 0	1 problema
reportsAnInvalidCooling	cooling maybe	1 problema
sortsTheProductsByName	produtos escritos fora de ordem (Queijo, Brinquedo, Livros)	os nomes saem em ordem alfabética
missingFileThrowsIOException	tempDir.resolve("nope.csv")	assertThrows(IOException.class, () -> reader.read(f, "Worten"))

Cuidados:

Numeração das linhas: o cabeçalho é a linha 1. No reportsALineWithMissingColumns, a linha má tem de ser a segunda que passas ao write(...) para ficar na linha 3.
Nos testes de erro, verifica também o lado bom. Por exemplo, que as linhas válidas continuam a ser lidas (D4). Se não, um reader que devolve sempre uma lista vazia passa o teste.
Os métodos levam throws IOException, por causa do write e do read.

Quando acabares este, passo-te o mesmo guia para o ProductCatalogueImporterTest (a tabela da resposta anterior já se aplica a esse).

volta a rever o ficheiro, crio os próximos testes dentro da class apos o RealDataFixture certo?

Sim: os testes vão dentro da classe, a seguir ao método auxiliar, antes da } final (linha 30). Mas revi o ficheiro e há três coisas a corrigir antes de continuares.

1. A classe continua com o nome errado (linha 10)
   java
   class ProductCatalogueReaderTest_Test {   // ✗
   class ProductCatalogueReaderTest {        // ✓

Com _Test no fim, o Maven nunca corre estes testes.

2. O método passou a chamar-se RealDataFixture() (linha 21)

Estava melhor como realOrdersFile(). Há duas razões:

Em Java, os métodos começam por minúscula (camelCase). Só as classes começam por maiúscula.
RealDataFixture já é o nome de uma classe do pacote planning. Quem ler RealDataFixture() pensa num construtor.

Volta a pôr:

java
private static Path realOrdersFile() {

Aproveita e tira o espaço em @Disabled ("...").

3. O código de produção ainda está vazio, por isso os testes não compilam

ProductCatalogueReader, CatalogueReadResult e CatalogueProduct são só class X {}. Quando escreveres o primeiro reader.read(...) ou p.weight(), o IntelliJ vai sublinhar a vermelho. Para a #136 precisas disto:

java
// domain/CatalogueProduct.java
public record CatalogueProduct(String name, double weight, double volume, boolean refrigerated) {
}

// importer/CatalogueReadResult.java
public record CatalogueReadResult(List<CatalogueProduct> products, List<String> problems) {
}

// importer/ProductCatalogueReader.java
public class ProductCatalogueReader {
public CatalogueReadResult read(Path ordersFile, String shopName) throws IOException {
throw new UnsupportedOperationException("USLP09: implemented in #137");
}
}

Têm de ser record e não class. Assim tens já os getters (name(), weight()…) e o equals, que o findsTheShopWhateverTheCase precisa para comparar listas.

A ordem dentro da classe
java
@Disabled("USLP09 in progress: enabled in #137")
class ProductCatalogueReaderTest {
// constantes, @TempDir, reader          ← já tens

    // helpers: realOrdersFile(), write(...) ← já tens um, falta o write

    @Test
    void readsTheWortenCatalogueFromTheRealFile() throws IOException {
        CatalogueReadResult r = reader.read(realOrdersFile(), "Worten");
        assertEquals(20, r.products().size());
        // ...Televisor 55 e Queijo
    }

    @Test
    void findsTheShopWhateverTheCase() throws IOException { ... }

    // ...os outros 12
}

Os helpers podem ficar em cima, como tens, ou no fim da classe. As duas opções estão certas; o importante é seres coerente com os outros testes do projeto.

Imports que vais precisar:

java
import org.junit.jupiter.api.Test;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;

Quando tiveres os primeiros dois ou três testes escritos, diz-me e eu revejo-os.

fiz alguns helpers, vou precisar de mais?

Está bem feito. Corrigiste o nome da classe e o realOrdersFile(), e os dois helpers novos são bons:

ordersFile(String... lines) junta o cabeçalho e as linhas que lhe passas e devolve o ficheiro. É exatamente o que é preciso.
line(...): foi boa ideia receber o peso, o volume e o cooling como String. Assim consegues escrever "abc", "0" e "maybe" nos testes de erro.

Um aviso: no line(shop, product, ...) a loja vem primeiro, mas no CSV o produto vem antes da loja. O helper monta a linha bem. O risco está ao escrever os testes: é fácil trocar os dois argumentos, por exemplo line("Livros", "Worten", ...). Se preferires, muda a ordem para line(product, shop, ...), igual à do ficheiro.

Ainda te faltam 2 helpers

1. Ir buscar um produto pelo nome. O readsTheWortenCatalogueFromTheRealFile tem de verificar o Televisor 55 e o Queijo, e com uma lista de 20 não queres usar get(17):

java
private static CatalogueProduct product(CatalogueReadResult result, String name) {
return result.products().stream()
.filter(p -> p.name().equals(name))
.findFirst()
.orElseThrow(() -> new AssertionError("Product not found: " + name));
}

O AssertionError faz o teste falhar com uma mensagem clara, em vez de dar uma NullPointerException.

2. Os nomes da lista, por ordem. Serve para o sortsTheProductsByName e o ignoresTheLinesOfOtherShops:

java
private static List<String> names(CatalogueReadResult result) {
return result.products().stream().map(CatalogueProduct::name).toList();
}

Com ele escreves assertEquals(List.of("Brinquedo", "Livros", "Queijo"), names(r));.

Não precisas de mais nenhum. Só o reportsALineWithMissingColumns fica de fora do line(), porque o line() gera sempre 8 colunas. Nesse teste escreve a linha má diretamente como texto:

java
Path f = ordersFile(
line("Worten", "Livros", "3.2", "5.0", "false"),
"O00002,C0001,Queijo,Worten,0.45,0.7,true");   // 7 colunas → linha 3

Os imports que vão faltar são org.junit.jupiter.api.Test, java.util.List, com.example.domain.CatalogueProduct e static org.junit.jupiter.api.Assertions.*. Para o List e o CatalogueProduct compilarem, os records também têm de estar feitos.

facilita me a fazer cada um teste para este ficheiro

Já tens quase todos os testes escritos. Deixa-me ver o resto do ficheiro.

Os 14 testes já estão todos no ficheiro e batem com a tabela do readme. Não há nenhum teste para criar de raiz: falta só corrigir uns pormenores e pôr o código de produção a compilar, que ainda está vazio.

1. O que impede de compilar (resolve primeiro)

CatalogueProduct, CatalogueReadResult e ProductCatalogueReader continuam a ser class X {}, por isso reader.read(...), result.products() e p.weight() dão erro. Substitui pelos seguintes:

java
// shared-library/src/main/java/com/example/domain/CatalogueProduct.java
package com.example.domain;

/** One product of the test catalogue, read from the orders file. */
public record CatalogueProduct(String name, double weight, double volume, boolean refrigerated) {
}
java
// shared-library/src/main/java/com/example/importer/CatalogueReadResult.java
package com.example.importer;

import com.example.domain.CatalogueProduct;
import java.util.List;

/** The distinct products of one shop and the problems found while reading. */
public record CatalogueReadResult(List<CatalogueProduct> products, List<String> errors) {
}
java
// shared-library/src/main/java/com/example/importer/ProductCatalogueReader.java
package com.example.importer;

import java.io.IOException;
import java.nio.file.Path;

/** Reads the distinct products of one shop from orders.csv (USLP09). */
public class ProductCatalogueReader {

    public CatalogueReadResult read(Path ordersFile, String shopName) throws IOException {
        throw new UnsupportedOperationException("USLP09: implemented in #137");
    }
}

Atenção ao nome do campo: os testes usam result.errors(), mas o readme chama-lhe problems. Um dos dois tem de mudar. Ou ficas com errors (como acima) e corriges a palavra no readme, ou mudas para problems nos testes. O que importa é ficar igual nos dois sítios.

2. Três melhorias nos testes

a) findsTheShopWhateverTheCase passa com um reader que não faz nada. Se o read devolver sempre uma lista vazia, as quatro listas são iguais e o teste dá verde. Acrescenta, logo a seguir à primeira linha:

java
assertEquals(20, expected.size());

b) Os testes de erro não provam que as outras linhas continuam a ser lidas (D4). No reportsAnInvalidWeight, no reportsAZeroVolume e no reportsAnInvalidCooling, junta uma linha válida e verifica que ela aparece. Por exemplo:

java
Path file = ordersFile(
line("Worten", "Livros", "abc", "5.0", "false"),
line("Worten", "Gelado", "0.8", "1.6", "true"));

CatalogueReadResult result = reader.read(file, "Worten");

assertEquals(List.of("Gelado"), names(result));
assertEquals(1, result.errors().size());
assertTrue(result.errors().get(0).contains("Line 2"), result.errors().get(0));

Faz o mesmo nos outros dois, trocando só o valor mau ("0" no volume e "maybe" no cooling).

c) Opcional: verificar o tamanho da lista antes do get(0). No keepsTheVolumeOfTheLightestLine e no refrigeratedIfAnyLineNeedsCooling, um assertEquals(1, ...size()) antes do get(0) faz o teste falhar com uma mensagem clara, em vez de um IndexOutOfBoundsException. Não é obrigatório.

3. Já está certo
   A linha 3 do reportsALineWithMissingColumns está bem contada (cabeçalho, Livros, linha má).
   No importsARepeatedProductOnce, a linha mais leve não é a primeira. Assim o teste apanha um reader que guarde só a primeira linha que encontra.
   Usar Artigo sobredimensionado da Celeiro no teste do cooling foi boa escolha: no ficheiro real é o caso que tem false e true.
   O @DisplayName com o AC ou a decisão ajuda muito o QA.

Depois de criares os records e o read, corre mvn -B clean verify a partir de JavaApp/. Tem de dar BUILD SUCCESS, com 14 testes skipped. Para ver o Red, tira o @Disabled por momentos: os 14 têm de falhar com UnsupportedOperationException. Feito isso, passamos ao ProductCatalogueImporterTest.

corrige me o ficheiro e envia o teste completo e corrigido e indica as alterações que fizeste para perceber

Vou corrigir o ficheiro diretamente na tua pasta e enviar-te também uma cópia.

Substituí o ProductCatalogueReaderTest.java na tua pasta pela versão corrigida, e também a tens aqui no chat. Continua com os 14 testes, e não mudei nenhum nome de método nem nenhum @DisplayName que já existisse.

O que alterei

1. findsTheShopWhateverTheCase: acrescentei assertEquals(20, expected.size());
   Antes, um reader que devolvesse sempre uma lista vazia passava neste teste, porque as quatro listas vazias são iguais. Agora o teste confirma primeiro que a lista de referência tem os 20 produtos e só depois compara as outras.

2. reportsAnInvalidWeight, reportsAZeroVolume e reportsAnInvalidCooling: juntei uma linha válida (Gelado) a cada um
   Cada um destes testes passou a verificar três coisas:

names(result) é ["Gelado"]: o produto mau fica de fora e o bom continua a ser lido (D4, “a linha má é saltada, as outras são importadas”);
há exatamente 1 erro;
o erro diz "Line 2", porque o cabeçalho é a linha 1 e a linha má é a primeira de dados.

Antes, um reader que deitasse fora o ficheiro inteiro ao primeiro erro também passava nestes testes. Mudei também o @DisplayName destes três para dizer “and the others are read”.

3. keepsTheVolumeOfTheLightestLine e refrigeratedIfAnyLineNeedsCooling: assertEquals(1, result.products().size()) antes do get(0)
   Se o reader não juntar as linhas do mesmo produto, o teste falha com “expected 1 but was 2”, que diz logo o que está mal. Sem isto, falhava com um IndexOutOfBoundsException ou verificava o produto errado.

4. Javadoc
   Pus um comentário curto na classe e nos helpers product e names, por causa da NFR04/05. No line() deixei uma nota de que a loja vem antes do produto, ao contrário do ficheiro.

O que ainda falta para compilar

Os testes usam result.errors(), por isso o record tem de ter um campo errors. CatalogueProduct, CatalogueReadResult e ProductCatalogueReader continuam vazios. Usa o código da minha resposta anterior: o record CatalogueReadResult(List<CatalogueProduct> products, List<String> errors) e o método read a lançar UnsupportedOperationException. O readme fala em problems, por isso troca essa palavra por errors lá também, para ficarem iguais.

Depois corre mvn -B clean verify, a partir de JavaApp/. Tem de dar BUILD SUCCESS, com 14 testes skipped.

Productcataloguereadertest
Código·JAVA 

ok o que eu tenho que fazer para o erro desaparecer?

Os erros vêm dos três ficheiros de produção, que ainda estão vazios (public class X {}). O teste chama métodos que não existem: reader.read(...), result.products(), result.errors(), p.name(), p.weight()… Basta substituíres o conteúdo destes três ficheiros. Não precisas de mexer no teste.

1. shared-library/src/main/java/com/example/domain/CatalogueProduct.java
   java
   package com.example.domain;

/**
* One product of the test catalogue of a shop, read from the orders file (USLP09).
*
* @param name         product name
* @param weight       weight of one unit, in kg
* @param volume       volume of one unit, in litres
* @param refrigerated true if the product needs cooling
  */
  public record CatalogueProduct(String name, double weight, double volume, boolean refrigerated) {
  }

Este ficheiro resolve os erros em p.name(), p.weight(), p.volume() e p.refrigerated(). Um record cria estes métodos automaticamente.

2. shared-library/src/main/java/com/example/importer/CatalogueReadResult.java
   java
   package com.example.importer;

import com.example.domain.CatalogueProduct;

import java.util.List;

/**
* The result of reading the orders file for one shop (USLP09).
*
* @param products the distinct products of the shop, sorted by name
* @param errors   the problems found in the lines of the file (one message per bad line)
  */
  public record CatalogueReadResult(List<CatalogueProduct> products, List<String> errors) {
  }

Este resolve result.products() e result.errors().

3. shared-library/src/main/java/com/example/importer/ProductCatalogueReader.java
   java
   package com.example.importer;

import java.io.IOException;
import java.nio.file.Path;

/**
* Reads the distinct products of one shop from the orders file (USLP09).
  */
  public class ProductCatalogueReader {

  /**
    * Reads the products of the given shop.
    *
    * @param ordersFile the orders file
    * @param shopName   the name of the shop (case and surrounding spaces are ignored)
    * @return the distinct products of the shop and the problems found
    * @throws IOException if the file cannot be read
      */
      public CatalogueReadResult read(Path ordersFile, String shopName) throws IOException {
      throw new UnsupportedOperationException("USLP09: implemented in #137");
      }
      }

Este resolve reader.read(...). O throws IOException é preciso por causa do missingFileThrowsIOException, e o UnsupportedOperationException fica lá de propósito: é a fase Red da #136. O reader a sério escreves na #137.

Depois disso
No IntelliJ, se o vermelho não desaparecer sozinho, faz Build → Rebuild Project ou recarrega o Maven (o ícone 🔄 na janela Maven).
A partir de JavaApp/, corre mvn -B clean verify e confirma o BUILD SUCCESS, com os 14 testes como skipped.

Se depois disto ainda aparecer algum erro, manda-me a mensagem exata (ou a linha onde aparece) e eu vejo.

somente se criou os parametros dentro da class para que o ficheiro de teste que estou a trabalhar nao de problemas certo?

Checking whether the class's created parameters cause test problems.

Quase. Nos três ficheiros não há lógica nenhuma, só o que o teste precisa para compilar. Mas os dois records já ficam na versão final:

CatalogueProduct e CatalogueReadResult ficam completos e definitivos. Um record é só os campos, e o Java cria sozinho o construtor, os getters (name(), weight()…), o equals e o toString. Não falta nada, por isso na #137 não lhes vais mexer. É isto que o readme pede: “the records complete”.
ProductCatalogueReader tem só a assinatura do método read(Path, String) throws IOException, e o corpo lança UnsupportedOperationException. O código a sério (ler as linhas, filtrar a loja, juntar os produtos repetidos, ordenar) é feito na #137.

Assim:

o teste compila, e o mvn verify dá BUILD SUCCESS com os testes como skipped, por causa do @Disabled;
se tirares o @Disabled, os testes falham porque o método ainda não faz nada. Essa é a fase Red do TDD, e é o “Done when” da #136.

Na #137 implementas o read e tiras o @Disabled, e os 14 testes têm de passar a verde.

ok, mas a task #136 ainda nao esta completa certo? ainda faltam os outros ficheiros de teste

Certo, a #136 ainda não está completa. O ProductCatalogueReaderTest está feito (depois de criares os 3 ficheiros de produção), mas faltam mais três conjuntos de testes e o código de produção de que eles precisam para compilar.

O que falta na #136

1. ProductCatalogueImporterTest (shared-library, com.example.importer, 5 testes, @Disabled “… #140”)
   Para compilar precisa de:

CatalogueImportResult, um record completo: boolean shopFound, List<CatalogueProduct> products, int saved, List<String> errors, e o método estático shopNotFound();
ProductCatalogueDao, uma interface com int findShopId(String) e int saveCatalogue(int, List<CatalogueProduct>, double, int);
ProductCatalogueImporter, com as constantes 10.0 e 5, o construtor (dao, reader) e o importCatalogue(String, Path) a lançar UnsupportedOperationException.

2. JdbcProductCatalogueDaoTest (shared-library, com.example.dao, 7 testes com Mockito, @Disabled “… #139”)
   Para compilar precisa de:

JdbcProductCatalogueDao extends PlsqlDao, com o construtor igual ao do JdbcShopDao e os dois métodos a lançar UnsupportedOperationException.

3. Testes novos no BackOfficeConsoleUITest (app-two, 6 testes, @Disabled em cada método e não na classe)
   Para compilar precisa de:

no BackOfficeConsoleUI, o construtor de 5 parâmetros e a constante PRODUCTS_FLAG;
dentro do teste, um fake do ProductCatalogueDao escrito à mão, porque em app-two não há Mockito.
Antes de fechar a #136
[ ] mvn -B clean verify a partir de JavaApp/ dá BUILD SUCCESS, com 14 + 5 + 7 + 6 = 32 testes skipped
[ ] Prova do Red: tiras o @Disabled por momentos e cada classe falha com UnsupportedOperationException
[ ] Um commit para a #136

Sugiro esta ordem: Importer → DAO → UI. O Importer só precisa das peças que já tens, mais a interface do DAO. A UI precisa do Importer e do DAO prontos. Queres começar já pelo ProductCatalogueImporterTest?

ok entao ajuda me a começar a fazer os testes da ProductCatalogueImporterTest

Já tens os ficheiros criados (CatalogueImportResult, ProductCatalogueImporter, ProductCatalogueDao, JdbcProductCatalogueDao), mas estão todos vazios. O ProductCatalogueDao está como class e tem de ser uma interface: o fake da UI vai implementá-la e o readme pede isso. Começamos pelo código de produção mínimo e depois passamos ao teste.

Passo 1: o mínimo de produção para o teste compilar

dao/ProductCatalogueDao.java

java
package com.example.dao;

import com.example.domain.CatalogueProduct;

import java.util.List;

/** Database access for the test product catalogue (USLP09). */
public interface ProductCatalogueDao {

    /** @return the id of the active shop with that name, or 0 if there is none */
    int findShopId(String shopName);

    /** Saves the products in one transaction. @return how many products were new */
    int saveCatalogue(int shopId, List<CatalogueProduct> products, double price, int stock);
}

importer/CatalogueImportResult.java

java
package com.example.importer;

import com.example.domain.CatalogueProduct;

import java.util.List;

/**
* The result of importing the test catalogue of a shop (USLP09).
*
* @param shopFound true if the shop exists in the database
* @param products  the distinct products of the shop in the file
* @param saved     how many of them were new in the catalogue
* @param errors    the problems found in the file
  */
  public record CatalogueImportResult(boolean shopFound, List<CatalogueProduct> products, int saved,
  List<String> errors) {

  /** @return the result for a shop that is not in the database */
  public static CatalogueImportResult shopNotFound() {
  return new CatalogueImportResult(false, List.of(), 0, List.of());
  }
  }

importer/ProductCatalogueImporter.java

java
package com.example.importer;

import com.example.dao.ProductCatalogueDao;

import java.io.IOException;
import java.nio.file.Path;

/** Imports the test catalogue of a shop from the orders file (USLP09). */
public class ProductCatalogueImporter {

    /** Price of every imported product, in euros (AC5). */
    public static final double DEFAULT_PRICE = 10.0;
    /** Stock of every imported product, in units (AC5). */
    public static final int DEFAULT_STOCK = 5;

    private final ProductCatalogueDao dao;
    private final ProductCatalogueReader reader;

    public ProductCatalogueImporter(ProductCatalogueDao dao, ProductCatalogueReader reader) {
        this.dao = dao;
        this.reader = reader;
    }

    public CatalogueImportResult importCatalogue(String shopName, Path ordersFile) throws IOException {
        throw new UnsupportedOperationException("USLP09: implemented in #140");
    }
}

O shopNotFound() já pode ter o código final, porque é uma linha e faz parte do record.

Passo 2: a montagem do teste
java
package com.example.importer;

import com.example.dao.ProductCatalogueDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Tests {@link ProductCatalogueImporter} with the DAO mocked by Mockito and the real reader. */
@Disabled("USLP09 in progress: enabled with the importer (#140)")
class ProductCatalogueImporterTest {

    private static final String HEADER =
            "order_id,customer_id,item_name,store_name,weight_kg,volume_l,needs_cooling,delivery_time\n";

    @TempDir
    Path tempDir;

    private ProductCatalogueDao dao;
    private ProductCatalogueImporter importer;
    private Path wortenFile;

    @BeforeEach
    void setUp() throws IOException {
        dao = mock(ProductCatalogueDao.class);
        importer = new ProductCatalogueImporter(dao, new ProductCatalogueReader());
        wortenFile = tempDir.resolve("orders.csv");
        Files.writeString(wortenFile, HEADER
                + "O00001,C0001,Livros,Worten,3.2,5.0,false,2026-10-06 18:30\n"
                + "O00002,C0001,Queijo,Worten,0.45,0.7,true,2026-10-06 18:30\n");
    }

    // testes aqui
}

Com o @BeforeEach, cada teste recebe um mock novo e um ficheiro com 2 produtos da Worten. Um mock sem when(...) devolve 0 em todos os métodos int, ou seja, “loja não encontrada” e “nada gravado”.

Passo 3: os dois primeiros testes, completos
java
@Test
@DisplayName("D2 - a shop that is not in the database: the file is not read and nothing is saved")
void unknownShopReadsAndSavesNothing() throws IOException {
when(dao.findShopId("Nope")).thenReturn(0);

    // a file that does not exist: if the importer read it, it would throw IOException
    CatalogueImportResult result = importer.importCatalogue("Nope", tempDir.resolve("missing.csv"));

    assertFalse(result.shopFound());
    verify(dao, never()).saveCatalogue(anyInt(), anyList(), anyDouble(), anyInt());
}

@Test
@DisplayName("AC5 - the products are saved with price 10 and stock 5")
void savesWithPrice10AndStock5() throws IOException {
when(dao.findShopId("Worten")).thenReturn(1);

    importer.importCatalogue("Worten", wortenFile);

    verify(dao).saveCatalogue(eq(1), anyList(), eq(10.0), eq(5));
}
Passo 4: os outros três, para escreveres tu
Teste	when	Chamada	Verificações
returnsHowManyWereSaved	findShopId("Worten") → 1 e saveCatalogue(anyInt(), anyList(), anyDouble(), anyInt()) → 2	importCatalogue("Worten", wortenFile)	assertTrue(result.shopFound()) e assertEquals(2, result.saved())
noProductsSavesNothing	findShopId("Zara") → 5	importCatalogue("Zara", wortenFile) (o ficheiro só tem linhas da Worten)	shopFound() é true, saved() é 0 e verify(dao, never()).saveCatalogue(...)
trimsTheShopName	findShopId("Worten") → 1	importCatalogue("  Worten ", wortenFile)	verify(dao).findShopId("Worten")

Duas dicas para estes três:

No returnsHowManyWereSaved, faz o mock devolver 2, que é igual ao número de produtos do ficheiro. Se quiseres provar que o importador usa o valor do DAO e não o tamanho da lista, faz o mock devolver 1 e verifica saved() == 1. Essa versão é mais forte.
Num verify ou when, ou usas matchers em todos os argumentos (anyInt(), eq(1)…) ou em nenhum. Se misturares, o Mockito lança InvalidUseOfMatchersException.

Quando tiveres os três escritos, diz-me e eu revejo o ficheiro.

no productcatalogueimporter porque colocaste default price a 10 e o stock a 5?

Porque são valores que o enunciado obriga. Não fui eu que os escolhi. O readme da USLP09 diz:

na descrição da user story, que cada produto “starts with a price of 10 euros and a stock of 5 units”;
no AC5, que “when a product is imported, then its price is 10 euros and its stock is 5 units”.

E a decisão D3 diz onde pô-los: “The price (10) and the stock (5) are constants in ProductCatalogueImporter and passed to the function.”

Porque é que ficam no importador e não noutro sítio
Sítio possível	Problema
No reader	O reader só lê o CSV, e o preço e o stock não estão no ficheiro. Misturavas leitura com regras de negócio, o que vai contra a NFR04/05 (ler, gravar e mostrar em classes separadas).
Na função PL/SQL (DEFAULT 10)	Não conseguias testar a regra com Mockito, porque o teste não tem base de dados.
No DAO	O DAO só traduz chamadas Java em chamadas PL/SQL e não deve decidir valores.
No importador ✓	A regra fica num único sítio, e o savesWithPrice10AndStock5 confirma-a com verify(dao).saveCatalogue(eq(1), anyList(), eq(10.0), eq(5)).
Porque é que são constantes (static final)
Se o cliente mudar o preço por defeito, mudas uma só linha.
O nome DEFAULT_PRICE explica o que o número quer dizer. Um 10.0 solto no meio do código seria um “número mágico”.
São public para poderem ser mostradas ou usadas noutro sítio. No teste, mesmo assim, compara com os literais (eq(10.0), eq(5)) e não com as constantes. Se alguém mudasse a constante para 12, o teste falhava e avisava que a AC5 deixou de se cumprir.

O 10.0 é double porque é o tipo que o DAO recebe para o preço (double price). O 5 é int porque o stock são unidades inteiras.

fiz os outros testes ve o ficheiro e confirma me se estão corretos

Os testes estão quase certos, mas há um erro que faz falhar três deles, mesmo depois de o importador estar bem implementado.

❌ O erro: a variável file nunca recebe valor

Na linha 27 declaraste Path file;, mas no setUp() só preenches o wortenFile. Por isso o file fica sempre null, e três testes passam-no ao importador:

linha 71, returnsHowManyWereSaved: importCatalogue("Worten", file)
linha 83, noProductsSavesNothing: importCatalogue("Sephora", file)
linha 95, trimsTheShopName: importCatalogue("  Worten ", file)

Na #140, quando o importador chamar reader.read(null, ...), estes três testes rebentam com NullPointerException, embora o importador esteja certo.

Para corrigir:

Apaga a linha 27 (Path file;).
Nas linhas 71, 83 e 95, troca file por wortenFile.
⚠️ Duas melhorias pequenas

returnsHowManyWereSaved (linha 69): o mock devolve 2, e o ficheiro também tem 2 produtos. Se o importador estivesse errado e devolvesse products.size() em vez do valor do DAO, o teste passava na mesma. Faz o mock devolver 1:

java
when(dao.saveCatalogue(eq(1), anyList(), eq(10.0), eq(5))).thenReturn(1);
...
assertEquals(2, result.products().size());
assertEquals(1, result.saved());   // 1 novo, o outro já estava no catálogo (A5)

Assim o teste prova a A5: os produtos que já estavam no catálogo não contam.

noProductsSavesNothing (linha 85): acrescenta assertTrue(result.shopFound());. Este caso é diferente do da loja inexistente: a loja existe, só não tem produtos no ficheiro. Sem esta verificação, um importador que devolvesse shopNotFound() também passava.

✅ O resto está bem
O @Disabled está na classe e o @BeforeEach cria um mock novo em cada teste.
O unknownShopReadsAndSavesNothing usa um ficheiro que não existe, por isso prova mesmo a D2.
O savesWithPrice10AndStock5 usa os literais eq(10.0) e eq(5), e não as constantes.
Os matchers não estão misturados com valores soltos em nenhum when nem verify.
Usaste a Sephora no noProductsSavesNothing (o ficheiro só tem linhas da Worten). É uma loja que existe a sério, por isso o caso é realista.
Os três ficheiros de produção estão certos para a #136.

Depois destas correções o ProductCatalogueImporterTest fica fechado e passamos ao JdbcProductCatalogueDaoTest.

ajuda me entao para o JdbcProductCatalogueDaoTest

Li o PlsqlDao e o JdbcShopDaoTest, que serve de modelo, para seguires o mesmo estilo. Este teste é o mais “mecânico” dos quatro: verifica que o DAO chama as funções PL/SQL com a string exata e os parâmetros nos índices certos.

Passo 1: o esqueleto de JdbcProductCatalogueDao

Neste momento é uma class vazia. Põe-lhe isto:

java
package com.example.dao;

import com.example.domain.CatalogueProduct;

import javax.sql.DataSource;
import java.util.List;

/**
* JDBC implementation of {@link ProductCatalogueDao}.
*
* <p>Calls the PL/SQL functions {@code fn_find_shop_by_name} and {@code fn_add_product} (NFR08).</p>
*/
public class JdbcProductCatalogueDao extends PlsqlDao implements ProductCatalogueDao {

    /**
     * Creates a DAO that gets its connections from the given data source.
     *
     * @param dataSource the source of database connections
     */
    public JdbcProductCatalogueDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public int findShopId(String shopName) {
        throw new UnsupportedOperationException("USLP09: implemented in #139");
    }

    @Override
    public int saveCatalogue(int shopId, List<CatalogueProduct> products, double price, int stock) {
        throw new UnsupportedOperationException("USLP09: implemented in #139");
    }
}
Passo 2: a montagem do teste (igual à do JdbcShopDaoTest)

Cria shared-library/src/test/java/com/example/dao/JdbcProductCatalogueDaoTest.java:

java
package com.example.dao;

import com.example.domain.CatalogueProduct;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
* Tests {@link JdbcProductCatalogueDao} with the JDBC objects mocked by Mockito,
* so no database is needed (NFR08, NFR11).
  */
  @Disabled("USLP09 in progress: enabled with the DAO (#139)")
  class JdbcProductCatalogueDaoTest {

  /** Two products of Worten: Livros is not refrigerated, Queijo is. */
  private static final List<CatalogueProduct> PRODUCTS = List.of(
  new CatalogueProduct("Livros", 3.2, 5.0, false),
  new CatalogueProduct("Queijo", 0.45, 0.7, true));

  private Connection connection;
  private CallableStatement statement;
  private JdbcProductCatalogueDao dao;

  /**
    * Mocks the data source, the connection and the statement before each test.
    *
    * @throws SQLException never, the objects are mocks
      */
      @BeforeEach
      void setUp() throws SQLException {
      DataSource dataSource = mock(DataSource.class);
      connection = mock(Connection.class);
      statement = mock(CallableStatement.class);
      when(dataSource.getConnection()).thenReturn(connection);
      when(connection.prepareCall(anyString())).thenReturn(statement);
      dao = new JdbcProductCatalogueDao(dataSource);
      }

  // testes aqui
  }

Não precisas do mock do ResultSet que o JdbcShopDaoTest tem. Aqui as funções devolvem um número, e o callForInt lê-o com getInt(1).

Passo 3: os dois primeiros testes, completos
java
/**
* Tests that {@code fn_find_shop_by_name} is called with the name and its value is returned.
*
* @throws SQLException never, the objects are mocks
  */
  @Test
  void findShopIdCallsTheFunctionWithTheName() throws SQLException {
  when(statement.getInt(1)).thenReturn(1);

  assertEquals(1, dao.findShopId("Worten"));
  verify(connection).prepareCall("{? = call fn_find_shop_by_name(?)}");
  verify(statement).setObject(2, "Worten");
  }

/**
* Tests that a shop that is not found gives 0.
*
* @throws SQLException never, the objects are mocks
  */
  @Test
  void findShopIdReturnsZeroWhenNotFound() throws SQLException {
  when(statement.getInt(1)).thenReturn(0);

  assertEquals(0, dao.findShopId("Nope"));
  }
  Passo 4: os outros cinco, para escreveres tu
  Teste	Preparas	Verificas
  saveCatalogueCallsTheFunctionOncePerProduct	getInt(1) → 7, 8	dao.saveCatalogue(1, PRODUCTS, 10.0, 5), depois verify(connection, times(2)).prepareCall("{? = call fn_add_product(?, ?, ?, ?, ?, ?, ?)}") e os parâmetros do Queijo: setObject(3, "Queijo"), setObject(4, 0.45), setObject(5, 0.7) e setObject(6, 1)
  saveCatalogueCountsOnlyTheNewProducts	getInt(1) → 7, 0	assertEquals(1, dao.saveCatalogue(...)): o 0 quer dizer “já estava no catálogo” (A5)
  saveCatalogueCommitsOnce	getInt(1) → 7, 8	verify(connection).setAutoCommit(false), verify(connection).commit() e verify(connection, never()).rollback()
  saveCatalogueRollsBackAndThrowsOnError	when(statement.execute()).thenThrow(new SQLException("ORA-20004"))	assertThrows(DaoException.class, () -> dao.saveCatalogue(...)) e verify(connection).rollback()
  findShopIdWrapsSqlException	o mesmo thenThrow no execute()	assertThrows(DaoException.class, () -> dao.findShopId("Worten"))
  Cuidados neste teste

1. Parâmetros repetidos e times(2). Com 2 produtos, setObject(2, 1) (o shop id), setObject(7, 10.0) (o preço) e setObject(8, 5) (o stock) são chamados duas vezes. Um verify(statement).setObject(2, 1) sozinho falha com “wanted 1 time but was 2”. Escreve:

java
verify(statement, times(2)).setObject(2, 1);
verify(statement, times(2)).setObject(7, 10.0);
verify(statement, times(2)).setObject(8, 5);

Os parâmetros que mudam de produto para produto (o nome, por exemplo) aparecem uma vez cada: verify(statement).setObject(3, "Livros") e verify(statement).setObject(3, "Queijo").

2. Os tipos têm de bater certo. O bind do PlsqlDao usa setObject(Object), e o Mockito compara com equals:

setObject(2, 1) espera um Integer 1. O int shopId é convertido automaticamente, por isso está bem.
setObject(6, 1) espera o inteiro 1. Na #139, o DAO tem de passar p.refrigerated() ? 1 : 0. Se passar o boolean diretamente, o teste falha, e é bom que falhe.
setObject(4, 0.45) espera um Double. O double weight também é convertido automaticamente.

3. O stub com vários valores. when(statement.getInt(1)).thenReturn(7, 0) devolve 7 na primeira chamada e 0 na segunda. É assim que simulas um produto novo e outro repetido.

Quando tiveres os cinco escritos, diz-me e eu revejo. A seguir vem a parte da UI, que é a última da #136.

ajuda me a fazer os testes restantes e explica me a associação á base de dados

Tens a montagem e os dois primeiros testes. Vou acrescentar os outros cinco ao ficheiro e depois explico-te como funciona a ligação à base de dados.

O JdbcProductCatalogueDaoTest já está completo na tua pasta, com os 7 testes. Primeiro explico os cinco que acrescentei e depois a ligação à base de dados.

Os 5 testes novos
Teste	Linha principal	O que prova
saveCatalogueCallsTheFunctionOncePerProduct	verify(connection, times(2)).prepareCall("{? = call fn_add_product(?, ?, ?, ?, ?, ?, ?)}")	O DAO faz uma chamada por produto (D6) e põe cada valor no índice do contrato. O shop id, o preço e o stock levam times(2) porque são iguais nos dois produtos. O cooling aparece como 0 no Livros e 1 no Queijo
saveCatalogueCountsOnlyTheNewProducts	thenReturn(7, 0) → espera 1	Um id maior que 0 conta como produto novo. O 0 quer dizer “já estava no catálogo” (A5)
saveCatalogueCommitsOnce	setAutoCommit(false), commit() e never().rollback()	Tudo é gravado numa só transação (D1)
saveCatalogueRollsBackAndThrowsOnError	execute() lança SQLException	Se um produto falhar, há rollback e nada fica gravado (D1). O erro chega a quem chamou como DaoException
findShopIdWrapsSqlException	o mesmo, mas no findShopId	Quem usa o DAO nunca vê uma SQLException, só DaoException

No rollback acrescentei never().commit(). Sem isso, um DAO que fizesse commit e depois rollback também passava.

A ligação à base de dados
O caminho de um pedido, em produção
ProductCatalogueImporter            "grava estes 20 produtos na loja 1"
│  dao.saveCatalogue(1, produtos, 10.0, 5)
▼
JdbcProductCatalogueDao             traduz para chamadas PL/SQL
│  inTransaction(...)  +  callForInt(con, "fn_add_product", 1, "Queijo", 0.45, 0.7, 1, 10.0, 5)
▼
PlsqlDao (herdado)                  faz o trabalho de JDBC
│  1. dataSource.getConnection()          → abre a ligação ao Oracle
│  2. con.setAutoCommit(false)            → começa a transação
│  3. con.prepareCall("{? = call fn_add_product(?, ?, ?, ?, ?, ?, ?)}")
│  4. cs.registerOutParameter(1, INTEGER) → o ? nº 1 é o valor devolvido
│  5. cs.setObject(2, 1) … setObject(8, 5) → os parâmetros, a partir do 2
│  6. cs.execute()  →  cs.getInt(1)       → corre a função e lê o id
│  7. con.commit()  (ou rollback se algo falhou)
▼
Oracle XE: fn_add_product (PL/SQL)  valida, verifica duplicados, INSERT INTO PRODUCT, RETURN id

O que cabe a cada camada:

O DataSource sabe onde está a base de dados. O DatabaseConfig lê-o das variáveis DB_.
O PlsqlDao sabe como falar JDBC: abrir, chamar, fechar, fazer commit ou rollback e converter SQLException em DaoException. Está feito, por isso não lhe mexes.
O teu DAO só decide que função chamar e com que parâmetros. Na #139 o findShopId vai ser uma linha: return callForInt("fn_find_shop_by_name", shopName);.
A função PL/SQL tem as regras que dependem dos dados: se a loja existe, se o nome já está no catálogo e qual é o próximo id. Fazes isto na #138.

É isto que a NFR08 pede: o Java nunca escreve SQL, só chama funções.

O que muda nos testes

O teste substitui as três peças de baixo por mocks:

dataSource.getConnection()   → devolve o mock connection
connection.prepareCall(...)  → devolve o mock statement
statement.getInt(1)          → devolve o que disseres com thenReturn(...)
statement.execute()          → não faz nada (ou lança SQLException, se quiseres)

O PlsqlDao verdadeiro corre por cima destes mocks sem saber que são falsos. No fim, o verify pergunta ao mock “chamaram-te com isto?”. Assim confirmas que o DAO enviaria o pedido certo ao Oracle, sem precisares do Oracle (NFR11).

A parte que o Mockito não testa (se a função SQL insere bem, se devolve 0 nos duplicados) é verificada pelos blocos anónimos em database/tests/, na #138 (NFR10).

O que falta na #136

Só os 6 testes da UI no BackOfficeConsoleUITest, com o fake do DAO e o construtor de 5 parâmetros. Depois corre mvn -B clean verify e confirma o BUILD SUCCESS. Queres passar já à UI?

ajuda me a fazer esses 6 testes que faltam para conseguir fechar corretamente esta subtask

Vou ler o BackOfficeConsoleUI e o teste que já existe, para os testes novos encaixarem no que lá está.

Acrescentei os 6 testes da UI e alterei o BackOfficeConsoleUI só no que era preciso para compilarem. Com isto a #136 fica com todo o código feito. Não consegui correr o Maven no teu computador (não está instalado na shell a que tenho acesso), por isso a verificação final tens de ser tu a fazer.

O que mudei no BackOfficeConsoleUI (app-two)

Mudei só o que os testes precisam para compilar. A opção 6 ainda não aparece no menu.

A constante PRODUCTS_FLAG = "feature.importProducts", ao lado da IMPORT_FLAG da USLP06.
Um campo catalogueImporter (ProductCatalogueImporter).
Um construtor de 5 parâmetros: (in, out, importer, systemData, catalogueImporter).
O construtor de 4 parâmetros passou a chamar o de 5, com null no último argumento. Os testes que já existiam usam este construtor, por isso continuam iguais e não precisam de base de dados. É a regra do readme: com null, a opção 6 vai dizer “not available”.

O que falta fica para a #140: pôr a opção 6 no menu e no switch, escrever o método que pede a loja e o ficheiro, e criar o DAO verdadeiro (new JdbcProductCatalogueDao(DatabaseConfig.getDataSource())) só no construtor de 1 parâmetro, que é o que o Main usa.

O que acrescentei ao BackOfficeConsoleUITest

A montagem:

FAKE_CATALOGUE_DAO: a app-two não tem Mockito, por isso escrevi o fake à mão, como o NO_DATABASE que já lá estava. Só encontra a Worten (id 1) e “grava” todos os produtos como novos.
runWithCatalogue(...): é igual ao run(...), mas usa o construtor de 5 parâmetros e o importador com o fake.
wortenOrdersFile(): escreve no @TempDir um CSV com Livros e Queijo da Worten e Casaco da Zara.
@AfterEach clearProductsFlag(): limpa a propriedade do sistema depois de cada teste. Se o teste da flag a deixasse a false, os outros testes da opção 6 falhavam.

Os 6 testes, cada um com o seu @Disabled("... (#140)") no método. A classe fica sem @Disabled, porque os 8 testes antigos têm de continuar a correr.

Teste	Input	Verifica
menuShowsOption6	0	o menu tem 6 - Import a test product catalogue
option6ImportsTheCatalogue	6, Worten, caminho do CSV, 0	aparecem imported, Livros e Queijo, e não aparece Casaco, que é da Zara
option6ShopNotFound	6, Nope, Enter, 0	Shop not found: Nope
option6EmptyName	6, Enter, 0	No shop name given. e depois Goodbye! (volta ao menu e sai bem)
option6HiddenByTheFlag	flag a false, 6, 0	This feature is not available yet.
option6NotAvailableWithoutImporter	run("6\n0\n"), com o construtor de 4 parâmetros	This feature is not available yet.

Os testes que mudei em relação à tabela do readme:

No option6ImportsTheCatalogue acrescentei o assertFalse(... "Casaco"), para provar que a loja escolhida filtra os produtos.
No option6EmptyName acrescentei o Goodbye!, para provar que a UI volta ao menu em vez de ficar à espera de input.
Em todos passei output como mensagem do assertTrue. Assim, se um falhar, o JUnit mostra o que foi realmente impresso.
Para fechares a #136
A partir de JavaApp/, corre:
mvn -B clean verify

O resultado tem de ser BUILD SUCCESS, com 32 testes skipped (14 do Reader, 5 do Importer, 7 do DAO e 6 da UI) e nenhum teste antigo a falhar.
2. Prova do Red: tira o @Disabled de uma classe ou de um método de cada vez e confirma que falha. Depois volta a pô-lo.

Nos testes da shared-library, a falha tem de ser uma UnsupportedOperationException.
Nos da UI, falham porque a opção 6 não existe e o menu responde “Invalid option”. Esse é o Red certo para a UI.
Commit:
git add JavaApp/
git commit -m "#136 USLP09 acceptance tests (skipped) and compile-only skeletons"
Fecha a #136 no GitHub e regista as horas.

Se o mvn verify der algum erro, cola-me a mensagem e eu corrijo.