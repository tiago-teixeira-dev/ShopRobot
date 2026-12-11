USEI15 - Robot Traffic Capacity and Bottleneck Analysis #387 Todo User Story 0 / 7 0 of 7 issues completed Departamento-de-Engenharia-Informatica / SEM3PI-26-27-2DH04 Private Todo USEI15 - Robot Traffic Capacity and Bottleneck Analysis #387 User Story 0 / 7 0 of 7 issues completed Departamento-de-

COLADO

# [USEI15] Maximum robot flow between two spaces and its bottlenecks - **Priority:** P2 - **Story Points:** L (9 h: DEV 7.5 h + QA 1.5 h) - **Sub-issues:** #388 to #394 (#394 is the QA, by Francisco Pires) - **Module / Component:** `ESINF` / `shared-library` (graph module), `app-three` (Planning ap

COLADO

Issues: sub-issues #388 a #393; o QA é a #394 e quem o faz é o Francisco.
Já tinha começado e reverti. Os ficheiros que tinha eram FlowNode, FlowResult, MaxFlow, TrafficNetwork, MaxFlowTest e TrafficNetworkTest (Java). Vou refazer do zero; podes seguir essa estrutura se fizer sentido.

Regras:
- Respostas curtas, em português. Código, documentação e commits em inglês.
- Código sempre em ficheiro inteiro, um ficheiro por resposta.
- Diz sempre em que terminal corro cada comando (PC) e em que pasta.
- TDD: primeiro os testes (a falhar), commit sem push até estar verde. Nunca testes a falhar no main.
- Um commit por issue, no formato: tipo(USEI15): descrição (#issue).
- Usa só matéria dada em ESINF; nada de bibliotecas externas.
- Não editas nada no projeto sem eu dizer explicitamente (por exemplo "corrige tu").
- Diz-me explicitamente quando posso fechar cada sub-issue, com "Podes fechar a #X." no início da resposta.
- Quando eu disser "começa", regista a hora para depois me dizeres o tempo gasto (Spent h) em cada issue.
- Uma coisa de cada vez. Sê claro e direto; não te alongues.

Dúvidas:
- Quando eu tiver uma dúvida, responde primeiro a ela e só depois continuas o trabalho.
- Explica de forma simples, com um exemplo pequeno (de preferência com dados do projeto).
- Diz-me se aquilo é pedido no enunciado/readme da USEI15 ou se vai além da US.
- Se não souberes ou o readme não disser, diz isso claramente em vez de inventar, e sugere o que perguntar ao professor.
- Se a dúvida for sobre algo que já disseste, não repitas tudo: responde só ao que perguntei.

Começa por ler o readme e diz-me, em poucas linhas, o plano: que classes, que testes e em que ordem pelas issues #388 a #393.

Plano USEI15

Classes (pacote com.example.graph.flow, shared-library):

FlowNode: record com o id do espaço e o lado (IN/OUT).
TrafficNetwork: constrói o MapGraph<FlowNode, Double> dirigido. Cada espaço é partido em dois nós ligados por um arco com a sua capacidade, e cada ligação dá dois arcos infinitos (D1, D2, D5).
MaxFlow: Edmonds–Karp, com o fluxo por espaço e o corte mínimo (D3, D4, D6–D8, D10).
FlowResult: record com o fluxo máximo, o fluxo por espaço e os espaços do corte.
MaxFlowUI (app-three), mais a opção no menu do Planning atrás de feature.maxFlow.

Ordem pelas issues:

#388: TrafficNetworkTest e MaxFlowTest, usando o exemplo A–B–C–D do readme e os casos limite: mesma origem e destino, espaço desconhecido, sem caminho, capacidade da origem e do destino, decimais, corte = fluxo. Para os testes compilarem e falharem, entram também os esqueletos: FlowNode e FlowResult completos (são triviais), TrafficNetwork e MaxFlow a lançar UnsupportedOperationException. Commit test(USEI15): ... (#388), sem push.
#389: TrafficNetwork. O TrafficNetworkTest fica verde. feat(USEI15): ... (#389), sem push.
#390: MaxFlow. O MaxFlowTest fica verde e o mvn clean verify passa. feat(USEI15): ... (#390) e push (tudo verde).
#391: MaxFlowUI, a opção no menu e o MaxFlowUITest (o readme pede-o).
#392: MaxFlowBenchmark (Small, Medium e Large) e a tabela preenchida.
#393: o readme técnico e o diagrama de sequência em .puml e .svg.

Coisas a decidir antes de avançar:

O esqueleto do readme usa Map<Arc, Double>, mas não há nenhuma classe Arc. Proponho usar como chave o Edge<FlowNode, Double> das aulas, para evitar mais uma classe.
Antes da #391 tens de combinar com o João o número da opção no menu (D9).

Quando disseres "começa", registo a hora e passo ao primeiro ficheiro da #388.

sim é para usar o Edge, mas apenas se o equals e o hashCOde da Edge não usarem o peso. A chave vai mudar quando a capacidade muda e o mapa deixa de encontar. Se o peso entrar no equals, usa os Map.
O número da opção é a 5

Não consigo ver a Edge das aulas, porque não está nos ficheiros do projeto e não tenho nenhuma pasta do teu PC ligada. Tens de confirmar tu.

PC, terminal normal, na pasta raiz do repositório:

grep -rn -A6 "public boolean equals\|public int hashCode" --include=Edge.java .

O que procurar:

Se o equals e o hashCode usam só vOrig e vDest, usamos a Edge.
Se usam também o weight, usamos um Map<FlowNode, Map<FlowNode, Double>> (origem, depois destino, dá o fluxo).

Mesmo que o peso entre no equals, no nosso desenho a capacidade nunca muda, porque o fluxo fica num mapa à parte (D5). Mesmo assim, concordo com a tua regra, porque assim não dependemos disso.

Opção do menu: fica a 5, com a flag feature.maxFlow (D9 fechada).

Manda-me o resultado do grep, ou diz "começa" se quiseres arrancar já com a #388. Os testes da #388 não dependem desta escolha.

dei-te as pastas necessárias

Confirmei a Edge do projeto (shared-library, com.example.graph.Edge): o equals e o hashCode usam só vOrig e vDest, sem o peso. Por isso a chave do mapa de fluxo vai ser Map<Edge<FlowNode, Double>, Double>.

As classes de grafo (Graph, MapGraph, Edge) já estão no repositório, por isso esse risco do DoR está resolvido.

Ainda há 4 ficheiros vazios em graph/flow/ (FlowNode, FlowResult, MaxFlow, TrafficNetwork), só com public class X {}. Não faz mal, porque na #388 vou dar-te o conteúdo completo de cada um para substituíres.

Diz "começa" quando quiseres arrancar a #388.

ok mas não quero que me dÊs completo e só o esqueleto com TODO eu programo o interior

Pesando se os testes devem ficar completos.

Combinado: nas classes de produção dou-te só os esqueletos, com as assinaturas, o Javadoc e os // TODO. O interior programas tu.

Os métodos do esqueleto lançam UnsupportedOperationException, para os testes compilarem e falharem (vermelho).
FlowNode e FlowResult são records só com campos, por isso o esqueleto já é a classe toda.

Falta saber uma coisa: os testes da #388 (TrafficNetworkTest e MaxFlowTest) dou-tos completos, ou também queres só a lista de casos com // TODO?

penso que temos tudo do palaneamento, falta-te alguma coisa que precisas masi contexto

Já vi o grafo da USEI11 (NavigationGraph). Encontrei três coisas que mexem no plano e falta-me uma resposta tua.

A entrada já existe. graph.spaces() dá os espaços com capacityRobotsPerMin, e graph.linkedSpaces(id) dá os espaços ligados, por vértice partilhado ou por aresta vertical. Isto é exatamente a A3, por isso não é preciso mexer na USEI11.
A capacidade é int, não decimal. A A2 do readme diz que pode ter decimais, mas o ficheiro só tem inteiros. Proponho manter Double na rede (por causa do MapGraph e do EPS) e corrigir a A2 no readme para "inteiros não negativos". O teste decimalCapacities só se justifica se mantivermos a entrada genérica do ponto 3.
Criar um NavigationGraph nos testes é pesado. O from(...) precisa dos 5 ficheiros e de uma estação de robôs, senão remove os espaços que nenhuma estação alcança. Proponho dois construtores:
TrafficNetwork.of(Map<String, Double> capacities, Map<String, Set<String>> links): é o que os testes usam, com o exemplo A–B–C–D.
TrafficNetwork.of(NavigationGraph graph): só converte o grafo e chama o primeiro.

Falta:

Concordas com o 2 e o 3?
Os testes da #388 dou-tos completos, ou também só com // TODO?
Para a #392 (mais tarde): onde estão os datasets Small, Medium e Large do Sprint 3? Na pasta de ESINF só vi os do Sprint 1.

os testes podes dar completos, concordo com com os pontos 2 e 3 e para a #392 está no repositório

Fica assim:

Os testes vão completos. As classes de produção vão em esqueleto com // TODO.
TrafficNetwork fica com os dois of(...), como no ponto 3.
Capacidades em Double na rede. A A2 do readme tem de passar a dizer "inteiros não negativos" (não mexo no readme sem me dizeres "corrige tu").
Os datasets da #392 procuro-os no repositório quando lá chegarmos.

Não me falta mais nada para a #388. Diz "começa" e eu registo a hora e passo-te o primeiro ficheiro, o FlowNode.

Se há teste com decimais, a A2 não pode dizer "inteiros". Mete "números não negativos" e deixa o teste. Corrige tu no readme.

Os datasets estão em JavaApp/data/esinf (small, medium, large). A capacidade é a coluna capacity_robots_per_min do spaces.csv. O spaces.csv é igual nos três, só mudam vértices e arestas, por isso depois explica-me como tiras as ligações entre espaços, para eu ver se o tamanho muda mesmo alguma coisa.

Já alterei a A2 no doc/USEI15/readme.md. Ficou assim: "The capacities are non-negative numbers. A space with capacity 0 blocks every path through it." O motivo passou a indicar a coluna capacity_robots_per_min do spaces.csv. O teste decimalCapacities mantém-se.

Os datasets ficam anotados em JavaApp/data/esinf/{small,medium,large}. Quando chegarmos à #392, explico-te como saem as ligações entre espaços e vemos com os três ficheiros se o tamanho muda mesmo.

Diz "começa" para arrancar a #388.

começa

Preparing the FlowNode record skeleton.

#388 começou às 13:40.

Ficheiro 1 de 6 (#388): JavaApp/shared-library/src/main/java/com/example/graph/flow/FlowNode.java

java
package com.example.graph.flow;

/**
* One node of the traffic network (D1): every space of the mall is split into two nodes,
* {@code IN} and {@code OUT}, joined by an arc with the capacity of the space.
*
* <p>Robots enter a space through its {@code IN} node and leave it through its {@code OUT} node,
* so the flow that crosses a space is the flow of the arc {@code IN -> OUT}.</p>
*
* <p>As a record, {@code equals} and {@code hashCode} use the space id and the side, so a node
* can be used as a vertex of {@code MapGraph} and as a map key.</p>
*
* @param spaceId id of the space, for example {@code S0143}
* @param side    which half of the space this node is
  */
  public record FlowNode(String spaceId, Side side) {

  /** The two halves of a split space. */
  public enum Side {
  /** Where the robots enter the space. */
  IN,
  /** Where the robots leave the space. */
  OUT
  }

  /**
    * Checks that the node has a space and a side.
    *
    * @throws IllegalArgumentException if the space id is null or blank, or the side is null
      */
      public FlowNode {
      if (spaceId == null || spaceId.isBlank()) {
      throw new IllegalArgumentException("Space id cannot be empty.");
      }
      if (side == null) {
      throw new IllegalArgumentException("Side cannot be null.");
      }
      }

  /**
    * The {@code IN} node of a space.
    *
    * @param spaceId id of the space
    * @return the node where robots enter the space
      */
      public static FlowNode in(String spaceId) {
      return new FlowNode(spaceId, Side.IN);
      }

  /**
    * The {@code OUT} node of a space.
    *
    * @param spaceId id of the space
    * @return the node where robots leave the space
      */
      public static FlowNode out(String spaceId) {
      return new FlowNode(spaceId, Side.OUT);
      }

  @Override
  public String toString() {
  return spaceId + "." + side.name().toLowerCase();
  }
  }

Este ficheiro já está completo: é um record e não tem lógica para programares. Pode substituir o stub vazio que lá está.

Diz "ok" quando estiver colado e passo ao FlowResult.

porque é que fica record

Checking the readme against the assignment requirements.

Fica record porque o MapGraph usa os vértices como chave de um Map (mapVertices), e a Edge compara os vértices com equals. Um record gera o equals e o hashCode a partir dos campos (spaceId e side) sem teres de os escrever.

Exemplo com a loja S0143:

java
graph.addVertex(FlowNode.in("S0143"));
graph.validVertex(FlowNode.in("S0143"));   // dois objetos diferentes
Com record: dá true, porque os dois objetos têm o mesmo id e o mesmo lado, logo são iguais.
Com classe normal sem equals: dá false, porque compara a referência. O BFS nunca encontraria o vértice nem o fluxo no mapa.

O NavVertex da USEI11 resolve o mesmo problema, mas com equals e hashCode escritos à mão.

Quanto ao âmbito: o enunciado não pede isto. Foi uma decisão vossa e está no readme da USEI15 (tabela Implementation, "FlowNode (record)"). Records são Java normal, não são uma biblioteca externa. Se preferires uma classe com equals e hashCode à mão, como no NavVertex, também funciona.

okok, vamos para o próximo

Defining the flow result structure.

Ficheiro 2 de 6 (#388): JavaApp/shared-library/src/main/java/com/example/graph/flow/FlowResult.java

java
package com.example.graph.flow;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
* Result of a maximum flow analysis between two spaces (AC5).
*
* @param maxFlow      largest robot flow from the origin to the destination, in robots per minute
* @param flowPerSpace flow that crosses each space with flow greater than 0, sorted by flow
*                     (largest first), then by space id (D7); the order is kept
* @param cutSpaces    spaces of the minimum cut, the bottleneck (D6); empty when there is no path
  */
  public record FlowResult(double maxFlow,
  Map<String, Double> flowPerSpace,
  List<String> cutSpaces) {

  /**
    * Keeps read-only copies of the collections, so the result cannot be changed from outside.
    * The map is copied to a {@link LinkedHashMap} to keep the order of D7.
    *
    * @throws IllegalArgumentException if the flow is negative or a collection is null
      */
      public FlowResult {
      if (maxFlow < 0) {
      throw new IllegalArgumentException("Maximum flow cannot be negative.");
      }
      if (flowPerSpace == null || cutSpaces == null) {
      throw new IllegalArgumentException("Flow per space and cut spaces cannot be null.");
      }
      flowPerSpace = Collections.unmodifiableMap(new LinkedHashMap<>(flowPerSpace));
      cutSpaces = List.copyOf(cutSpaces);
      }
      }

Este também fica completo, porque não tem lógica. Uso LinkedHashMap e não Map.copyOf porque o Map.copyOf perde a ordem que a D7 exige (maior fluxo primeiro).

Diz "ok" e passo ao esqueleto do TrafficNetwork.

está

Ficheiro 3 de 6 (#388): JavaApp/shared-library/src/main/java/com/example/graph/flow/TrafficNetwork.java

java
package com.example.graph.flow;

import com.example.graph.Graph;
import com.example.graph.map.MapGraph;
import com.example.navigation.NavSpace;
import com.example.navigation.NavigationGraph;

import java.util.Map;
import java.util.Set;

/**
* The traffic network of the mall (AC1, AC2): a directed graph of the ESINF lesson classes where
* every space is split into two nodes (D1) and every link between two spaces becomes two arcs (D2).
*
* <ul>
*   <li>Space {@code v} with capacity {@code c}: arc {@code v.in -> v.out} with weight {@code c}.</li>
*   <li>Link {@code u - v}: arcs {@code u.out -> v.in} and {@code v.out -> u.in}, both with weight
*       {@link #INFINITE} (A1).</li>
* </ul>
*
* <p>The weight of an arc is its capacity and is never changed; the flow is kept apart by
* {@link MaxFlow} (D5), so the same network can be used for several analyses.</p>
*
* <p>Complexity of building it: O(n + m) time and space, for n spaces and m links.</p>
*/
public final class TrafficNetwork {

    /** Capacity of the arcs of a link: a link does not limit the flow (A1). */
    public static final double INFINITE = Double.POSITIVE_INFINITY;

    private final MapGraph<FlowNode, Double> graph;
    private final Map<String, Double> capacities;
    private final int numLinks;

    private TrafficNetwork(MapGraph<FlowNode, Double> graph, Map<String, Double> capacities, int numLinks) {
        this.graph = graph;
        this.capacities = capacities;
        this.numLinks = numLinks;
    }

    /**
     * Builds the network from the graph of USEI11 (AC1): its spaces with their
     * {@code capacityRobotsPerMin}, and the links given by {@link NavigationGraph#linkedSpaces(String)}.
     *
     * @param navigationGraph graph of the spaces (USEI11)
     * @return the split network
     * @throws IllegalArgumentException if the graph is null
     */
    public static TrafficNetwork of(NavigationGraph navigationGraph) {
        // TODO D10: refuse a null graph ("Load the spaces first.")
        // TODO: capacities = space id -> capacityRobotsPerMin (as double), in the order of graph.spaces()
        // TODO: links = space id -> graph.linkedSpaces(id)
        // TODO: return of(capacities, links)
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Builds the network from the capacity of each space and the links between them (AC1, AC2).
     * A link may be given in one direction only; it is always used in both (AC2).
     * A link from a space to itself is ignored.
     *
     * @param capacities capacity of each space in robots per minute (non-negative, A2)
     * @param links      for each space, the spaces linked to it
     * @return the split network
     * @throws IllegalArgumentException if a map is null, a capacity is null or negative,
     *                                  or a link names a space without capacity
     */
    public static TrafficNetwork of(Map<String, Double> capacities, Map<String, Set<String>> links) {
        // TODO: validate the arguments (see @throws)
        // TODO D1: for each space v: addEdge(FlowNode.in(v), FlowNode.out(v), capacity of v)
        // TODO D2: for each link u - v (u != v): addEdge(out(u), in(v), INFINITE) and addEdge(out(v), in(u), INFINITE)
        //          addEdge returns false if the arc already exists: use it to count each link only once
        // TODO: return new TrafficNetwork(graph, capacities copy, numLinks)
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * The split directed graph: vertices are {@link FlowNode}s, the weight of an arc is its capacity.
     *
     * @return the graph (do not change it)
     */
    public Graph<FlowNode, Double> graph() {
        return graph;
    }

    /**
     * Whether the network has a space.
     *
     * @param spaceId id of the space
     * @return true if the space is in the network
     */
    public boolean hasSpace(String spaceId) {
        // TODO
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Capacity of a space.
     *
     * @param spaceId id of the space
     * @return its capacity in robots per minute
     * @throws IllegalArgumentException if the space is not in the network
     */
    public double capacity(String spaceId) {
        // TODO
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * The ids of the spaces of the network.
     *
     * @return read-only set of space ids
     */
    public Set<String> spaces() {
        // TODO
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Number of spaces (n), for TC-01 and the empirical study.
     *
     * @return number of spaces
     */
    public int numSpaces() {
        // TODO
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Number of links between different spaces (m), each counted once.
     *
     * @return number of links
     */
    public int numLinks() {
        return numLinks;
    }
}
graph() e numLinks() já estão feitos, porque só devolvem o campo. O resto lança UnsupportedOperationException para os testes falharem.
A dica de usar o false do addEdge para contar cada ligação uma vez está no TODO.

Diz "ok" e passo ao esqueleto do MaxFlow.

porque é que o construtor é privado e só se cria a rede pelos of( )

Explaining why a static factory guards graph construction.

Com o construtor privado, a única forma de criar uma rede é pelos of(...), e esses fazem sempre a divisão dos espaços e a validação. Assim, uma rede que exista está sempre correta.

Se o construtor fosse público, isto compilava:

java
MapGraph<FlowNode, Double> g = new MapGraph<>(true);
g.addEdge(FlowNode.out("A"), FlowNode.in("B"), 5.0);          // falta B.out -> A.in (AC2)
new TrafficNetwork(g, Map.of("A", 10.0, "B", 4.0), 1);        // e falta A.in -> A.out (D1)

A rede ficava só com um sentido e sem os arcos dos espaços. O MaxFlow dava um resultado errado sem nenhum erro a avisar. Com o of(...), quem usa a classe só passa capacidades e ligações, e a construção é feita sempre da mesma maneira. Os testes testam essa construção.

Quanto ao âmbito: o enunciado não pede isto. O readme da USEI15 já usa TrafficNetwork.of(spaceGraph) (tabela Implementation e o fluxo da análise), por isso segue o que lá está. O construtor privado é a minha forma de garantir isso.

Pergunta: porque é que cada espaço é partido em IN e OUT? O que corria mal sem isso?

Os algoritmos de fluxo máximo dados em ESINF (Ford–Fulkerson e Edmonds–Karp) só limitam os arcos. Aqui a capacidade é dos espaços, ou seja, dos vértices. A divisão em IN e OUT transforma o espaço num arco, e assim a capacidade passa a ter onde ficar.

O que corria mal sem a divisão. A ideia óbvia é pôr a capacidade de B nos arcos que entram em B. Exemplo, com o corredor B de capacidade 4:

A(10) ─┐          ┌─ D(10)
├── B(4) ──┤
C(10) ─┘          └─ E(10)

Com A→B = 4 e C→B = 4, entram 4 por A e mais 4 por C. Passam 8 robôs/min pelo B, o dobro do que ele aguenta. O limite fica em cada entrada, não no espaço todo.

Com a divisão:

A.out → B.in ──(4)──→ B.out → D.in
C.out ↗                     ↘ E.in

Tudo o que entra em B, venha de A ou de C, tem de passar pelo único arco B.in → B.out, que tem capacidade 4. O total fica 4, como deve ser.

A divisão traz mais duas vantagens:

A origem e o destino também ficam limitados (AC4): como a fonte é origem.in e o destino é destino.out (D3), o fluxo tem de passar pelo arco da própria origem e do próprio destino.
O corte mínimo dá espaços (AC5): as ligações têm capacidade infinita, por isso nunca entram no corte. Só os arcos v.in → v.out podem entrar, e cada um corresponde a um espaço.

Quanto ao âmbito: o enunciado pede o limite por espaço, incluindo a origem e o destino (AC4), e o corte em espaços (AC5). A divisão em si é a decisão D1 do readme, a redução padrão para isto.

public static TrafficNetwork of(Map<String, Double> capacities, Map<String, Set<String>> links) {
if (capacities == null || links == null) {
throw new IllegalArgumentException("The capacities and the links cannot be null.");
}
MapGraph<FlowNode, Double> graph = new MapGraph<>(true);
Map<String, Double> copy = new LinkedHashMap<>();

        // D1: every space v becomes v.in -> v.out with its capacity
        for (Map.Entry<String, Double> entry : capacities.entrySet()) {
            String spaceId = entry.getKey();
            Double capacity = entry.getValue();
            if (capacity == null || capacity.isNaN() || capacity.isInfinite() || capacity < 0) {
                throw new IllegalArgumentException("Invalid capacity of space " + spaceId + ": " + capacity);
            }
            graph.addEdge(FlowNode.in(spaceId), FlowNode.out(spaceId), capacity);
            copy.put(spaceId, capacity);
        } 

EStá bem?

Até aqui está correto. Tenho três notas:

Ordem TDD. Isto já é trabalho da #389. Na #388 o commit tem de levar o esqueleto, com os testes a falhar. Guarda este código de lado (ou faz o commit da #388 primeiro) e só depois o colas.
Javadoc. Também recusas NaN e infinito, o que está bem: uma capacidade infinita podia dar um fluxo infinito. Mas o @throws só diz "null or negative". Acrescenta "NaN or infinite".
Cópia. No return, guarda Collections.unmodifiableMap(copy), para o capacities não poder ser alterado por fora através de spaces() ou outros métodos.

Detalhe: se um id vier null ou em branco, quem lança o erro é o FlowNode ("Space id cannot be empty."). Funciona, por isso não é preciso validar outra vez aqui.

Continua com as ligações (D2) e mostra-me quando tiveres.

o que aconcelhas fazer

Planning the steps to finish the issue.

Aconselho-te a seguir a ordem TDD e fechar primeiro a #388:

Guarda o teu código num ficheiro fora do src, por exemplo um .txt no Desktop, para não se perder.
Deixa o TrafficNetwork.java com o esqueleto que te dei.
Passo-te o esqueleto do MaxFlow e depois os dois testes.
Corres o mvn e confirmas que os testes compilam e falham (vermelho).
Fazes o commit test(USEI15): ... (#388), sem push.
Na #389 colas o teu código de volta e terminas o D2 até o TrafficNetworkTest ficar verde.

Assim o histórico mostra os testes antes do código, que é o que o DoD pede ("unit tests (TDD)").

Diz "ok" e passo-te o esqueleto do MaxFlow.

vamos fechar a 388

Ficheiro 4 de 6 (#388): JavaApp/shared-library/src/main/java/com/example/graph/flow/MaxFlow.java

java
package com.example.graph.flow;

import com.example.graph.Edge;

import java.util.Map;

/**
* Maximum robot flow between two spaces and its minimum cut (AC4, AC5), with Edmonds–Karp (D4):
* Ford–Fulkerson where every augmenting path is found with a BFS on the residual network.
*
* <p>The network is never changed: the flow of each arc is kept in a {@code Map<Edge, Double>} (D5).
* The key is the {@link Edge} of the ESINF lessons, whose {@code equals} and {@code hashCode} use only
* the two vertices, not the weight.</p>
*
* <ul>
*   <li>Residual of an arc {@code u -> v}: {@code capacity - flow}.</li>
*   <li>Residual of its reverse {@code v -> u}: {@code flow} (flow that can be sent back).</li>
* </ul>
*
* <p>The split network never has two opposite arcs between the same two nodes, so a step
* {@code u -> v} of a path is a forward arc if {@code graph.edge(u, v)} exists, and the reverse of
* {@code graph.edge(v, u)} otherwise.</p>
*
* <p>Complexity: O(V · E²) time, O(V + E) space, with V = 2n and E = n + 2m.</p>
*/
public final class MaxFlow {

    /** Tolerance for comparing doubles (D8): a residual counts only if it is greater than this. */
    static final double EPS = 1e-9;

    private MaxFlow() {
    }

    /**
     * Computes the maximum flow from the origin to the destination, the flow through each space
     * and the spaces of a minimum cut (AC4, AC5).
     *
     * <p>Source = {@code origin.in}, sink = {@code destination.out} (D3), so the capacities of the
     * origin and of the destination also limit the flow.</p>
     *
     * @param network     traffic network
     * @param origin      id of the origin space
     * @param destination id of the destination space
     * @return maximum flow, flow per space (D7) and cut spaces (D6); flow 0 and no cut space if there is no path (A4)
     * @throws IllegalArgumentException (D10) "Load the spaces first." if the network is null;
     *                                  "Origin and destination must be different." if they are the same;
     *                                  "Unknown space: X." if a space is not in the network
     */
    public static FlowResult compute(TrafficNetwork network, String origin, String destination) {
        // TODO D10: null network -> "Load the spaces first."
        // TODO D10: unknown origin or destination (also null) -> "Unknown space: X."
        // TODO D10: origin equals destination -> "Origin and destination must be different."
        // TODO D3: source = FlowNode.in(origin), sink = FlowNode.out(destination)
        // TODO D5: flow = new HashMap<Edge<FlowNode, Double>, Double>() (missing key = 0)
        // TODO D4: while ((parent = bfs(...)) != null):
        //              bottleneck = min residual along the path (walk back from sink with parent)
        //              for each step u -> v: forward arc -> flow += bottleneck; reverse arc -> flow of (v -> u) -= bottleneck
        //              maxFlow += bottleneck
        // TODO D6: reachable = nodes reached by one more BFS from source;
        //          cut = spaces with in(v) reachable and out(v) not reachable, sorted by id
        // TODO D7: flowPerSpace = flow of in(v) -> out(v) for each space with flow > EPS,
        //          sorted by flow (largest first), then by id, in a LinkedHashMap
        // TODO: return new FlowResult(maxFlow, flowPerSpace, cut)
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * BFS on the residual network (D4): follows an arc if {@code capacity - flow > EPS}, and the
     * reverse of an arc if {@code flow > EPS}.
     *
     * @param network traffic network
     * @param flow    current flow of each arc
     * @param source  start node
     * @return the parent of each node reached (the source maps to itself), so the caller can rebuild
     *         the path and use {@code keySet()} as the reachable set for the cut (D6)
     */
    private static Map<FlowNode, FlowNode> bfs(TrafficNetwork network,
                                               Map<Edge<FlowNode, Double>, Double> flow,
                                               FlowNode source) {
        // TODO: queue (LinkedList / ArrayDeque) and parent map, start with source -> source
        // TODO: for each node u taken from the queue:
        //           forward:  for each e in outgoingEdges(u): if residual(e) > EPS and e.vDest not in parent -> visit
        //           backward: for each e in incomingEdges(u): if flow(e) > EPS and e.vOrig not in parent -> visit
        // TODO: return parent (the caller checks if the sink is in it)
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}

Mudei uma coisa em relação ao readme. O bfs devolve sempre o mapa de pais, e quem o chama verifica se o destino lá está, em vez de devolver null. Assim o mesmo método serve também para o conjunto alcançável do corte (D6). Uma nota sobre o custo: o incomingEdges do MapGraph dirigido percorre todos os vértices, ou seja O(V) por chamada. Explico isso no relatório da #393.

Diz "ok" e passo ao TrafficNetworkTest.

eu disse que si mas, este não depende de métodos do anterior

Depende, sim. Só não o escrevi nos TODO. O MaxFlow usa estes métodos do TrafficNetwork:

TODO no MaxFlow	Método do TrafficNetwork
D10: espaço desconhecido	network.hasSpace(id)
BFS: outgoingEdges / incomingEdges	network.graph()
D6 e D7: percorrer os espaços	network.spaces()
Capacidade de um arco	e.getWeight() (vem do grafo)

Consequência: o MaxFlowTest só pode ficar verde depois de a #389 estar feita. Está certo assim, porque é a ordem do plano (#389 antes da #390). Na #388 os dois testes falham de qualquer forma.

Se quiseres, reenvio o MaxFlow com estes métodos escritos nos TODO.

pronto então tenho que fazer esse

Confirmando o próximo passo do projeto.

Sim, mas só na #389. Por agora, na #388, deixas o TrafficNetwork e o MaxFlow como esqueletos. Faltam só os dois testes:

TrafficNetworkTest (ficheiro 5)
MaxFlowTest (ficheiro 6)

Depois disso, mvn, confirmas o vermelho, fazes o commit e a #388 fica fechada. A seguir, na #389, programas o TrafficNetwork.

Diz "ok" e passo ao TrafficNetworkTest.

pronto mas se eu preciso dos métodos desse para fazer a 388 não devia fazer primeiro esse

Não precisas. Para a #388 os métodos só têm de existir, não têm de funcionar.

Compilar: o teste chama network.hasSpace("A"). Como o método existe no esqueleto, compila.
Correr: o método lança UnsupportedOperationException, por isso o teste falha (vermelho).

É isto que a #388 pede: testes escritos e a falhar. Se programasses o TrafficNetwork primeiro, os testes já nasciam verdes, e isso não é TDD.

Exemplo do ciclo:

#388  esqueleto + teste  → vermelho  (o método existe mas lança a exceção)
#389  programas o TrafficNetwork     → TrafficNetworkTest verde
#390  programas o MaxFlow            → MaxFlowTest verde

Diz "ok" e passo ao TrafficNetworkTest.

package com.example.graph.flow; import com.example.graph.Edge; import com.example.graph.Graph; import java.util.*; /** * Maximum robot flow between two spaces and its minimum cut (AC4, AC5), with Edmonds–Karp (D4): * Ford–Fulkerson where every augmenting path is found with a BFS on the residual

COLADO

fiz a primeira parte mas tem muita coisa que não existe, dá erro e diz para criar o método

Os erros aparecem porque o teu compute chama 4 métodos que ainda não existem, ou que existem com outra assinatura:

Chamada no teu código	Problema
incomingArcs(graph)	não existe
bfs(graph, incoming, flow, source)	o esqueleto tinha bfs(network, flow, source)
residual(graph, flow, u, v)	não existe
flowOf(flow, edge)	não existe

O incomingArcs é uma boa ideia: calculas as entradas de cada nó uma vez só, em O(V + E), em vez de chamar o incomingEdges do MapGraph, que custa O(V) em cada BFS.

Aqui fica o ficheiro com o teu compute igual e os 4 métodos em esqueleto.

JavaApp/shared-library/src/main/java/com/example/graph/flow/MaxFlow.java

java
package com.example.graph.flow;

import com.example.graph.Edge;
import com.example.graph.Graph;

import java.util.*;

/**
* Maximum robot flow between two spaces and its minimum cut (AC4, AC5), with Edmonds–Karp (D4):
* Ford–Fulkerson where every augmenting path is found with a BFS on the residual network.
*
* <p>The network is never changed: the flow of each arc is kept in a {@code Map<Edge, Double>} (D5).
* The key is the {@link Edge} of the ESINF lessons, whose {@code equals} and {@code hashCode} use only
* the two vertices, not the weight.</p>
*
* <ul>
*   <li>Residual of an arc {@code u -> v}: {@code capacity - flow}.</li>
*   <li>Residual of its reverse {@code v -> u}: {@code flow} (flow that can be sent back).</li>
* </ul>
*
* <p>The split network never has two opposite arcs between the same two nodes, so a step
* {@code u -> v} of a path is a forward arc if {@code graph.edge(u, v)} exists, and the reverse of
* {@code graph.edge(v, u)} otherwise.</p>
*
* <p>Complexity: O(V · E²) time, O(V + E) space, with V = 2n and E = n + 2m.</p>
*/
public final class MaxFlow {

    /** Tolerance for comparing doubles (D8): a residual counts only if it is greater than this. */
    static final double EPS = 1e-9;

    private MaxFlow() {
    }

    /**
     * Computes the maximum flow from the origin to the destination, the flow through each space
     * and the spaces of a minimum cut (AC4, AC5).
     *
     * <p>Source = {@code origin.in}, sink = {@code destination.out} (D3), so the capacities of the
     * origin and of the destination also limit the flow.</p>
     *
     * @param network     traffic network
     * @param origin      id of the origin space
     * @param destination id of the destination space
     * @return maximum flow, flow per space (D7) and cut spaces (D6); flow 0 and no cut space if there is no path (A4)
     * @throws IllegalArgumentException (D10) "Load the spaces first." if the network is null;
     *                                  "Origin and destination must be different." if they are the same;
     *                                  "Unknown space: X." if a space is not in the network
     */
    public static FlowResult compute(TrafficNetwork network, String origin, String destination) {
        if(network == null) {
            throw new IllegalArgumentException("Load the spaces first.");
        }
        if(!network.hasSpace(origin)) {
            throw new IllegalArgumentException("Unknown space: " + origin + ".");
        }
        if(!network.hasSpace(destination)) {
            throw new IllegalArgumentException("Unknown space: " + destination + ".");
        }
        if(origin.equals(destination)) {
            throw new IllegalArgumentException("Origin and destination must be different.");
        }

        Graph<FlowNode, Double> graph = network.graph();
        FlowNode source = FlowNode.in(origin);
        FlowNode sink = FlowNode.out(destination);
        Map<Edge<FlowNode, Double>, Double> flow = new HashMap<>();
        Map<FlowNode, List<Edge<FlowNode, Double>>> incoming = incomingArcs(graph);

        // D4: Edmonds–Karp, one shortest augmenting path per BFS
        double maxFlow = 0;
        Map<FlowNode, FlowNode> parent = bfs(graph, incoming, flow, source);
        while (parent.containsKey(sink)) {
            double bottleneck = Double.POSITIVE_INFINITY;
            for (FlowNode v = sink; !v.equals(source); v = parent.get(v)) {
                bottleneck = Math.min(bottleneck, residual(graph, flow, parent.get(v), v));
            }
            for (FlowNode v = sink; !v.equals(source); v = parent.get(v)) {
                FlowNode u = parent.get(v);
                Edge<FlowNode, Double> forward = graph.edge(u, v);
                if (forward != null) {
                    flow.put(forward, flowOf(flow, forward) + bottleneck);
                } else {
                    Edge<FlowNode, Double> back = graph.edge(v, u);
                    flow.put(back, flowOf(flow, back) - bottleneck);
                }
            }
            maxFlow += bottleneck;
            parent = bfs(graph, incoming, flow, source);
        }

        // D6: the last BFS did not reach the sink; its reached nodes are one side of the minimum cut
        Collection<FlowNode> reachable = parent.keySet();
        List<String> cut = new ArrayList<>();
        for (String space : network.spaces()) {
            if (reachable.contains(FlowNode.in(space)) && !reachable.contains(FlowNode.out(space))) {
                cut.add(space);
            }
        }
        if (maxFlow <= EPS) {
            cut.clear();                                                        // A4: no path, no cut space
        }
        Collections.sort(cut);

        // D7: flow of in(v) -> out(v), largest first, then by id
        List<Map.Entry<String, Double>> spaces = new ArrayList<>();
        for (String space : network.spaces()) {
            double value = flowOf(flow, graph.edge(FlowNode.in(space), FlowNode.out(space)));
            if (value > EPS) {
                spaces.add(Map.entry(space, value));
            }
        }
        spaces.sort((a, b) -> {
            int byFlow = Double.compare(b.getValue(), a.getValue());
            return byFlow != 0 ? byFlow : a.getKey().compareTo(b.getKey());
        });
        Map<String, Double> flowPerSpace = new LinkedHashMap<>();
        for (Map.Entry<String, Double> entry : spaces) {
            flowPerSpace.put(entry.getKey(), entry.getValue());
        }

        return new FlowResult(maxFlow, flowPerSpace, cut);
    }

    /**
     * The arcs that enter each node, computed once in O(V + E), so the BFS does not call
     * {@code incomingEdges} (O(V) per call in a directed {@code MapGraph}).
     *
     * @param graph split network
     * @return for each node, the arcs whose destination is that node (empty list if none)
     */
    private static Map<FlowNode, List<Edge<FlowNode, Double>>> incomingArcs(Graph<FlowNode, Double> graph) {
        // TODO: map with an empty list for every vertex of the graph
        // TODO: for each e in graph.edges(): add e to the list of e.getVDest()
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * BFS on the residual network (D4): follows an arc if {@code capacity - flow > EPS}, and the
     * reverse of an arc if {@code flow > EPS}.
     *
     * @param graph    split network
     * @param incoming arcs that enter each node (see {@link #incomingArcs(Graph)})
     * @param flow     current flow of each arc
     * @param source   start node
     * @return the parent of each node reached (the source maps to itself), so the caller can rebuild
     *         the path and use {@code keySet()} as the reachable set for the cut (D6)
     */
    private static Map<FlowNode, FlowNode> bfs(Graph<FlowNode, Double> graph,
                                               Map<FlowNode, List<Edge<FlowNode, Double>>> incoming,
                                               Map<Edge<FlowNode, Double>, Double> flow,
                                               FlowNode source) {
        // TODO: queue (ArrayDeque) and parent map (HashMap), start with source -> source
        // TODO: for each node u taken from the queue:
        //           forward:  for each e in graph.outgoingEdges(u):
        //                         if capacity - flowOf(e) > EPS and e.getVDest() not in parent -> parent, queue
        //           backward: for each e in incoming.get(u):
        //                         if flowOf(e) > EPS and e.getVOrig() not in parent -> parent, queue
        // TODO: return parent (the caller checks if the sink is in it)
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Residual capacity of the step {@code u -> v} of a path.
     *
     * @param graph split network
     * @param flow  current flow of each arc
     * @param u     node before the step
     * @param v     node after the step
     * @return {@code capacity - flow} if {@code u -> v} is an arc, otherwise the flow of {@code v -> u}
     */
    private static double residual(Graph<FlowNode, Double> graph,
                                   Map<Edge<FlowNode, Double>, Double> flow,
                                   FlowNode u, FlowNode v) {
        // TODO: forward = graph.edge(u, v); if not null -> forward.getWeight() - flowOf(flow, forward)
        // TODO: otherwise -> flowOf(flow, graph.edge(v, u))
        throw new UnsupportedOperationException("Not implemented yet.");
    }

    /**
     * Current flow of an arc.
     *
     * @param flow current flow of each arc
     * @param edge the arc
     * @return its flow, or 0 if it has none yet
     */
    private static double flowOf(Map<Edge<FlowNode, Double>, Double> flow, Edge<FlowNode, Double> edge) {
        // TODO: flow.getOrDefault(edge, 0.0)
        throw new UnsupportedOperationException("Not implemented yet.");
    }
}

Três notas sobre o teu compute:

hasSpace(null): tem de devolver false sem rebentar, senão a mensagem "Unknown space" nunca aparece para null. Isto fica para a #389.
cut.clear() quando o fluxo é 0: se não houver caminho e todas as capacidades forem maiores que 0, o corte já sai vazio sozinho. O clear() só muda alguma coisa quando há um espaço com capacidade 0 a bloquear o caminho. Nesse caso esconde precisamente o espaço que é o gargalo. A A4 diz para o esconder. Decide tu se queres manter assim ou mostrá-lo; o teste segue o que escolheres.
TDD: este compute já é trabalho da #390. Para o commit da #388, guarda-o à parte, como fizeste com o TrafficNetwork.

e esses métodos ficam nessa classe porquê?

Checking which helpers depend on the internal flow map.

Ficam no MaxFlow porque só o algoritmo os usa e porque três deles trabalham sobre o mapa flow, que só existe dentro de uma análise (D5).

flowOf, residual, bfs: precisam do flow de uma análise concreta. Se fossem para o TrafficNetwork, a rede teria de guardar o fluxo, e então já não podia ser reutilizada para outra origem e destino, que é o que a D5 quer evitar.

Exemplo: calculas S0143→S0200 e depois S0010→S0300 com a mesma rede. Como o fluxo vive só dentro de cada compute, a segunda análise começa do zero.

São private: são passos internos do algoritmo. Ninguém de fora precisa deles, por isso não fazem parte da interface pública.

A exceção é o incomingArcs. Só depende do grafo, não do fluxo, por isso também podia ficar no TrafficNetwork: seria calculado uma vez no of(...) e reutilizado em todas as análises. Funciona das duas maneiras. No MaxFlow é mais simples; no TrafficNetwork poupa O(V + E) por análise, o que é pouco.

Quanto ao âmbito: o enunciado não diz nada sobre isto. A separação entre a rede e o fluxo é a D5 do readme.

package com.example.graph.flow; import com.example.graph.Edge; import com.example.graph.Graph; import java.util.*; /** * Maximum robot flow between two spaces and its minimum cut (AC4, AC5), with Edmonds–Karp (D4): * Ford–Fulkerson where every augmenting path is found with a BFS on the residual

COLADO

pronto completei o esqueleto todo

Está correto. Revi o algoritmo todo:

incomingArcs: O(V + E), usa as mesmas instâncias de Edge do grafo, por isso as chaves do flow coincidem.
bfs: segue o arco direto quando o resíduo é maior que EPS e o inverso quando o fluxo é maior que EPS. Devolve o mapa completo, que serve para o corte.
residual e o aumento do fluxo: estão coerentes. O gargalo nunca é infinito, porque todo o caminho passa por origem.in → origem.out, que tem capacidade finita.
flowOf com EPS: um fluxo de -1e-16, por arredondamento, não conta como positivo.

Só tenho uma nota opcional. O bfs podia parar quando chega ao sink, mas a última chamada tem de ir até ao fim por causa do corte. Deixa como está, porque é mais simples e a complexidade é a mesma.

Mantiveste o cut.clear(), por isso o teste segue a A4: sem fluxo, o corte vem vazio.

Lembra-te de guardar este ficheiro à parte e deixar o esqueleto no repositório para o commit da #388.

Diz "ok" e passo ao TrafficNetworkTest.

ok

Ficheiro 5 de 6 (#388): JavaApp/shared-library/src/test/java/com/example/graph/flow/TrafficNetworkTest.java

java
package com.example.graph.flow;

import com.example.graph.Edge;
import com.example.graph.Graph;
import com.example.navigation.NavigationGraph;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
* Tests of {@link TrafficNetwork} (AC1, AC2, D1, D2).
*
* <p>Example of the readme (capacities in robots per minute):</p>
* <pre>
* A(10) — B(4) — D(10)
* A(10) — C(3) — D(10)
* B — C
* </pre>
*/
class TrafficNetworkTest {

    /** Capacities of the readme example. */
    private static Map<String, Double> capacities() {
        Map<String, Double> capacities = new LinkedHashMap<>();
        capacities.put("A", 10.0);
        capacities.put("B", 4.0);
        capacities.put("C", 3.0);
        capacities.put("D", 10.0);
        return capacities;
    }

    /** Links of the readme example, each given in one direction only (AC2: both are used). */
    private static Map<String, Set<String>> links() {
        Map<String, Set<String>> links = new HashMap<>();
        links.put("A", Set.of("B", "C"));
        links.put("B", Set.of("C", "D"));
        links.put("C", Set.of("D"));
        return links;
    }

    private static TrafficNetwork example() {
        return TrafficNetwork.of(capacities(), links());
    }

    private static double weight(Graph<FlowNode, Double> graph, FlowNode from, FlowNode to) {
        Edge<FlowNode, Double> edge = graph.edge(from, to);
        assertNotNull(edge, "Missing arc " + from + " -> " + to);
        return edge.getWeight();
    }

    // ---------------------------------------------------------------- AC1, D1

    @Test
    void AC1_eachSpaceIsSplitWithItsCapacity() {
        Graph<FlowNode, Double> graph = example().graph();

        assertEquals(10.0, weight(graph, FlowNode.in("A"), FlowNode.out("A")));
        assertEquals(4.0, weight(graph, FlowNode.in("B"), FlowNode.out("B")));
        assertEquals(3.0, weight(graph, FlowNode.in("C"), FlowNode.out("C")));
        assertEquals(10.0, weight(graph, FlowNode.in("D"), FlowNode.out("D")));
    }

    @Test
    void AC1_graphIsDirectedWithTwoNodesPerSpace() {
        Graph<FlowNode, Double> graph = example().graph();

        assertTrue(graph.isDirected());
        assertEquals(8, graph.vertices().size());
    }

    @Test
    void AC1_noArcFromOutBackToInOfTheSameSpace() {
        Graph<FlowNode, Double> graph = example().graph();

        assertNull(graph.edge(FlowNode.out("A"), FlowNode.in("A")));
    }

    @Test
    void AC1_countsSpacesAndLinks() {
        TrafficNetwork network = example();

        assertEquals(4, network.numSpaces());
        assertEquals(5, network.numLinks());
        assertEquals(Set.of("A", "B", "C", "D"), network.spaces());
    }

    @Test
    void AC1_capacityAndHasSpace() {
        TrafficNetwork network = example();

        assertEquals(4.0, network.capacity("B"));
        assertTrue(network.hasSpace("C"));
        assertFalse(network.hasSpace("Z"));
        assertFalse(network.hasSpace(null));
    }

    @Test
    void capacityOfUnknownSpaceIsRefused() {
        TrafficNetwork network = example();

        assertThrows(IllegalArgumentException.class, () -> network.capacity("Z"));
    }

    @Test
    void zeroCapacityIsAccepted() {
        Map<String, Double> capacities = capacities();
        capacities.put("B", 0.0);

        TrafficNetwork network = TrafficNetwork.of(capacities, links());

        assertEquals(0.0, weight(network.graph(), FlowNode.in("B"), FlowNode.out("B")));
    }

    // ---------------------------------------------------------------- AC2, D2

    @Test
    void AC2_eachLinkIsTwoInfiniteArcs() {
        Graph<FlowNode, Double> graph = example().graph();

        assertEquals(TrafficNetwork.INFINITE, weight(graph, FlowNode.out("A"), FlowNode.in("B")));
        assertEquals(TrafficNetwork.INFINITE, weight(graph, FlowNode.out("B"), FlowNode.in("A")));
        assertEquals(TrafficNetwork.INFINITE, weight(graph, FlowNode.out("B"), FlowNode.in("C")));
        assertEquals(TrafficNetwork.INFINITE, weight(graph, FlowNode.out("C"), FlowNode.in("B")));
    }

    @Test
    void AC2_totalArcsAreOnePerSpaceAndTwoPerLink() {
        Graph<FlowNode, Double> graph = example().graph();

        assertEquals(4 + 2 * 5, graph.edges().size());
    }

    @Test
    void AC2_linkGivenInBothDirectionsIsCountedOnce() {
        Map<String, Set<String>> links = new HashMap<>();
        links.put("A", Set.of("B"));
        links.put("B", Set.of("A"));

        TrafficNetwork network = TrafficNetwork.of(capacities(), links);

        assertEquals(1, network.numLinks());
        assertEquals(4 + 2, network.graph().edges().size());
    }

    @Test
    void linkToItselfIsIgnored() {
        Map<String, Set<String>> links = new HashMap<>();
        links.put("A", Set.of("A", "B"));

        TrafficNetwork network = TrafficNetwork.of(capacities(), links);

        assertEquals(1, network.numLinks());
        assertNull(network.graph().edge(FlowNode.out("A"), FlowNode.in("A")));
    }

    @Test
    void spaceWithoutLinksIsStillInTheNetwork() {
        TrafficNetwork network = TrafficNetwork.of(capacities(), new HashMap<>());

        assertEquals(4, network.numSpaces());
        assertEquals(0, network.numLinks());
        assertEquals(10.0, weight(network.graph(), FlowNode.in("A"), FlowNode.out("A")));
    }

    // ---------------------------------------------------------------- invalid input

    @Test
    void negativeCapacityIsRefused() {
        Map<String, Double> capacities = capacities();
        capacities.put("B", -1.0);

        assertThrows(IllegalArgumentException.class, () -> TrafficNetwork.of(capacities, links()));
    }

    @Test
    void nullCapacityIsRefused() {
        Map<String, Double> capacities = capacities();
        capacities.put("B", null);

        assertThrows(IllegalArgumentException.class, () -> TrafficNetwork.of(capacities, links()));
    }

    @Test
    void infiniteOrNaNCapacityIsRefused() {
        Map<String, Double> infinite = capacities();
        infinite.put("B", Double.POSITIVE_INFINITY);
        Map<String, Double> nan = capacities();
        nan.put("B", Double.NaN);

        assertThrows(IllegalArgumentException.class, () -> TrafficNetwork.of(infinite, links()));
        assertThrows(IllegalArgumentException.class, () -> TrafficNetwork.of(nan, links()));
    }

    @Test
    void linkToUnknownSpaceIsRefused() {
        Map<String, Set<String>> links = new HashMap<>();
        links.put("A", Set.of("Z"));

        assertThrows(IllegalArgumentException.class, () -> TrafficNetwork.of(capacities(), links));
    }

    @Test
    void nullMapsAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> TrafficNetwork.of(null, links()));
        assertThrows(IllegalArgumentException.class, () -> TrafficNetwork.of(capacities(), null));
    }

    @Test
    void nullNavigationGraphIsRefused() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> TrafficNetwork.of((NavigationGraph) null));

        assertEquals("Load the spaces first.", e.getMessage());
    }
}
Os testes usam o of(capacities, links), como combinámos no ponto 3. O of(NavigationGraph) só é testado no caso nulo, porque a conversão a partir dos ficheiros é coberta pelo TC-01 e pela #392.
No exemplo, as ligações vêm só num sentido, para provar que o AC2 as usa nos dois.
O infiniteOrNaNCapacityIsRefused testa a validação que acrescentaste.

Diz "ok" e passo ao MaxFlowTest.

ok

Ficheiro 6 de 6 (#388): JavaApp/shared-library/src/test/java/com/example/graph/flow/MaxFlowTest.java

java
package com.example.graph.flow;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
* Tests of {@link MaxFlow} (AC2 to AC5, A4, D3, D6, D7, D10).
*
* <p>Example of the readme (capacities in robots per minute):</p>
* <pre>
* A(10) — B(4) — D(10)
* A(10) — C(3) — D(10)
* B — C
* </pre>
* <p>From A to D: maximum flow 7 (4 through B, 3 through C); minimum cut {B, C}.</p>
*/
class MaxFlowTest {

    private static final double DELTA = 1e-9;

    // ---------------------------------------------------------------- helpers

    private static Map<String, Double> capacities(Object... idAndCapacity) {
        Map<String, Double> capacities = new LinkedHashMap<>();
        for (int i = 0; i < idAndCapacity.length; i += 2) {
            capacities.put((String) idAndCapacity[i], ((Number) idAndCapacity[i + 1]).doubleValue());
        }
        return capacities;
    }

    /** Links given as pairs "A-B"; each pair is stored in one direction only. */
    private static Map<String, Set<String>> links(String... pairs) {
        Map<String, Set<String>> links = new HashMap<>();
        for (String pair : pairs) {
            String[] ends = pair.split("-");
            links.computeIfAbsent(ends[0], k -> new HashSet<>()).add(ends[1]);
        }
        return links;
    }

    private static TrafficNetwork example() {
        return TrafficNetwork.of(capacities("A", 10, "B", 4, "C", 3, "D", 10),
                links("A-B", "A-C", "B-C", "B-D", "C-D"));
    }

    private static double cutCapacity(TrafficNetwork network, List<String> cut) {
        double sum = 0;
        for (String space : cut) {
            sum += network.capacity(space);
        }
        return sum;
    }

    // ---------------------------------------------------------------- AC3, D10: invalid requests

    @Test
    void AC3_sameOriginAndDestinationIsRefused() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> MaxFlow.compute(example(), "A", "A"));

        assertEquals("Origin and destination must be different.", e.getMessage());
    }

    @Test
    void unknownSpaceIsRefused() {
        IllegalArgumentException origin = assertThrows(IllegalArgumentException.class,
                () -> MaxFlow.compute(example(), "Z", "D"));
        IllegalArgumentException destination = assertThrows(IllegalArgumentException.class,
                () -> MaxFlow.compute(example(), "A", "Z"));

        assertEquals("Unknown space: Z.", origin.getMessage());
        assertEquals("Unknown space: Z.", destination.getMessage());
    }

    @Test
    void nullSpaceIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> MaxFlow.compute(example(), null, "D"));
        assertThrows(IllegalArgumentException.class, () -> MaxFlow.compute(example(), "A", null));
    }

    @Test
    void nullNetworkIsRefused() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> MaxFlow.compute(null, "A", "D"));

        assertEquals("Load the spaces first.", e.getMessage());
    }

    // ---------------------------------------------------------------- AC4: maximum flow

    @Test
    void AC4_readmeExampleGivesSeven() {
        FlowResult result = MaxFlow.compute(example(), "A", "D");

        assertEquals(7.0, result.maxFlow(), DELTA);
    }

    @Test
    void AC4_parallelPathsAreAdded() {
        TrafficNetwork network = TrafficNetwork.of(capacities("A", 10, "B", 4, "C", 3, "D", 10),
                links("A-B", "B-D", "A-C", "C-D"));

        assertEquals(7.0, MaxFlow.compute(network, "A", "D").maxFlow(), DELTA);
    }

    @Test
    void AC4_originCapacityLimits() {
        TrafficNetwork network = TrafficNetwork.of(capacities("A", 2, "B", 4, "C", 3, "D", 10),
                links("A-B", "A-C", "B-C", "B-D", "C-D"));

        FlowResult result = MaxFlow.compute(network, "A", "D");

        assertEquals(2.0, result.maxFlow(), DELTA);
        assertEquals(List.of("A"), result.cutSpaces());
    }

    @Test
    void AC4_destinationCapacityLimits() {
        TrafficNetwork network = TrafficNetwork.of(capacities("A", 10, "B", 4, "C", 3, "D", 5),
                links("A-B", "A-C", "B-C", "B-D", "C-D"));

        FlowResult result = MaxFlow.compute(network, "A", "D");

        assertEquals(5.0, result.maxFlow(), DELTA);
        assertEquals(List.of("D"), result.cutSpaces());
    }

    @Test
    void AC4_directLinkGivesTheSmallerCapacity() {
        TrafficNetwork network = TrafficNetwork.of(capacities("A", 5, "D", 3), links("A-D"));

        FlowResult result = MaxFlow.compute(network, "A", "D");

        assertEquals(3.0, result.maxFlow(), DELTA);
        assertEquals(List.of("D"), result.cutSpaces());
    }

    @Test
    void zeroCapacitySpaceBlocksItsPaths() {
        TrafficNetwork network = TrafficNetwork.of(capacities("A", 10, "B", 0, "C", 3, "D", 10),
                links("A-B", "A-C", "B-C", "B-D", "C-D"));

        FlowResult result = MaxFlow.compute(network, "A", "D");

        assertEquals(3.0, result.maxFlow(), DELTA);
        assertFalse(result.flowPerSpace().containsKey("B"));
    }

    @Test
    void decimalCapacities() {
        TrafficNetwork network = TrafficNetwork.of(capacities("A", 10, "B", 2.5, "C", 1.25, "D", 10),
                links("A-B", "A-C", "B-C", "B-D", "C-D"));

        assertEquals(3.75, MaxFlow.compute(network, "A", "D").maxFlow(), DELTA);
    }

    // ---------------------------------------------------------------- AC2: both directions

    @Test
    void AC2_flowUsesBothDirections() {
        // links stored as A-B, B-D, ...: the flow from D to A uses them backwards
        FlowResult result = MaxFlow.compute(example(), "D", "A");

        assertEquals(7.0, result.maxFlow(), DELTA);
    }

    // ---------------------------------------------------------------- A4: no path

    @Test
    void noPathGivesZero() {
        TrafficNetwork network = TrafficNetwork.of(capacities("A", 10, "B", 4, "C", 3, "D", 10, "E", 5),
                links("A-B", "A-C", "B-C", "B-D", "C-D"));

        FlowResult result = MaxFlow.compute(network, "A", "E");

        assertEquals(0.0, result.maxFlow(), DELTA);
        assertTrue(result.cutSpaces().isEmpty());
        assertTrue(result.flowPerSpace().isEmpty());
    }

    @Test
    void zeroCapacityOriginGivesZeroAndNoCut() {
        TrafficNetwork network = TrafficNetwork.of(capacities("A", 0, "D", 10), links("A-D"));

        FlowResult result = MaxFlow.compute(network, "A", "D");

        assertEquals(0.0, result.maxFlow(), DELTA);
        assertTrue(result.cutSpaces().isEmpty());      // A4 kept: no flow, no cut space
    }

    // ---------------------------------------------------------------- AC5, D6, D7: result

    @Test
    void AC5_cutIsTheSaturatedSpaces() {
        FlowResult result = MaxFlow.compute(example(), "A", "D");

        assertEquals(List.of("B", "C"), result.cutSpaces());
    }

    @Test
    void AC5_flowPerSpace() {
        FlowResult result = MaxFlow.compute(example(), "A", "D");

        Map<String, Double> flow = result.flowPerSpace();
        assertEquals(4, flow.size());
        assertEquals(7.0, flow.get("A"), DELTA);
        assertEquals(4.0, flow.get("B"), DELTA);
        assertEquals(3.0, flow.get("C"), DELTA);
        assertEquals(7.0, flow.get("D"), DELTA);
    }

    @Test
    void D7_flowPerSpaceIsSortedByFlowThenById() {
        FlowResult result = MaxFlow.compute(example(), "A", "D");

        assertEquals(List.of("A", "D", "B", "C"), new ArrayList<>(result.flowPerSpace().keySet()));
    }

    @Test
    void cutCapacityEqualsMaxFlow() {
        //        P1(5) — Q1(4)
        // S(100) P2(6) <        > T(100)
        //        P3(7) — Q2(8)
        TrafficNetwork network = TrafficNetwork.of(
                capacities("S", 100, "P1", 5, "P2", 6, "P3", 7, "Q1", 4, "Q2", 8, "T", 100),
                links("S-P1", "S-P2", "S-P3", "P1-Q1", "P2-Q1", "P2-Q2", "P3-Q2", "Q1-T", "Q2-T"));

        FlowResult result = MaxFlow.compute(network, "S", "T");

        assertEquals(12.0, result.maxFlow(), DELTA);
        assertEquals(result.maxFlow(), cutCapacity(network, result.cutSpaces()), DELTA);
        assertEquals(List.of("Q1", "Q2"), result.cutSpaces());
    }

    @Test
    void cutCapacityEqualsMaxFlowInTheReadmeExample() {
        TrafficNetwork network = example();
        FlowResult result = MaxFlow.compute(network, "A", "D");

        assertEquals(result.maxFlow(), cutCapacity(network, result.cutSpaces()), DELTA);
    }

    // ---------------------------------------------------------------- D5: network is not changed

    @Test
    void D5_sameNetworkCanBeUsedTwice() {
        TrafficNetwork network = example();

        FlowResult first = MaxFlow.compute(network, "A", "D");
        FlowResult second = MaxFlow.compute(network, "A", "D");

        assertEquals(first, second);
        assertEquals(4.0, network.capacity("B"));
    }
}

Os valores esperados foram calculados à mão. Os dois casos menos óbvios:

AC4_destinationCapacityLimits: o corte é só {D}, porque D(5) é menor do que B+C (7) e do que A (10).
cutCapacityEqualsMaxFlow: o máximo é 12 = Q1(4) + Q2(8), menos do que P1+P2+P3 = 18.

Passos para fechar a #388. Confirma primeiro que o TrafficNetwork e o MaxFlow no repositório são os esqueletos, não o teu código.

PC, terminal normal, pasta projeto/JavaApp:

mvn -pl shared-library test -Dtest='TrafficNetworkTest,MaxFlowTest' -Dsurefire.failIfNoSpecifiedTests=false

Espera-se: compila, e os testes falham com UnsupportedOperationException.

Depois, na pasta projeto:

git add JavaApp/shared-library/src/main/java/com/example/graph/flow JavaApp/shared-library/src/test/java/com/example/graph/flow
git commit -m "test(USEI15): add failing unit tests and skeletons for max flow (#388)"

Sem push.

Mostra-me o resultado do mvn.

git commit -m "test(USEI15): add failing unit tests for traffic network and max flow (#388)"

FIz antes este, já tenho feito o maxflow então pronto, não mandei os record também vamos fazer o network então

Antes de passarmos ao TrafficNetwork, há duas coisas nesse commit:

Faltam os records. Os testes usam o FlowNode e o FlowResult, por isso o commit sozinho não compila. Como ainda não fizeste push, corrige com um amend.

PC, terminal normal, pasta projeto:

git add JavaApp/shared-library/src/main/java/com/example/graph/flow/FlowNode.java JavaApp/shared-library/src/main/java/com/example/graph/flow/FlowResult.java
git commit --amend --no-edit
O MaxFlow já foi completo na #388. Já está feito e não é grave, porque não fizeste push. A consequência é que o commit da #390 vai ser pequeno: os testes do MaxFlow a ficarem verdes depois da #389, mais algum ajuste que apareça.

Confirma quando fizeres o amend. Aí dou-te a #388 como fechada com o tempo gasto e começo a contar a #389 (TrafficNetwork).

tiago@ASUS:~/Desktop/Faculdade/ISEP/2ºano_1ºsemestre/LAPR3/projeto_integrador/projeto$ git status
On branch main
Your branch is ahead of 'origin/main' by 1 commit.
(use "git push" to publish your local commits)

Changes not staged for commit:
(use "git add <file>..." to update what will be committed)
(use "git restore <file>..." to discard changes in working directory)
modified:   JavaApp/shared-library/src/main/java/com/example/graph/flow/FlowNode.java
modified:   JavaApp/shared-library/src/main/java/com/example/graph/flow/FlowResult.java
modified:   JavaApp/shared-library/src/main/java/com/example/graph/flow/MaxFlow.java
modified:   JavaApp/shared-library/src/main/java/com/example/graph/flow/TrafficNetwork.java
modified:   doc/USEI15/readme.md

o maxflow não foi

decidi apenas mandar os testes

Podes fechar a #388.

Só ficaram os testes no commit. Isso quer dizer que esse commit sozinho não compila, porque as classes de produção estão nos commits seguintes. Como só fazes push quando estiver tudo verde, o main nunca recebe testes a falhar, por isso cumpre a tua regra.

#388: das 13:40 às 14:15, 0,6 h.

#389 começou às 14:15. O teu TrafficNetwork já está completo, por isso o próximo passo é correr os testes.

PC, terminal normal, pasta projeto/JavaApp:

mvn -pl shared-library test -Dtest=TrafficNetworkTest -Dsurefire.failIfNoSpecifiedTests=false

Mostra-me o resultado. O readme.md alterado deixa-o fora deste commit; vai na #393.

deu build- success

Confirma só que os testes correram mesmo. Na saída do mvn tem de aparecer:

Tests run: 18, Failures: 0, Errors: 0, Skipped: 0

Se aparecer, faz o commit da #389. Inclui o FlowNode, porque o TrafficNetwork depende dele.

PC, terminal normal, pasta projeto:

git add JavaApp/shared-library/src/main/java/com/example/graph/flow/FlowNode.java JavaApp/shared-library/src/main/java/com/example/graph/flow/TrafficNetwork.java
git commit -m "feat(USEI15): build traffic network with split spaces and two-way links (#389)"

Sem push: o MaxFlowTest ainda não está verde. Diz-me quando estiver feito.

como assim não está verde

Checking which committed files the MaxFlow test depends on.

O MaxFlowTest ainda não foi corrido e o MaxFlow ainda não foi para nenhum commit. Por isso não sabemos se está verde.

Depois do commit da #389, o histórico fica assim:

Commit	Tem	mvn clean verify nesse ponto
#388	os dois testes	não compila
#389	+ FlowNode, TrafficNetwork	não compila (falta o MaxFlow e o FlowResult para o MaxFlowTest)
#390	+ FlowResult, MaxFlow	tem de dar tudo verde

Se fizesses push agora, o main ficava com o MaxFlowTest sem o MaxFlow, e o build partia. Por isso o push só se faz depois da #390, com o mvn clean verify todo a passar.

No teu PC o MaxFlow até pode já funcionar, porque está escrito. Vamos confirmar isso na #390.

como assim não está correto?

Nada está errado. Não disse que o MaxFlow está incorreto. Disse que ainda não foi verificado.

O teu código: revi o MaxFlow e parece correto.
O que falta: correr o MaxFlowTest para o confirmar, e fazer o commit do MaxFlow e do FlowResult. Isso é a #390.

"Verde" quer dizer testado e a passar. Por agora só o TrafficNetworkTest passou.

Faz o commit da #389 e passamos à #390.

Os testes passaram e completei o max flow

Podes fechar a #389, depois de fazeres o commit que te dei.

#389: das 14:15 às 14:19, 0,1 h. Uma parte do TrafficNetwork foi escrita no tempo da #388. Se quiseres que o Spent mostre isso, podes passar algum tempo da #388 para a #389. O total das duas é 0,7 h.

#390 começou às 14:19.

PC, terminal normal, pasta projeto/JavaApp:

mvn clean verify

Tem de passar tudo: os 18 testes do TrafficNetworkTest, os 20 do MaxFlowTest e os testes do resto do projeto. Mostra-me o resumo (Tests run: ...) ou os erros, se houver.

calma que ficheiros foram nesse commit

Se usaste o comando que te dei, foram estes dois ficheiros:

JavaApp/shared-library/src/main/java/com/example/graph/flow/FlowNode.java
JavaApp/shared-library/src/main/java/com/example/graph/flow/TrafficNetwork.java

Para confirmares, no PC, terminal normal, pasta projeto:

git show --stat HEAD

Ficaram de fora o FlowResult, o MaxFlow (vão na #390) e o readme.md (vai na #393).

pronto perfeito, com isto fica a 389 feita

Sim, a #389 fica feita com esse commit, sem push.

Seguimos na #390 (começou às 14:19). No PC, terminal normal, na pasta projeto/JavaApp:

mvn clean verify

Mostra-me o resumo dos testes.

tiago@ASUS:~/Desktop/Faculdade/ISEP/2ºano_1ºsemestre/LAPR3/projeto_integrador/projeto/JavaApp$ mvn clean verify [INFO] Scanning for projects... [INFO] ------------------------------------------------------------------------ [INFO] Reactor Build Order: [INFO] [INFO] java-apps

COLADO
Committing the max-flow code and pushing it.

Está tudo verde: MaxFlowTest 20/20, TrafficNetworkTest 18/18, e o BUILD SUCCESS em todos os módulos.

Commit da #390 e push. PC, terminal normal, pasta projeto:

git add JavaApp/shared-library/src/main/java/com/example/graph/flow/FlowResult.java JavaApp/shared-library/src/main/java/com/example/graph/flow/MaxFlow.java
git commit -m "feat(USEI15): compute maximum flow, flow per space and minimum cut (#390)"
git push

Agora o push já pode ser feito: os três commits (#388, #389 e #390) vão juntos e o main fica verde. O readme.md continua fora.

Depois do push, podes fechar a #390.

#390: das 14:19 às 14:25, 0,1 h. O grosso do MaxFlow foi escrito no tempo da #388 (das 14:01 às 14:07). Se quiseres reparti-lo no Spent, o total das três issues é 0,8 h.

A seguir vem a #391: a opção 5 no menu do Planning, com a MaxFlowUI e a flag feature.maxFlow. Diz "ok" quando o push estiver feito.

o que modificou no readme

Só a linha da A2, que alterei quando me disseste "corrige tu":

diff
- | A2 | The capacities are non-negative numbers (they may have decimals). A space with capacity 0 blocks every path through it. | Robots per minute from the spaces file. |
+ | A2 | The capacities are non-negative numbers. A space with capacity 0 blocks every path through it. | Robots per minute, column `capacity_robots_per_min` of `spaces.csv`. |

Para confirmares, no PC, terminal normal, pasta projeto:

git diff doc/USEI15/readme.md

pois é isso

Combinado: essa alteração fica para o commit da #393, junto com o resto do relatório.

Se o push estiver feito, podes fechar a #390.

Passamos à #391 (opção 5 no menu do Planning)? Para isso preciso de ver o PlanningConsoleUI e um dos testes de opção que já existem (por exemplo o PlanningCablePlanOptionTest), para seguir o mesmo padrão e a mesma flag. Diz "ok" e eu leio-os.

tenho que fazer um commit dessa alteração para conseguir dá pull, referencio à issue do readme

Weighing stash-and-pull against a plain pull before committing.

Tens duas formas de o fazer.

1. Recomendada: guardar a alteração à parte, fazer o pull e repô-la. Não cria nenhum commit, por isso a #393 continua com um commit só.

PC, terminal normal, pasta projeto:

git stash
git pull --rebase
git stash pop
git push

2. Fazer o commit agora, referenciando a #393.

git add doc/USEI15/readme.md
git commit -m "docs(USEI15): clarify capacity assumption A2 (#393)"
git pull --rebase
git push

Funciona, mas a #393 fica com dois commits, o que vai contra a tua regra de um commit por issue.

Em ambos os casos usa --rebase, para o histórico não ficar com um commit de merge no meio dos teus três.git 