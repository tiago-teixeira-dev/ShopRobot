## Nota sobre o uso de IA

Nesta sessão usei duas ferramentas de IA (Claude, Anthropic):

1. **Claude Code** (conversa abaixo): propôs e escreveu o código das sub-issues #381 e #382 e a atualização do readme, sempre com a minha autorização antes de alterar o repositório.
2. **Claude (chat)**: ajudou-me a rever mais depressa as propostas de código da primeira sessão e a formular algumas das minhas perguntas e respostas.

As decisões finais foram minhas, e revi e testei o código antes de cada commit.

---

repo
Folder

Confirma se tens acesso à pasta repo no meu computador, tens permissão de visualizar todos os ficheiros, não podes editar nem criar nada sem eu dar permissão assim como não tens permissão de dar commits, push, pull, brach, merge, qualquer funcionalidade desse genero

Vou confirmar listando o conteúdo da pasta, só em modo de leitura.

Sim, consigo aceder à pasta C:\FACULDADE\LAPR3\repo e ler o que lá está. Na raiz tens:

Pastas: .git, .github, .idea, ARQCP, database, doc, emails, JavaApp, management
Ficheiros: .gitignore, .mailmap, generate-diagrams.sh, README.md

As regras que vou seguir nesta pasta:

Posso: ver e ler todos os ficheiros e sugerir alterações aqui na conversa.
Não vou fazer sem me dares autorização: editar, criar, mover ou apagar ficheiros.
Nunca vou fazer: commit, push, pull, fetch, merge, rebase, checkout, criar ou mudar de branch, stash, abrir pull requests, ou qualquer outro comando que altere o repositório ou o remoto. Isso fica contigo. Também não vou mexer na pasta .git.

Uma nota técnica: alguns comandos git só de leitura (por exemplo git log, git status, git diff) podem dar-me contexto útil. Só os uso se me disseres que posso.

O que queres que veja primeiro?

também estás conectado ao github verifica se tens acesso ao repositorio SEM3PI é o repositório que quero que vejas, é onde está a gestão do projeto que vou querer que me ajudes a desenvolver, nao tens permissao para editar nada só para ler

O SEM3PI não aparece na lista de repositórios a que tenho acesso. Vou ver o remoto configurado na tua cópia local para saber a que conta pertence (só leitura).

Não tenho acesso ao SEM3PI através da ligação ao GitHub.

O que verifiquei (só leitura, nada foi alterado):

No GitHub vejo apenas três repositórios teus: futsal-team-manager, paw-ecommerce-portal e carlos-francisco-pires.
Pelo remoto da tua pasta local, o repositório é Departamento-de-Engenharia-Informatica/SEM3PI-26-27-2DH04. Pertence à organização do departamento, não à tua conta.
Pedi para o ligar só em modo de leitura e o GitHub respondeu que esta ligação não tem acesso a ele.

Porque não funciona: a ligação ao GitHub só tem permissão para repositórios da tua conta pessoal. Para chegar aos repositórios da organização, a app do Claude no GitHub tem de ter acesso a essa organização. Normalmente só um administrador da organização (neste caso, o departamento ou os docentes) pode dar esse acesso, por isso pode não estar nas tuas mãos.

Formas de eu ver o projeto na mesma, sempre só em leitura:

A tua cópia local em C:\FACULDADE\LAPR3\repo. Já tenho acesso e dá para ler o código, a documentação e a pasta management. A cópia só está tão atualizada como o teu último pull, e esse pull fazes tu.
O GitHub no teu Chrome, já com a tua sessão iniciada. Assim vejo o que só existe no site: issues, o board do Project, milestones, pull requests e as atas. Limito-me a ler as páginas, sem clicar em nada que altere o repositório.
Tentares dar acesso à organização: em claude.ai, abre Settings → Connectors e volta a ligar o GitHub, autorizando a organização Departamento-de-Engenharia-Informatica. Se pedir aprovação de um administrador, provavelmente não vale a pena insistir.

Como a gestão do projeto deve estar sobretudo nas issues e no board, a opção 2 junto com a 1 parece-me a melhor. Queres que abra o repositório no Chrome para ver a gestão do projeto?

Ok podes entrar no github pelo Chrome se precisares

github.com

Pelo Chrome, com a tua sessão do GitHub, consigo aceder ao SEM3PI-26-27-2DH04. Só abri e li páginas: não cliquei em nada nem alterei nada, e já fechei o separador.

O que vi:

README: o projeto é o ShopRobot. Explica o que há em cada pasta (doc/, JavaApp/, management/, lib/), como compilar com Maven e Java 21, e diz que os diagramas são feitos em PlantUML.
Issues: 167 abertas e 296 fechadas. As mais recentes são as atas das Daily Meetings (30/11 a 03/12, abertas por ti) e as tasks da USAC10 (readme e QA review).
Pull requests: há 2 abertos.
Projects: a página não acabou de carregar enquanto lá estive, por isso ainda não vi o board. Vejo-o quando for preciso.

As minhas regras para este repositório são as mesmas da pasta local: só leio. Não vou criar issues nem comentários, mexer no board, aprovar ou fazer merge de PRs, nem fazer qualquer outra alteração.

Por onde queres começar? Por exemplo, a próxima user story que te foi atribuída, o estado do sprint atual ou a USAC10.

Quero que primeiro me faças um resumo do Sprint 3 para ver se está tudo bem

Vou ver o milestone do Sprint 3 no GitHub e a pasta management na tua cópia local, só para leitura.

github.com

Já tenho a lista completa. Vou ler o Sprint Planning (#299) e a última daily (#467) para saber as datas e o objetivo do sprint.

Ainda não está tudo bem. A organização do board é boa, mas o sprint está atrasado e há algumas incoerências a corrigir. Li o board (Iteration 3), o Sprint Planning (#299), a daily de 03/12 (#467) e a pasta management, e não alterei nada.

Visão geral
Sprint 3: de 23/11 a 13/12. Hoje é 04/12 e, tirando o feriado de 8/12, sobram cerca de 5 dias úteis e 2 fins de semana.
Âmbito: 22 user stories (126 SP e 162,5 h estimadas).
Estado no board:
Estado	Stories	SP
Done	USLP13, USLP16, USEI11, USAC02	26 (21%)
Doing	USLP14 (6/7), USLP17 (6/10), USLP18 (5/8), USEI14 (1/6)	23
ToDo	USLP15, USEI12, USEI13, USEI15, USEI16, USAC01 e USAC03 a USAC10	77
A daily de 03/12 registava 30 de 141 sub-issues feitas e 29,4 h gastas de 162,5 h.
Problemas, do mais grave para o menos grave
O ritmo não chega. Já passou cerca de metade do sprint e só 21% dos SP estão feitos. O pior é a ARQCP: das 10 stories só a USAC02 está feita. No Sprint 2 a velocidade foi de 73 SP e agora planearam 126. Pelo próprio plano, a seguir corta-se o que é P2 (USEI15, USEI16 e USAC10). Convém decidirem isso já, e não no último dia.
Há stories em Done com o QA por fazer, o que vai contra a vossa DoD (o QA é sempre a última sub-issue):
USLP16 (#324): o QA #332 do João ainda está em Product Backlog.
USAC02 (#410): o QA #415 está pendente, segundo a daily.
USEI11 (#353): o QA #361 do Gonçalo está pendente, também segundo a daily.
USLP13 (#300): na daily aparecia com 6/7 sub-issues.
A daily de 03/12 não bate certo com o board. A daily põe a USEI11, a USLP14 e a USEI14 em ToDo e a USLP16 em Doing, mas o board já as mostra mais à frente. Além disso, as secções do Tiago e do Gonçalo estão vazias. Pode ser que o board tenha sido atualizado depois da reunião, mas, tal como está, a ata dá uma imagem errada.
As sub-issues não acompanham o estado da story-mãe. Por exemplo, as tasks da USEI14 e da USEI16 estão em Product Backlog enquanto a story está em Doing ou ToDo. Se o burndown ou o avaliador olharem para o estado das tasks, o progresso real fica escondido.
Há tasks soltas no board. A #397 (USEI16) e a #455 (USAC09) são do tipo Task mas aparecem como itens de topo, porque não estão ligadas como sub-issue de nenhuma story. Na USEI16 aparece também "1 sub-issue not in this project".
Faltam horas gastas. A USLP13, a USEI11 e a USAC02 estão em Done sem Spent (h). Como o burndown usa estes campos, vai sair errado.
O Sprint Planning está incompleto: hora, local, presentes e ausentes, horas disponíveis por membro e "Confirmed by" estão em branco.
Detalhes menores:
O filtro do board (-iteration:"Iteration 1" -iteration:"Iteration 2") também apanha itens sem iteração: dailies de 19 a 21/11, a retrospetiva do Sprint 2 e dois bugfixes. Por isso aparecem 35 itens e não só as 22 stories. Filtrar por iteration:"Iteration 3" dá uma vista mais limpa.
Na tua cópia local, a autoavaliação do Sprint 3 ainda tem o nome do template: PI2627-SA-2TTXX-Sprint3.xlsx em vez de 2DH04.
Tu apareces como "Francisco Pires" no planning e como "Carlos Pires" na daily.
A tua parte (és o Scrum Master)
DEV: USEI14 (Doing, 1/6), USEI16 (ToDo, 1/8 + #397) e USAC04 (ToDo). A USEI11 já está em Done, por isso a USEI14 e a USEI16 deixaram de estar bloqueadas. A USAC04 continua à espera da USAC03 do João, que nem começou.
QA: USLP15, USLP17, USEI15, USAC01 e USAC10.

Não abri as sub-issues de cada story uma a uma, por isso as contagens são as que o board mostra.

Queres que te prepare uma proposta de replaneamento (o que cortar e quem faz o quê até 13/12), ou que me concentre primeiro na USEI14?

Quero que me dês uma proposta de resolução para a USEI14, quero que faças tudo dividio em sub issues como tens no github. O workflow vai ser o seguinte peço para começares a sub issue tu vais fazer uma breve explicação do que se pretende fazer nessa sub issue, quero que me apresentes todo o código necessário para acabar essa sub issue, quero tudo fundamentado, de seguida eu vou rever o que fizeste e posso te apresentar perguntas ou outras propostas de resolução quero que tu analises o que eu te disser caso seja uma propostadiferente de resoluçao quero que vejas se está bem fundamentada e é melhor do que a que fizeste, caso seja quero que me corrijas o codigo que fizeste quando o codigo estiver do meu agrado eu vou te dar a permissão para colocares dentro do repositorio e ai sim tens permissao para criar e editar, manda me a mensagem da commit que precisar de mandar, devo fazer uma commit por sub issue com efs #N como está no github. Utiliza o readme que ja esta no repositorio paraa verificar se tens tudo o que é necesário para começar, depois quero que me faças um breve resumo do objetivo da USEI14 e de seguida poderemos começar com o workflow

Primeiro vou ler o readme da USEI14 e o código da USEI11 em que ela assenta. É tudo só leitura.

github.com

Combinado. Vou seguir o workflow que descreveste e o readme está pronto para começar. Falta só uma coisa do teu lado antes de passarmos ao código.

Verificação do readme (doc/USEI14/readme.md)

O readme tem tudo o que é preciso: user story, AC1 a AC4, pressupostos A1 a A4, decisões D1 a D10 (Kruskal + Union-Find), classes a criar, testes planeados, exemplo de teste, complexidade e o formato do estudo empírico.

O bloqueio: a tua cópia local está desatualizada. Não tem doc/USEI11, nem os packages graph e navigation, nem os datasets. No GitHub (main) já estão:

com.example.graph: as classes das aulas (Graph, CommonGraph, Edge, Algorithms, map/, matrix/).
com.example.navigation: NavVertex, NavEdge, NavigationGraph, NavigationReader, ComponentInfo, etc.

Como não faço pull, tens de fazer tu git pull no main. Depois disso leio o código real da USEI11 e escrevo a USEI14 em cima das classes que existem, sem inventar nomes.

O que vou confirmar depois do pull (o readme marca estes pontos como "to confirm"):

Os nomes e métodos reais de NavVertex e NavEdge: id da aresta, distance_m e ids dos espaços.
A1: se o NavigationGraph guarda também o grafo original, com todas as partes, ou só a maior componente. Se guardar só a maior, a opção "Original graph" precisa de uma pequena alteração do lado da USEI11, e isso vê-se com o João.
D8: como está o menu do app-three (Planning) e que número de opção ficou para a USEI14.
Onde estão os datasets Small, Medium e Large, necessários para o #384.
Resumo da USEI14

O System Planner quer instalar os cabos da rede de comunicação ao longo dos segmentos por onde se anda no centro comercial, gastando o mínimo de cabo possível. Num grafo, isto é uma árvore de cobertura mínima (minimum spanning tree): escolher arestas que liguem todos os vértices com o menor comprimento total. Se o grafo tiver várias partes separadas, faz-se uma árvore por parte, o que dá uma floresta de cobertura mínima, e mostra-se quantas partes existem.

Algoritmo: Kruskal. Ordena-se os segmentos do mais curto para o mais longo e aceita-se cada um que ligue dois vértices ainda não ligados. Escolheu-se Kruskal em vez de Prim porque dá logo uma árvore por parte numa só execução (AC3).
"Já estão ligados?" responde-se com um Union-Find com path compression e union by size, com custo quase O(1) por operação.
Complexidade total: O(E log E), dominada pela ordenação.
Saída: um resumo na consola, a lista de segmentos se o utilizador pedir, e um CSV em output/usei14-cable-plan.csv.
Sub-issues (ordem que proponho)
#	Sub-issue	Estado no board
#381	Testes unitários primeiro (TDD): UnionFindTest, CablePlannerTest	Product Backlog
#382	UnionFind + CablePlanner (Kruskal) + records CableSegment, CablePart, CablePlan	Product Backlog
#383	Opção no Planning (CablePlanUI, escolha do grafo, CSV, feature flag)	Product Backlog
#384	Estudo empírico Small/Medium/Large (CablePlannerBenchmark)	Product Backlog
#385	Relatório técnico no readme	Done (0,5 h), mas ainda faltam o diagrama de sequência e os resultados do estudo empírico
#386	QA	É do Gonçalo, eu não faço

Por isso o #385 vai precisar de um último commit no fim (ou de reabrir a sub-issue), com o diagrama e a tabela do estudo preenchida.

Uma nota sobre as mensagens de commit: no repositório os commits seguem o formato [USEI11] Descrição…. Para manter o padrão da equipa, proponho [USEI14] <descrição> refs #N. Diz-me se preferes outro formato.

Quando tiveres feito o pull, diz-me "começa #381". Leio primeiro o código da USEI11 e depois apresento a explicação e o código, tudo fundamentado, sem escrever nada no repositório até me dares autorização.

Já fiz o pull, sim o readme está desatualizado quero que verifiques se tens tudo necessario para fazer quais subissues?

Vou ler o código da USEI11 que agora tens na tua cópia, só em modo de leitura.

A1 fica resolvido: a USEI11 guarda os dois grafos, originalGraph() e referenceGraph(). Vou ver agora a interface Graph, o menu do Planning e os datasets.

Tenho tudo o que preciso para fazer todas as tuas sub-issues (#381 a #385). A #386 é o QA do Gonçalo. O readme está desatualizado em alguns pontos, mas nenhum me impede de começar: ajusto a implementação ao código real e corrigimos o readme no #385.

O que confirmei no código
Necessário	Estado	Onde
Classes das aulas	✅	com.example.graph: Graph, MapGraph, Edge, Algorithms
Tipos do grafo	✅	Graph<NavVertex, NavEdge>. NavEdge é um record com edgeId, vertexA < vertexB, distanceM, kind e spaceIds
Grafo de referência e grafo original (A1)	✅	NavigationGraph.referenceGraph() e originalGraph()
Menu do Planning	✅	PlanningConsoleUI: só tem a opção 1, e navigationGraph() devolve um Optional
Padrão das feature flags	✅	System.getProperty(flag, "true"), ligadas por defeito
Datasets	✅	data/esinf/{small,medium,large}: cerca de 5,9 mil, 11,2 mil e 40,2 mil vértices; 17,6 mil, 36 mil e 141 mil linhas de arestas
Frameworks de teste	✅	JUnit 5 e Mockito; há o NavFixture e o NavigationGraphStudy da USEI11 para reutilizar no estudo
Onde o readme da USEI14 está desatualizado
A1 fica resolvido. Os dois grafos existem, por isso a escolha 1/2 do D8 funciona sem pedir nada ao João.
A3 mudou. A USEI11 já junta os registos repetidos num só NavEdge. Se os comprimentos forem diferentes, descarta-os como inválidos (resposta do professor no fórum), em vez de ficar com o mais curto. O teste parallelSegmentsUseTheShortest deixa de fazer sentido.
Novo cuidado. O MapGraph não dirigido guarda cada segmento duas vezes, uma em cada sentido (numEdges() é o dobro dos segmentos). Por isso o edges() tem de ser deduplicado. Sem isso, o Kruskal funcionava na mesma, mas a ordenação teria o dobro do trabalho. Isto entra como teste novo.
D4: o desempate passa a usar vertexA, vertexB (ints) e edgeId.
D8: a USEI14 fica na opção 2 do menu. Confirma com a equipa que a USEI15 e a USEI16 ficam com a 3 e a 4.
D10: o caso "grafo não carregado" já é tratado na UI (Optional vazio). O CablePlanner só recusa null.
Dois pontos práticos
Não há Maven na máquina onde eu corro comandos sobre a tua pasta (há java, mas não mvn). Para testar o código antes de to entregar, que é uma regra tua, posso fazer uma de duas coisas:
correr os testes num ambiente meu na cloud, com uma cópia do projeto, sem tocar na tua pasta (recomendo esta);
instalar o Maven na máquina e correr lá. Isto cria pastas target/ dentro do repositório. Estão no .gitignore, mas são escritas na tua pasta.
Package: o readme põe tudo em com.example.graph.cable, mas o CablePlanner depende de NavEdge, que é do domínio. Proponho:
UnionFind (genérico) em com.example.graph, ao lado das classes das aulas;
CablePlanner e os records em com.example.navigation.cable.

Assim o package das aulas fica sem dependências do domínio. Se preferires manter o que está no readme, não há problema.

Diz-me qual das duas opções de teste preferes e se aceitas a mudança de package. Depois, quando disseres "começa #381", avanço.

Ok os testes podes me fazer um guia no final, quando estiver o codigo bem e no repo. Fazes me um guia de maneira a que quando acabar tenho tudo testado

Ajustando a forma de entrega ao pedido de testes.

Combinado. Não corro os testes. Quando o código estiver no repositório, faço-te um guia para validares tudo de ponta a ponta:

mvn clean verify, primeiro por módulo e depois o projeto todo;
que testes devem passar em cada sub-issue e quantos são;
testes manuais na consola do Planning (TC-01 a TC-05 do readme), com as respostas esperadas;
como correr o estudo empírico (#384) e onde preencher os valores;
uma checklist final da DoD.

Enquanto fazemos as sub-issues, vou dizendo em cada uma que testes ela acrescenta, para o guia final não ter surpresas.

Ainda falta a tua decisão sobre o package:

A (o que proponho): UnionFind em com.example.graph, e o CablePlanner e os records em com.example.navigation.cable.
B (o que está no readme): tudo em com.example.graph.cable.

Quando escolheres, diz "começa #381" e eu avanço.

Concordo faz assim UnionFind em example.graph e o CablePlanner e os records em navigation.cable. Depois no final atualiza os packages no readme. Continua sem escrever nada no repositório.

Decidindo seguir com a tarefa seguinte.

Fica assim: UnionFind em com.example.graph, e o CablePlanner e os records em com.example.navigation.cable. Atualizo os packages no readme no #385 e não escrevo nada no repositório até me dares autorização. Passo já à #381; primeiro leio o estilo dos testes da USEI11 para manter a consistência.

Podes apresentar me a proposta de resolução da sub issue 381

Sub-issue #381: escrever primeiro os testes unitários (TDD)
O que se pretende

A #381 é a fase vermelha do TDD: escrever os testes que definem o comportamento esperado antes de existir o algoritmo. O título da sub-issue pede quatro grupos de casos: uma componente, várias componentes, um vértice sozinho e comprimentos iguais. Acrescentei os casos-limite que o readme e a DoD exigem: grafo vazio, grafo não carregado, grafo dirigido e grafo não alterado.

Para os testes compilarem, este commit também define a API, ou seja, o contrato que a #382 vai implementar:

os records CablePart e CablePlan ficam já completos, porque são só dados;
o UnionFind e o CablePlanner ficam como stubs que lançam UnsupportedOperationException.

Assim, depois deste commit o projeto compila mas os testes novos falham. É de propósito.

Decisões e fundamentação
#	Decisão	Porquê
1	Não crio o CableSegment (estava no readme). Os records usam diretamente o NavEdge.	O NavEdge da USEI11 já tem o id da aresta, os dois vértices, o comprimento e os espaços. Um CableSegment repetia esses dados (DRY).
2	O CablePlan guarda só as partes. O número de partes, a lista de segmentos e o comprimento total são métodos calculados a partir delas. O CablePart.lengthM() também é calculado.	Não há dados guardados em duplicado que possam ficar incoerentes entre si. O custo é O(segmentos), desprezável.
3	As partes são numeradas como na USEI11: mais vértices primeiro, depois mais ligações, depois o menor id de vértice.	A "Part 1" do plano de cabos é a mesma "Part 1" que a opção 1 do Planning mostra. Há um teste para isto.
4	Desempate em comprimentos iguais: vertexA, depois vertexB (D4).	O NavEdge já garante vertexA < vertexB e a USEI11 junta os registos repetidos, por isso o par de vértices é único e a ordem fica total e determinista.
5	Teste novo: cada segmento conta uma vez.	O MapGraph não dirigido guarda cada segmento nos dois sentidos (numEdges() = 2 × segmentos). Sem deduplicação, o plano podia repetir segmentos.
6	Teste de força bruta: 40 grafos aleatórios de 6 vértices (seed fixa), comparados com o mínimo obtido testando todos os subconjuntos de arestas.	Prova a AC2 ("o menor comprimento total") sem confiar num valor calculado à mão. A seed fixa torna o teste repetível.
7	null → IllegalArgumentException("Load the navigation graph first."). Grafo dirigido → IllegalArgumentException.	Um argumento inválido é uma IllegalArgumentException (no readme estava IllegalStateException; corrigimos no #385). A árvore de cobertura mínima só está definida para grafos não dirigidos.
8	Um teste de integração em com.example.navigation.	Reutiliza o NavFixture da USEI11, que é package-private, e prova a AC1: o plano funciona sobre o grafo real (original e de referência) e as partes coincidem com components().
9	O UnionFind também é testado com muitos elementos (200 000).	Garante que juntar tudo numa única cadeia funciona sem problemas de profundidade.

O exemplo do readme (A a G passam a ser os vértices 1 a 7) é usado nos testes das AC3. O resultado esperado é 11 m em 3 partes (8 m, 3 m e 0 m).

Código
1. shared-library/src/main/java/com/example/graph/UnionFind.java (stub)
java
package com.example.graph;

import java.util.Collection;

/**
 * Disjoint sets (Union-Find) over a fixed set of elements, with path compression and union by size (USEI14, D2).
 *
 * <p>Each element starts in a set of its own. {@link #union(Object, Object)} joins two sets and
 * {@link #find(Object)} gives the representative of the set of an element: two elements are in the same set when
 * they have the same representative. With both optimisations each operation is almost O(1)
 * (inverse Ackermann).</p>
 *
 * @param <V> type of the elements; they are used as map keys, so they need {@code equals} and {@code hashCode}
 */
public final class UnionFind<V> {

    /**
     * Creates one set for each element. Repeated elements are counted once.
     *
     * @param elements the elements of the structure
     */
    public UnionFind(Collection<V> elements) {
        throw new UnsupportedOperationException("Implemented in #382");
    }

    /**
     * The representative of the set of an element.
     *
     * @param element an element of the structure
     * @return the representative of its set
     * @throws IllegalArgumentException if the element is not in the structure
     */
    public V find(V element) {
        throw new UnsupportedOperationException("Implemented in #382");
    }

    /**
     * Joins the sets of two elements.
     *
     * @param a an element of the structure
     * @param b an element of the structure
     * @return true if they were in different sets and were joined; false if they were already together
     * @throws IllegalArgumentException if an element is not in the structure
     */
    public boolean union(V a, V b) {
        throw new UnsupportedOperationException("Implemented in #382");
    }

    /** Number of sets. */
    public int count() {
        throw new UnsupportedOperationException("Implemented in #382");
    }
}
2. shared-library/src/main/java/com/example/navigation/cable/CablePart.java
java
package com.example.navigation.cable;

import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;

import java.util.List;

/**
 * One connected part of the navigation graph with its cable (USEI14, AC3): a minimum spanning tree of the part.
 *
 * @param vertices the vertices of the part, ordered by id
 * @param segments the chosen segments of the part, in the order Kruskal took them (shortest first)
 */
public record CablePart(List<NavVertex> vertices, List<NavEdge> segments) {

    public CablePart {
        vertices = List.copyOf(vertices);
        segments = List.copyOf(segments);
    }

    /** Length of cable of the part, in metres: the sum of the lengths of its segments (0 for a lone vertex). */
    public double lengthM() {
        double total = 0;
        for (NavEdge segment : segments) {
            total += segment.distanceM();
        }
        return total;
    }
}
3. shared-library/src/main/java/com/example/navigation/cable/CablePlan.java
java
package com.example.navigation.cable;

import com.example.navigation.NavEdge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Cable plan of USEI14: a minimum spanning forest of the navigation graph, one tree per connected part.
 *
 * <p>Only the parts are stored; the number of parts, the chosen segments and the total length are worked out
 * from them, so they can never disagree with each other.</p>
 *
 * @param parts the connected parts, numbered like USEI11: most vertices first, then most connections,
 *              then the smallest vertex id
 */
public record CablePlan(List<CablePart> parts) {

    public CablePlan {
        parts = List.copyOf(parts);
    }

    /** Number of connected parts of the graph (AC3). */
    public int numberOfParts() {
        return parts.size();
    }

    /** Every chosen segment, part after part (AC4). */
    public List<NavEdge> segments() {
        List<NavEdge> all = new ArrayList<>();
        for (CablePart part : parts) {
            all.addAll(part.segments());
        }
        return Collections.unmodifiableList(all);
    }

    /** Total length of cable, in metres (AC4). */
    public double totalLengthM() {
        double total = 0;
        for (CablePart part : parts) {
            total += part.lengthM();
        }
        return total;
    }
}
4. shared-library/src/main/java/com/example/navigation/cable/CablePlanner.java (stub)
java
package com.example.navigation.cable;

import com.example.graph.Graph;
import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;

/**
 * Plans the cable trays of USEI14: the existing segments that keep every part of the navigation graph connected
 * with the least total length (minimum spanning forest, Kruskal with Union-Find).
 */
public final class CablePlanner {

    /** Message when there is no graph (D10). */
    public static final String NOT_LOADED = "Load the navigation graph first.";

    /** Message when the graph is directed: a spanning tree is only defined for an undirected graph. */
    static final String DIRECTED = "The cable plan needs an undirected graph.";

    private CablePlanner() {
    }

    /**
     * Minimum spanning forest of the graph (AC1 to AC3). The graph is not changed.
     *
     * @param graph the navigation graph of USEI11 (reference or original)
     * @return one minimum spanning tree per connected part
     * @throws IllegalArgumentException if the graph is null or directed
     */
    public static CablePlan plan(Graph<NavVertex, NavEdge> graph) {
        throw new UnsupportedOperationException("Implemented in #382");
    }
}
5. shared-library/src/test/java/com/example/graph/UnionFindTest.java
java
package com.example.graph;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** USEI14 (#381): the disjoint sets used by Kruskal (D2). */
class UnionFindTest {

    @Test
    @DisplayName("Given new elements, when created, then each element is a set of its own")
    void givenNewElements_whenCreated_thenEachElementIsItsOwnSet() {
        UnionFind<String> uf = new UnionFind<>(List.of("A", "B", "C"));

        assertEquals("A", uf.find("A"));
        assertEquals("B", uf.find("B"));
        assertEquals("C", uf.find("C"));
        assertEquals(3, uf.count());
    }

    @Test
    @DisplayName("Given two separate elements, when joined, then they are in the same set and the others are not")
    void givenTwoSeparateElements_whenUnion_thenSameSet() {
        UnionFind<String> uf = new UnionFind<>(List.of("A", "B", "C"));

        assertTrue(uf.union("A", "B"));

        assertEquals(uf.find("A"), uf.find("B"));
        assertNotEquals(uf.find("A"), uf.find("C"));
        assertEquals(2, uf.count());
    }

    @Test
    @DisplayName("Given elements already together, when joined again, then false and nothing changes")
    void givenElementsAlreadyTogether_whenUnion_thenFalseAndCountUnchanged() {
        UnionFind<String> uf = new UnionFind<>(List.of("A", "B", "C"));
        uf.union("A", "B");
        uf.union("B", "C");

        assertFalse(uf.union("A", "C"), "A and C are joined through B");
        assertFalse(uf.union("A", "A"));
        assertEquals(1, uf.count());
    }

    @Test
    @DisplayName("Given n elements, when each union joins two sets, then the count goes down by one each time")
    void givenNElements_whenUnionsSucceed_thenCountDecreasesByOne() {
        UnionFind<Integer> uf = new UnionFind<>(List.of(1, 2, 3, 4, 5));

        for (int i = 1; i < 5; i++) {
            assertTrue(uf.union(i, i + 1));
            assertEquals(5 - i, uf.count());
        }
    }

    @Test
    @DisplayName("Given no elements, when created, then there is no set")
    void givenNoElements_whenCreated_thenCountIsZero() {
        assertEquals(0, new UnionFind<String>(List.of()).count());
    }

    @Test
    @DisplayName("Given a repeated element, when created, then it is counted once")
    void givenRepeatedElements_whenCreated_thenEachIsCountedOnce() {
        assertEquals(2, new UnionFind<>(List.of("A", "A", "B")).count());
    }

    @Test
    @DisplayName("Given an element not in the structure, when find or union, then it is refused")
    void givenUnknownElement_whenFindOrUnion_thenIllegalArgument() {
        UnionFind<String> uf = new UnionFind<>(List.of("A"));

        assertThrows(IllegalArgumentException.class, () -> uf.find("Z"));
        assertThrows(IllegalArgumentException.class, () -> uf.union("A", "Z"));
    }

    @Test
    @DisplayName("Given 200 000 elements, when all joined in a chain, then they are one set with one representative")
    void givenManyElements_whenAllJoinedInAChain_thenOneSet() {
        int n = 200_000;
        List<Integer> elements = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            elements.add(i);
        }
        UnionFind<Integer> uf = new UnionFind<>(elements);

        for (int i = 0; i < n - 1; i++) {
            uf.union(i, i + 1);
        }

        assertEquals(1, uf.count());
        Integer root = uf.find(0);
        assertEquals(root, uf.find(n / 2));
        assertEquals(root, uf.find(n - 1));
    }
}
6. shared-library/src/test/java/com/example/navigation/cable/CablePlannerTest.java
java
package com.example.navigation.cable;

import com.example.graph.Graph;
import com.example.graph.map.MapGraph;
import com.example.navigation.EdgeKind;
import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * USEI14 (#381): AC2, AC3 and the edge cases, on small graphs built by hand.
 *
 * <p>The example of the readme (lengths in metres), with A..G as the vertices 1..7:</p>
 * <pre>
 * Part 1:  1 -1- 3,  2 -2- 3,  1 -4- 2,  2 -5- 4,  3 -8- 4
 * Part 2:  5 -3- 6
 * Part 3:  7 (alone)
 * </pre>
 * <p>Kruskal takes 1-3, 2-3, 5-6 and 2-4 and leaves out 1-2 and 3-4 (each would close a cycle):
 * 11 m in 3 parts (8 m, 3 m and 0 m).</p>
 */
class CablePlannerTest {

    private static final double DELTA = 1e-9;

    // ---------------------------------------------------------------- helpers

    private static NavVertex v(int id) {
        return NavVertex.of(id, 0);
    }

    private static NavEdge seg(int edgeId, int a, int b, double lengthM) {
        return new NavEdge(edgeId, Math.min(a, b), Math.max(a, b), lengthM, EdgeKind.INSIDE_SPACE, List.of("S1"));
    }

    private static Graph<NavVertex, NavEdge> graph(List<Integer> vertices, List<NavEdge> segments) {
        Graph<NavVertex, NavEdge> g = new MapGraph<>(false);
        for (int id : vertices) {
            g.addVertex(v(id));
        }
        for (NavEdge s : segments) {
            g.addEdge(v(s.vertexA()), v(s.vertexB()), s);
        }
        return g;
    }

    private static Graph<NavVertex, NavEdge> readmeExample() {
        return graph(List.of(1, 2, 3, 4, 5, 6, 7), List.of(
                seg(10, 1, 3, 1.0), seg(11, 2, 3, 2.0), seg(12, 1, 2, 4.0),
                seg(13, 2, 4, 5.0), seg(14, 3, 4, 8.0), seg(15, 5, 6, 3.0)));
    }

    /** 4 x 4 grid: vertex r*4 + c + 1, with horizontal and vertical segments of different lengths. */
    private static Graph<NavVertex, NavEdge> grid() {
        List<Integer> vertices = new ArrayList<>();
        List<NavEdge> segments = new ArrayList<>();
        int id = 1;
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                int vertex = r * 4 + c + 1;
                vertices.add(vertex);
                if (c < 3) {
                    segments.add(seg(id++, vertex, vertex + 1, 1 + (r * 7 + c * 3) % 5));
                }
                if (r < 3) {
                    segments.add(seg(id++, vertex, vertex + 4, 1 + (r * 5 + c * 11) % 7));
                }
            }
        }
        return graph(vertices, segments);
    }

    private static List<Integer> edgeIds(List<NavEdge> segments) {
        return segments.stream().map(NavEdge::edgeId).toList();
    }

    private static List<Integer> vertexIds(List<NavVertex> vertices) {
        return vertices.stream().map(NavVertex::id).toList();
    }

    /** True when the segments of the part reach every vertex of the part (breadth-first over the segments only). */
    private static boolean joinsEveryVertex(CablePart part) {
        if (part.vertices().isEmpty()) {
            return true;
        }
        Map<Integer, List<Integer>> adjacent = new HashMap<>();
        for (NavEdge s : part.segments()) {
            adjacent.computeIfAbsent(s.vertexA(), k -> new ArrayList<>()).add(s.vertexB());
            adjacent.computeIfAbsent(s.vertexB(), k -> new ArrayList<>()).add(s.vertexA());
        }
        int start = part.vertices().get(0).id();
        Set<Integer> seen = new HashSet<>(List.of(start));
        Deque<Integer> queue = new ArrayDeque<>(List.of(start));
        while (!queue.isEmpty()) {
            for (int next : adjacent.getOrDefault(queue.poll(), List.of())) {
                if (seen.add(next)) {
                    queue.add(next);
                }
            }
        }
        return seen.equals(new HashSet<>(vertexIds(part.vertices())));
    }

    /** Smallest total length that keeps every part of vertices 1..n joined, trying every subset of segments. */
    private static double bruteForceMinimum(int n, List<NavEdge> segments) {
        int m = segments.size();
        int needed = n - parts(n, segments, (1 << m) - 1);
        double best = Double.POSITIVE_INFINITY;
        for (int mask = 0; mask < (1 << m); mask++) {
            // "needed" segments that leave as many parts as the whole graph: a forest that joins every part
            if (Integer.bitCount(mask) == needed && parts(n, segments, mask) == n - needed) {
                double total = 0;
                for (int i = 0; i < m; i++) {
                    if ((mask & (1 << i)) != 0) {
                        total += segments.get(i).distanceM();
                    }
                }
                best = Math.min(best, total);
            }
        }
        return best;
    }

    /** Number of parts of the vertices 1..n joined only by the segments in mask (simple array, no UnionFind). */
    private static int parts(int n, List<NavEdge> segments, int mask) {
        int[] root = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            root[i] = i;
        }
        int parts = n;
        for (int i = 0; i < segments.size(); i++) {
            if ((mask & (1 << i)) != 0) {
                int ra = top(root, segments.get(i).vertexA());
                int rb = top(root, segments.get(i).vertexB());
                if (ra != rb) {
                    root[ra] = rb;
                    parts--;
                }
            }
        }
        return parts;
    }

    private static int top(int[] root, int x) {
        while (root[x] != x) {
            x = root[x];
        }
        return x;
    }

    // ---------------------------------------------------------------- AC2: one component

    @Test
    @DisplayName("AC2 Given one component, when planned, then the shortest segments that join it are chosen")
    void givenOneComponent_whenPlanned_thenMinimumLength() {
        Graph<NavVertex, NavEdge> g = graph(List.of(1, 2, 3, 4), List.of(
                seg(10, 1, 3, 1.0), seg(11, 2, 3, 2.0), seg(12, 1, 2, 4.0),
                seg(13, 2, 4, 5.0), seg(14, 3, 4, 8.0)));

        CablePlan plan = CablePlanner.plan(g);

        assertEquals(1, plan.numberOfParts());
        assertEquals(List.of(10, 11, 13), edgeIds(plan.segments()), "shortest first; 1-2 and 3-4 close cycles");
        assertEquals(8.0, plan.totalLengthM(), DELTA);
    }

    @Test
    @DisplayName("AC2 Given a connected grid, when planned, then V - 1 segments with no cycle join every vertex")
    void givenConnectedGrid_whenPlanned_thenSpanningTree() {
        CablePlan plan = CablePlanner.plan(grid());

        assertEquals(1, plan.numberOfParts());
        CablePart part = plan.parts().get(0);
        assertEquals(16, part.vertices().size());
        assertEquals(15, part.segments().size(), "a tree has V - 1 edges");
        assertTrue(joinsEveryVertex(part), "V - 1 edges that join V vertices have no cycle");
    }

    @Test
    @DisplayName("AC2 Given small random graphs, when planned, then the total length is the smallest possible (brute force)")
    void givenSmallRandomGraphs_whenPlanned_thenTotalEqualsBruteForceMinimum() {
        Random random = new Random(14);
        List<Integer> vertices = List.of(1, 2, 3, 4, 5, 6);
        for (int round = 0; round < 40; round++) {
            List<NavEdge> segments = new ArrayList<>();
            int id = 1;
            for (int a = 1; a <= 6; a++) {
                for (int b = a + 1; b <= 6; b++) {
                    if (random.nextBoolean()) {
                        segments.add(seg(id++, a, b, 1 + random.nextInt(5))); // small lengths: many ties
                    }
                }
            }

            CablePlan plan = CablePlanner.plan(graph(vertices, segments));

            assertEquals(bruteForceMinimum(6, segments), plan.totalLengthM(), DELTA, "round " + round);
            assertEquals(6 - plan.numberOfParts(), plan.segments().size(), "round " + round);
        }
    }

    // ---------------------------------------------------------------- AC3: several components

    @Test
    @DisplayName("AC3 Given several components, when planned, then one minimum tree per part, largest part first")
    void givenSeveralComponents_whenPlanned_thenOneTreePerPart() {
        CablePlan plan = CablePlanner.plan(readmeExample());

        assertEquals(3, plan.numberOfParts());
        CablePart first = plan.parts().get(0);
        CablePart second = plan.parts().get(1);
        CablePart third = plan.parts().get(2);

        assertEquals(List.of(1, 2, 3, 4), vertexIds(first.vertices()));
        assertEquals(List.of(10, 11, 13), edgeIds(first.segments()));
        assertEquals(8.0, first.lengthM(), DELTA);

        assertEquals(List.of(5, 6), vertexIds(second.vertices()));
        assertEquals(List.of(15), edgeIds(second.segments()));
        assertEquals(3.0, second.lengthM(), DELTA);

        assertEquals(List.of(7), vertexIds(third.vertices()));
        assertTrue(third.segments().isEmpty());
        assertEquals(0.0, third.lengthM(), DELTA);

        assertEquals(11.0, plan.totalLengthM(), DELTA);
    }

    @Test
    @DisplayName("AC3 Given several components, when planned, then chosen segments = vertices - parts (D3)")
    void givenSeveralComponents_whenPlanned_thenSegmentsAreVerticesMinusParts() {
        CablePlan plan = CablePlanner.plan(readmeExample());

        assertEquals(7 - 3, plan.segments().size());
        for (CablePart part : plan.parts()) {
            assertTrue(joinsEveryVertex(part));
        }
    }

    @Test
    @DisplayName("AC3 Given two parts with the same vertices, when planned, then numbered like USEI11 (more connections first)")
    void givenPartsOfSameSize_whenPlanned_thenNumberedLikeUsei11() {
        // {1, 2, 3}: a path (2 connections); {4, 5, 6}: a triangle (3 connections)
        Graph<NavVertex, NavEdge> g = graph(List.of(1, 2, 3, 4, 5, 6), List.of(
                seg(1, 1, 2, 1.0), seg(2, 2, 3, 1.0),
                seg(3, 4, 5, 2.0), seg(4, 5, 6, 2.0), seg(5, 4, 6, 2.0)));

        CablePlan plan = CablePlanner.plan(g);

        assertEquals(List.of(4, 5, 6), vertexIds(plan.parts().get(0).vertices()));
        assertEquals(List.of(1, 2, 3), vertexIds(plan.parts().get(1).vertices()));
    }

    // ---------------------------------------------------------------- edge cases

    @Test
    @DisplayName("Given a single vertex, when planned, then one part with no cable (A4)")
    void givenSingleVertex_whenPlanned_thenOnePartWithNoCable() {
        CablePlan plan = CablePlanner.plan(graph(List.of(9), List.of()));

        assertEquals(1, plan.numberOfParts());
        assertEquals(List.of(9), vertexIds(plan.parts().get(0).vertices()));
        assertTrue(plan.segments().isEmpty());
        assertEquals(0.0, plan.totalLengthM(), DELTA);
    }

    @Test
    @DisplayName("Given an empty graph, when planned, then no part, no segment and 0 m")
    void givenEmptyGraph_whenPlanned_thenEmptyPlan() {
        CablePlan plan = CablePlanner.plan(new MapGraph<>(false));

        assertEquals(0, plan.numberOfParts());
        assertTrue(plan.segments().isEmpty());
        assertEquals(0.0, plan.totalLengthM(), DELTA);
    }

    @Test
    @DisplayName("Given segments of equal length, when planned in any order, then always the same choice (D4)")
    void givenEqualLengths_whenPlanned_thenAlwaysSameChoice() {
        List<NavEdge> segments = List.of(
                seg(1, 1, 2, 1.0), seg(2, 2, 3, 1.0), seg(3, 3, 4, 1.0), seg(4, 1, 4, 1.0), seg(5, 1, 3, 1.0));
        List<NavEdge> reversed = new ArrayList<>(segments);
        Collections.reverse(reversed);

        CablePlan forward = CablePlanner.plan(graph(List.of(1, 2, 3, 4), segments));
        CablePlan backward = CablePlanner.plan(graph(List.of(4, 3, 2, 1), reversed));

        // order by (vertexA, vertexB): 1-2, 1-3, 1-4, 2-3, 3-4 -> the first three join all four vertices
        assertEquals(List.of(1, 5, 4), edgeIds(forward.segments()));
        assertEquals(edgeIds(forward.segments()), edgeIds(backward.segments()));
        assertEquals(3.0, forward.totalLengthM(), DELTA);
    }

    @Test
    @DisplayName("Given the lesson graph keeps each segment in both directions, when planned, then it is counted once")
    void givenSegmentStoredInBothDirections_whenPlanned_thenCountedOnce() {
        Graph<NavVertex, NavEdge> g = graph(List.of(1, 2), List.of(seg(1, 1, 2, 2.5)));
        assertEquals(2, g.numEdges(), "the undirected MapGraph keeps one edge in each direction");

        CablePlan plan = CablePlanner.plan(g);

        assertEquals(List.of(1), edgeIds(plan.segments()));
        assertEquals(2.5, plan.totalLengthM(), DELTA);
    }

    @Test
    @DisplayName("Given no graph, when planned, then 'Load the navigation graph first.' (D10)")
    void givenNoGraph_whenPlanned_thenRefused() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> CablePlanner.plan(null));

        assertEquals(CablePlanner.NOT_LOADED, e.getMessage());
    }

    @Test
    @DisplayName("Given a directed graph, when planned, then refused (a spanning tree needs an undirected graph)")
    void givenDirectedGraph_whenPlanned_thenRefused() {
        Graph<NavVertex, NavEdge> g = new MapGraph<>(true);
        g.addVertex(v(1));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> CablePlanner.plan(g));

        assertEquals(CablePlanner.DIRECTED, e.getMessage());
    }

    @Test
    @DisplayName("Given a graph, when planned, then the graph is not changed (D5)")
    void givenGraph_whenPlanned_thenGraphIsNotChanged() {
        Graph<NavVertex, NavEdge> g = readmeExample();
        Graph<NavVertex, NavEdge> before = g.clone();

        CablePlanner.plan(g);

        assertEquals(before, g);
        assertEquals(before.numEdges(), g.numEdges());
    }
}
7. shared-library/src/test/java/com/example/navigation/CablePlanOnNavigationGraphTest.java
java
package com.example.navigation;

import com.example.navigation.cable.CablePlan;
import com.example.navigation.cable.CablePlanner;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * USEI14 (#381), AC1: the cable plan on the navigation graph built by USEI11, using the small mall of
 * {@link NavFixture} (this test is in this package because the fixture is package-private).
 *
 * <p>Part 1 is the path V1-V2-V3-V4-V5-V6 (lengths 2, 3, 1.5, 4, 5), part 2 is V7-V8 (1) and part 3 is V9.</p>
 */
class CablePlanOnNavigationGraphTest {

    private static final double DELTA = 1e-9;

    @Test
    @DisplayName("AC1 AC3 Given the original graph of USEI11, when planned, then one tree per part, numbered like USEI11")
    void givenOriginalGraph_whenPlanned_thenOneTreePerPartLikeUsei11() throws Exception {
        NavigationGraph nav = NavFixture.mall().graph();

        CablePlan plan = CablePlanner.plan(nav.originalGraph());

        assertEquals(nav.components().size(), plan.numberOfParts());
        for (int i = 0; i < plan.numberOfParts(); i++) {
            assertEquals(nav.components().get(i).vertices(), plan.parts().get(i).vertices().size(),
                    "part " + (i + 1));
        }
        assertEquals(List.of(3, 1, 2, 5, 6),
                plan.parts().get(0).segments().stream().map(NavEdge::edgeId).toList(),
                "shortest first: 3-4 (1.5), 1-2 (2), 2-3 (3), 4-5 (4), 5-6 (5)");
        assertEquals(15.5, plan.parts().get(0).lengthM(), DELTA);
        assertEquals(1.0, plan.parts().get(1).lengthM(), DELTA);
        assertEquals(0.0, plan.parts().get(2).lengthM(), DELTA);
        assertEquals(16.5, plan.totalLengthM(), DELTA);
    }

    @Test
    @DisplayName("AC1 Given the reference graph of USEI11, when planned, then one part")
    void givenReferenceGraph_whenPlanned_thenOnePart() throws Exception {
        NavigationGraph nav = NavFixture.mall().graph();

        CablePlan plan = CablePlanner.plan(nav.referenceGraph());

        assertEquals(1, plan.numberOfParts());
        assertEquals(nav.referenceGraph().numVertices() - 1, plan.segments().size());
        assertEquals(15.5, plan.totalLengthM(), DELTA);
    }
}
Resumo dos testes
Classe	Testes	Estado depois deste commit
UnionFindTest	8	falham (stub)
CablePlannerTest	13	falham (stub)
CablePlanOnNavigationGraphTest	2	falham (stub)

São 23 testes, que devem passar todos depois da #382.

⚠️ Antes de fazer commit

Depois deste commit há testes a falhar. A vossa DoD diz "no failing tests in main", e há um workflow em .github/workflows que provavelmente corre o mvn verify. Por isso, faz o commit da #381 localmente e só faz push depois da #382, os dois no mesmo push. Assim ficam no histórico os dois passos do TDD (vermelho e depois verde) e o main nunca fica com testes a falhar.

Mensagem de commit (no formato [USEI14] … refs #N):

[USEI14] Write the unit tests first (one component, several components, a single vertex, equal lengths) refs #381

Revê à vontade. Se tiveres perguntas ou outra proposta, analiso-a. Quando estiveres satisfeito, dá-me autorização e eu crio estes 7 ficheiros no repositório.

ok ha umas coisas q quero q mudes antes de avançarmos. na decisao 4 dizes q o NavEdge garante q o vertexA é menor q o vertexB mas fui ver e nao garante, quem faz isso é o mergeSegments do NavigationGraph por isso corrige isso e qnd fizeres a 382 poe o comparador a usar o menor e o maior dos dois vertices pra nao dependermos disso. Tambm vi que tiraste o teste do segmento paralelo mais curto q tava no readme, acho q é pq a USEI11 ja junta os repetidos e deita fora os q tem comprimentos diferentes mas confirma e explica isso no readme porque a A3 assim ja n faz sentido. Quero que coloques sempre um comentario por cima dos helper um pequeno. e antes de continuar quero perceber melhor umas coisas que fizeste, explica me de forma simples pq é melhor usar o NavEdge do q criar o CableSegment, pq o CablePlan n guarda o total e calcula sempre e pra q serve o teste de força bruta e pq a seed fixa é importante. faz me tb uma lista do q vai ter de mudar no readme. mostra so o q mudaste e ainda n mexas no repositorio

Tens razão no ponto da D4. Fui confirmar ao código: o record NavEdge só copia a lista spaceIds no construtor e não valida a ordem dos vértices. A frase "always the smaller id" está apenas no Javadoc. Quem garante a ordem é o mergeSegments, que faz Math.min/Math.max. Um NavEdge criado noutro sítio, por exemplo num teste, pode ter vertexA > vertexB.

O que mudou
1. Decisão 4, corrigida
#	Decisão	Porquê
4	Desempate em comprimentos iguais: menor dos dois ids de vértice, depois o maior (Math.min/Math.max de vertexA e vertexB).	O NavEdge não garante vertexA < vertexB. Isso só é feito pelo NavigationGraph.mergeSegments. Calcular o mínimo e o máximo no comparador torna a ordem independente de quem criou o NavEdge. Como a USEI11 junta os registos repetidos, o par {menor, maior} é único no grafo e a ordem é total e determinista.
2. Confirmação da A3 (o teste do segmento paralelo mais curto)

Confirmado, por duas razões:

USEI11: o mergeSegments agrupa os registos do mesmo par de vértices, em qualquer sentido. Se tiverem o mesmo comprimento (tolerância de 1e-6), passam a ser um só NavEdge. Se os comprimentos forem diferentes, todos os registos desse segmento são descartados e reportados como INVALID_RECORD, de acordo com a resposta do professor no fórum.
Classes das aulas: o MapGraph.addEdge devolve false se já existir uma aresta entre os dois vértices. Nem à mão se consegue pôr dois segmentos paralelos no grafo.

Por isso nunca chegam segmentos paralelos à USEI14, e o teste parallelSegmentsUseTheShortest não tem um caso possível para testar. Fica explicado na A3 do readme (lista mais abaixo).

3. CablePlannerTest: helpers comentados e um teste novo

Os helpers que já tinham Javadoc (grid, joinsEveryVertex, bruteForceMinimum, parts) mantêm-se iguais. Estes são os que mudaram:

java
    // ---------------------------------------------------------------- helpers

    /** Vertex with the given id, on level 0. */
    private static NavVertex v(int id) {
        return NavVertex.of(id, 0);
    }

    /** Segment with its ends in the order USEI11 gives them (smaller id first), inside space S1. */
    private static NavEdge seg(int edgeId, int a, int b, double lengthM) {
        return new NavEdge(edgeId, Math.min(a, b), Math.max(a, b), lengthM, EdgeKind.INSIDE_SPACE, List.of("S1"));
    }

    /** Segment with its ends exactly as given, even the larger id first (NavEdge does not check the order). */
    private static NavEdge segAsGiven(int edgeId, int a, int b, double lengthM) {
        return new NavEdge(edgeId, a, b, lengthM, EdgeKind.INSIDE_SPACE, List.of("S1"));
    }

    /** Undirected lesson graph (MapGraph) with the given vertices and segments. */
    private static Graph<NavVertex, NavEdge> graph(List<Integer> vertices, List<NavEdge> segments) {
        Graph<NavVertex, NavEdge> g = new MapGraph<>(false);
        for (int id : vertices) {
            g.addVertex(v(id));
        }
        for (NavEdge s : segments) {
            g.addEdge(v(s.vertexA()), v(s.vertexB()), s);
        }
        return g;
    }

    /** The example of the readme (see the class comment): 3 parts, 11 m. */
    private static Graph<NavVertex, NavEdge> readmeExample() {
        return graph(List.of(1, 2, 3, 4, 5, 6, 7), List.of(
                seg(10, 1, 3, 1.0), seg(11, 2, 3, 2.0), seg(12, 1, 2, 4.0),
                seg(13, 2, 4, 5.0), seg(14, 3, 4, 8.0), seg(15, 5, 6, 3.0)));
    }

    /** The edge ids of the segments, in their order. */
    private static List<Integer> edgeIds(List<NavEdge> segments) {
        return segments.stream().map(NavEdge::edgeId).toList();
    }

    /** The ids of the vertices, in their order. */
    private static List<Integer> vertexIds(List<NavVertex> vertices) {
        return vertices.stream().map(NavVertex::id).toList();
    }
java
    /** Representative of x in the array of parents (no path compression: the test graphs are tiny). */
    private static int top(int[] root, int x) {
        while (root[x] != x) {
            x = root[x];
        }
        return x;
    }

Este teste novo vai logo a seguir ao givenEqualLengths_whenPlanned_thenAlwaysSameChoice:

java
    @Test
    @DisplayName("D4 Given a segment with its larger id first, when tied, then ordered by the smaller and larger id")
    void givenSegmentWithLargerIdFirst_whenTied_thenOrderedBySmallerAndLargerId() {
        // all 1 m; segment 1 is written 2-1. By (smaller, larger): 1-2 (id 1), 1-3 (id 2), 2-3 (id 3).
        // If the order trusted vertexA, 2-1 would come after 1-3 and the choice would be ids 2 and 1.
        Graph<NavVertex, NavEdge> g = graph(List.of(1, 2, 3), List.of(
                segAsGiven(1, 2, 1, 1.0), seg(2, 1, 3, 1.0), seg(3, 2, 3, 1.0)));

        CablePlan plan = CablePlanner.plan(g);

        assertEquals(List.of(1, 2), edgeIds(plan.segments()));
    }

Com este teste, o CablePlannerTest passa a ter 14 testes e o total da #381 passa a ser 24. O resto do código da #381 fica igual, incluindo a mensagem de commit.

As tuas perguntas, de forma simples

Porque é que é melhor usar o NavEdge do que criar um CableSegment?
Um cabo é posto sobre um segmento que já existe, e esse segmento já é um NavEdge, com id, os dois vértices, comprimento e espaços. Um CableSegment seria uma cópia com os mesmos campos. Isso obrigava a ter código para converter de um para o outro, testes para essa conversão, e a lembrar de atualizar as duas classes se a USEI11 acrescentasse um campo. Com o NavEdge, a UI e o CSV imprimem diretamente o segmento original. O preço é o plano depender do NavEdge, mas isso é natural: é por isso que o plano fica em navigation.cable.

Porque é que o CablePlan não guarda o total e o calcula sempre?
Assim só há uma fonte de verdade: as partes. Se o total fosse guardado, podia criar-se um CablePlan cujas partes somam 11 m mas com o total a dizer 12 m. Seria preciso validar isso no construtor e testar essa validação. Calculado, o total nunca pode estar errado. É como no Excel: uma célula com =SOMA(...) em vez de um número escrito à mão. O custo é uma passagem pelas partes, desprezável.

Para que serve o teste de força bruta?
Os exemplos feitos à mão só testam os casos em que pensámos. O teste de força bruta gera grafos pequenos e, para cada um, experimenta todas as combinações possíveis de arestas para encontrar o verdadeiro mínimo, sem usar o Kruskal. Depois compara esse mínimo com o total do Kruskal. Se o Kruskal alguma vez escolher mal, por exemplo por um erro na ordenação ou no Union-Find, o total sai maior e o teste falha. Só funciona em grafos pequenos (até 2¹⁵ ≈ 32 mil combinações por grafo). Usa uma união própria, muito simples, para não depender do código que está a ser testado.

Porque é que a seed fixa é importante?
new Random(14) gera sempre os mesmos 40 grafos "aleatórios", em todas as execuções e em todos os computadores. Se um teste falhar, volta a falhar da mesma forma, e a mensagem "round N" diz qual foi o grafo, por isso dá para investigar. Sem seed, cada execução gera grafos diferentes: um erro pode aparecer só de vez em quando (um teste flaky), e nem tu, nem o Gonçalo no QA, nem o professor conseguiriam reproduzi-lo.

Lista do que vai mudar no readme (no #385)
Module/Component, Implementation e Related Modules: o UnionFind passa para com.example.graph, e o CablePlanner, CablePlan, CablePart e CablePlanCsvWriter para com.example.navigation.cable. O CableSegment é removido. A UI passa a ser a opção 2 do PlanningConsoleUI.
DoR: marcar como feitos a dependência da USEI11, os datasets no repositório e o número da opção.
A1: confirmado. O NavigationGraph dá referenceGraph() (uma parte) e originalGraph() (todas as partes).
A3: reescrever. A USEI11 já junta os registos repetidos e descarta os que têm comprimentos diferentes (fórum), e o MapGraph recusa uma segunda aresta entre os mesmos vértices. Por isso não chegam segmentos paralelos à USEI14, e o teste parallelSegmentsUseTheShortest foi retirado.
D4: desempate pelo menor e depois pelo maior id dos dois vértices, sem depender da ordem dentro do NavEdge.
D5: tipos confirmados (Graph<NavVertex, NavEdge>). Nota de que o MapGraph não dirigido guarda cada segmento nos dois sentidos e de que o planner o conta uma vez.
D6: CablePlan(parts) e CablePart(vertices, segments), com número de partes, segmentos e comprimentos calculados. Partes numeradas como na USEI11.
D8: opção 2 do menu. A flag segue o padrão da equipa (ligada por defeito).
D10: IllegalArgumentException para grafo null e para grafo dirigido. O caso "não carregado" é tratado na UI (Optional vazio).
Skeletons: substituir pelas assinaturas reais.
Testes automáticos: nomes reais e contagens, com a nova classe CablePlanOnNavigationGraphTest e o teste de força bruta.
Complexidade: a linha "keep the shortest per pair" passa a "count each segment once (both directions)", O(E).
Edge Cases: tirar o caso "two records between the same vertices → the shortest".
No fim: Status, diagrama de sequência, tabela do estudo empírico (#384), Generative AI Use, e as horas (Estimate e Spent).

Ainda não toquei no repositório. Quando estiveres satisfeito com a #381, dá-me autorização e eu crio os ficheiros.

porque usaste esse algoritmo e n outro, aquelas otimizaçoes do union find servem para que e o q acontecia sem elas, pra q é aquele teste com 200 mil, pq as funçoes vazias dao erro em vez de devolver nada, pq as partes tem de ficar pela mesma ordem q na us11, pq nao deixamos o grafo dirigido e pq aquele teste ficou noutra pasta. explica simples com exemplos pequenos. ainda n mexas no repo

Ainda não mexi no repositório. Vou por pontos, com exemplos pequenos.

1. Porque o Kruskal e não outro algoritmo

Há três candidatos óbvios:

Algoritmo	Como funciona	Problema aqui
Força bruta	Experimenta todas as combinações de arestas	Com 141 mil arestas, 2¹⁴¹⁰⁰⁰ combinações. Impossível.
Prim	Começa num vértice e vai juntando a aresta mais curta que sai da árvore	Só cresce dentro da parte onde começou. Num grafo com 3 partes, para no fim da primeira e é preciso recomeçá-lo à mão noutro vértice, duas vezes.
Kruskal	Ordena todas as arestas da mais curta para a mais longa e aceita cada uma que não feche um ciclo	Nenhum para este caso.

Exemplo (o do readme): 1-3 (1), 2-3 (2), 5-6 (3), 1-2 (4), 2-4 (5), 3-4 (8), e o vértice 7 sozinho.

O Kruskal percorre a lista uma vez:

1-3 ✔ e 2-3 ✔
5-6 ✔ (está noutra parte, mas não interessa)
1-2 ✘ (1 e 2 já estão ligados através do 3)
2-4 ✔
3-4 ✘

O resultado são 3 árvores numa só passagem (AC3). O Prim, começando no 1, fazia só a parte {1, 2, 3, 4}, e era preciso relançá-lo no 5 e depois no 7.

Para ser honesto: o Prim com recomeço também funcionava, e os dois têm complexidade parecida (O(E log V)). O Kruskal ganha por fazer a floresta sem casos especiais e por, com a ordenação fixa (D4), dar sempre o mesmo resultado, sem depender do vértice por onde se começa.

2. Para que servem as otimizações do Union-Find e o que acontecia sem elas

O Union-Find guarda cada conjunto como uma árvore. Cada elemento aponta para um "pai", e a raiz representa o conjunto. O find(x) sobe de pai em pai até à raiz. Quanto mais alta a árvore, mais lento o find.

Sem otimizações, com 4 elementos e union(1,2), union(2,3), union(3,4) (pendurando sempre o primeiro debaixo do segundo):

1 → 2 → 3 → 4      (uma fila)

O find(1) dá 3 passos. Com os 40 mil vértices do dataset Large, a fila pode ter 40 mil elementos, e cada um dos ~141 mil find pode dar 40 mil passos. Isso são milhares de milhões de operações.

Union by size: pendura-se sempre o conjunto mais pequeno debaixo do maior.

union(1,2): 1 → 2        union(3,2): 3 → 2  (o {3} é mais pequeno)
     2
    / \
   1   3                 altura 1, não uma fila

Um elemento só desce um nível quando o seu conjunto pelo menos duplica. Por isso a altura nunca passa de log₂(n): cerca de 16 para 40 mil vértices, em vez de 40 mil.

Path compression: quando o find(x) sobe até à raiz, liga todos os elementos do caminho diretamente à raiz.

antes de find(1): 1 → 3 → 2        depois: 1 → 2, 3 → 2

O próximo find(1) dá 1 passo.

Com as duas otimizações, cada operação custa, na prática, no máximo uns 4 passos (a "inversa de Ackermann"). Por isso o custo total do Kruskal fica dominado pela ordenação: O(E log E).

3. Para que serve o teste com 200 mil

É um teste de escala. Junta 0-1, 1-2, 2-3… até 199 999, que é exatamente o caso que forma a fila do ponto 2.

Com union by size, o resultado é uma árvore baixa e o teste passa num instante.
Sem union by size e com um find recursivo, a fila teria 200 mil níveis. A recursão rebentava com um StackOverflowError, ou o teste ficava visivelmente lento.

Serve de proteção: se alguém, um dia, "simplificar" o UnionFind e tirar as otimizações, este teste avisa. O dataset Large tem 40 mil vértices, por isso 200 mil dá uma margem confortável.

4. Porque é que as funções vazias dão erro em vez de não devolverem nada

Se os stubs devolvessem null ou 0, alguns testes passavam por acaso. Por exemplo:

count() a devolver 0 → o teste "Given no elements, then count is zero" ficava verde sem haver código nenhum.

Um verde falso engana: parece que funciona e não funciona.

Com throw new UnsupportedOperationException("Implemented in #382"):

todos os testes falham, com uma mensagem clara a dizer porquê (a fase vermelha honesta do TDD);
se alguém se esquecer de implementar, a aplicação para com essa mensagem, em vez de mostrar em silêncio um plano errado de "0 m de cabo".
5. Porque é que as partes têm de ficar pela mesma ordem que na USEI11

Porque o utilizador vê as duas opções seguidas. Na opção 1 (USEI11) aparece:

Part 1: 790 vertices
Part 2:  22 vertices
Part 3:   3 vertices

Se, na opção 2 (USEI14), a "Part 2" fosse a de 3 vértices, o System Planner (e o Gonçalo no QA) iam pensar que "a Part 2 tem 22 vértices mas só 2 segmentos?" e julgar que está errado. Com a mesma ordem, "Part N" significa sempre a mesma coisa nas duas opções. O teste TC-02 do readme compara isso diretamente. Além disso, uma ordem fixa torna o resultado repetível.

6. Porque é que não aceitamos um grafo dirigido

Um cabo liga os dois pontos nos dois sentidos, e a árvore de cobertura mínima só está definida para grafos não dirigidos. Num grafo dirigido:

A → B (1),  B → C (1),  sem caminho de C para A

"Estar ligado" passa a ser ambíguo: A chega a C, mas C não chega a A. O problema equivalente num grafo dirigido é outro (a arborescência mínima, com o algoritmo de Edmonds), e o Kruskal daria um resultado sem sentido.

Há ainda outro motivo: o código conta cada segmento uma vez porque, no grafo não dirigido, ele aparece duas vezes. Num grafo dirigido isso deixava de ser verdade.

O grafo da USEI11 é sempre não dirigido (new MapGraph<>(false)), por isso receber um grafo dirigido só pode ser um erro de programação. É melhor falhar logo com uma mensagem clara do que devolver um plano errado sem ninguém dar conta.

7. Porque é que aquele teste ficou noutra pasta

O teste usa o NavFixture, o mini centro comercial da USEI11. O NavFixture é package-private (final class NavFixture, sem public), por isso o Java só deixa usá-lo a classes do mesmo package, com.example.navigation. Um teste em com.example.navigation.cable não o "vê".

Havia três opções:

Opção	Problema
Tornar o NavFixture público	Mexe num ficheiro da USEI11, que é do João, só por causa de um teste nosso
Copiar o NavFixture	Fica com o código duplicado, e se o João mudar o mini centro comercial, a cópia fica desatualizada
Pôr o teste no mesmo package	Nenhum. Continua a testar o CablePlanner, só vive ao lado do fixture

Há também uma diferença de propósito:

o CablePlannerTest é um teste unitário: grafos feitos à mão, só o algoritmo;
o CablePlanOnNavigationGraphTest é um teste de integração: o grafo real da USEI11 mais a USEI14, que é o que prova a AC1.

Ficarem separados também deixa isso claro.

Se quiseres alterar alguma destas decisões, diz-me e eu ajusto. Quando estiveres satisfeito, dá-me autorização e eu crio os ficheiros da #381.

Sim ja podes aleterar o repo. depois diz me os testes que tenho que fazer

Vou criar os 7 ficheiros da #381 na tua pasta. Antes, confirmo o tipo de fim de linha que os ficheiros do repositório usam, para ficarem iguais aos outros.

Os 7 ficheiros estão criados. Antes de te passar os testes, faço uma verificação rápida de compilação das classes novas, num diretório temporário fora do repositório.

A #381 está no repositório. Criei 7 ficheiros novos e não alterei nenhum dos que já existiam:

JavaApp/shared-library/src/main/java/com/example/graph/UnionFind.java                    (stub)
JavaApp/shared-library/src/main/java/com/example/navigation/cable/CablePart.java
JavaApp/shared-library/src/main/java/com/example/navigation/cable/CablePlan.java
JavaApp/shared-library/src/main/java/com/example/navigation/cable/CablePlanner.java      (stub)
JavaApp/shared-library/src/test/java/com/example/graph/UnionFindTest.java                (8 testes)
JavaApp/shared-library/src/test/java/com/example/navigation/cable/CablePlannerTest.java  (14 testes)
JavaApp/shared-library/src/test/java/com/example/navigation/CablePlanOnNavigationGraphTest.java (2 testes)

Ficaram com fim de linha CRLF, como o resto do repositório. Não consegui compilar nada aqui (a máquina onde corro comandos sobre a tua pasta não tem javac nem mvn), por isso os testes abaixo são a primeira verificação real.

Testes a fazer para a #381

Corre tudo a partir da pasta JavaApp.

1. Compila?

mvn -pl shared-library -am test-compile

✅ Esperado: BUILD SUCCESS. Isto prova que os testes e a API batem certo. Se der erro de compilação, manda-me a mensagem.

2. Os testes novos falham (fase vermelha)

mvn -pl shared-library test -Dtest="UnionFindTest,CablePlannerTest,CablePlanOnNavigationGraphTest"

✅ Esperado: Tests run: 24 e nenhum passa. A maioria dá Error com UnsupportedOperationException: Implemented in #382. Os que usam assertThrows, como o do grafo null e o do grafo dirigido, aparecem como Failure, porque esperavam uma IllegalArgumentException. Neste passo, BUILD FAILURE é o resultado correto.

⚠️ Se algum destes testes passar agora, avisa-me, porque seria um verde falso.

3. Os testes que já existiam continuam a passar

mvn -pl shared-library test -Dtest="!UnionFindTest,!CablePlannerTest,!CablePlanOnNavigationGraphTest"

✅ Esperado: BUILD SUCCESS. Isto confirma que não parti nada da USEI11 nem das outras US.

No IntelliJ, em alternativa: botão direito em cada uma das 3 classes de teste → Run. Deves ver as 24 a vermelho, todas com a mensagem "Implemented in #382".

4. git status
✅ Esperado: aparecem só os 7 ficheiros novos (untracked) e nada modificado.

Commit
git add JavaApp/shared-library/src/main/java/com/example/graph/UnionFind.java JavaApp/shared-library/src/main/java/com/example/navigation/cable JavaApp/shared-library/src/test/java/com/example/graph/UnionFindTest.java JavaApp/shared-library/src/test/java/com/example/navigation/cable JavaApp/shared-library/src/test/java/com/example/navigation/CablePlanOnNavigationGraphTest.java
git commit -m "[USEI14] Write the unit tests first (one component, several components, a single vertex, equal lengths) refs #381"

⚠️ Não faças push ainda. Os 24 testes falham até à #382, e o main não pode ficar com testes a falhar (DoD e workflow do GitHub). Faz push dos dois commits juntos, depois da #382.

No board: horas da #381, estimadas 1 h. Põe as Spent que achares justas.

Quando quiseres, diz "começa #382".

C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.2\plugins\maven\lib\maven3\bin\mvn.cmd -Didea.version=2025.3.6.2 -Dmaven.ext.class.path=C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.2\plugins\maven\lib\maven-event-listener.jar -Djansi.passthrough=true -Dstyle.color=always -Dmaven.repo.local=C:\Users\Utilizador\.m2\repository -pl shared-library -am test-compile -f pom.xml
Picked up JAVA_TOOL_OPTIONS: -Dfile.encoding=IBM850
[INFO] Scanning for projects...
[INFO] ------------------------------------------------------------------------
[INFO] Reactor Build Order:
[INFO] 
[INFO] java-apps                                                          [pom]
[INFO] shared-library                                                     [jar]
[INFO] 
[INFO] -----------------------< com.example:java-apps >------------------------
[INFO] Building java-apps 1.0.0                                           [1/2]
[INFO]   from pom.xml
[INFO] --------------------------------[ pom ]---------------------------------
[INFO] 
[INFO] --- jacoco:0.8.13:prepare-agent (prepare-agent) @ java-apps ---
[INFO] argLine set to -javaagent:C:\\Users\\Utilizador\\.m2\\repository\\org\\jacoco\\org.jacoco.agent\\0.8.13\\org.jacoco.agent-0.8.13-runtime.jar=destfile=C:\\FACULDADE\\LAPR3\\repo\\JavaApp\\target\\jacoco.exec
[INFO] 
[INFO] ---------------------< com.example:shared-library >---------------------
[INFO] Building shared-library 1.0.0                                      [2/2]
[INFO]   from shared-library\pom.xml
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] 
[INFO] --- jacoco:0.8.13:prepare-agent (prepare-agent) @ shared-library ---
[INFO] argLine set to -javaagent:C:\\Users\\Utilizador\\.m2\\repository\\org\\jacoco\\org.jacoco.agent\\0.8.13\\org.jacoco.agent-0.8.13-runtime.jar=destfile=C:\\FACULDADE\\LAPR3\\repo\\JavaApp\\shared-library\\target\\jacoco.exec
[INFO] 
[INFO] --- resources:3.3.1:resources (default-resources) @ shared-library ---
[INFO] Copying 2 resources from src\main\resources to target\classes
[INFO] 
[INFO] --- compiler:3.13.0:compile (default-compile) @ shared-library ---
[INFO] Recompiling the module because of changed source code.
[INFO] Compiling 169 source files with javac [debug release 21] to target\classes
[INFO] 
[INFO] --- resources:3.3.1:testResources (default-testResources) @ shared-library ---
[INFO] skip non existing resourceDirectory C:\FACULDADE\LAPR3\repo\JavaApp\shared-library\src\test\resources
[INFO] 
[INFO] --- compiler:3.13.0:testCompile (default-testCompile) @ shared-library ---
[INFO] Recompiling the module because of changed dependency.
[INFO] Compiling 90 source files with javac [debug release 21] to target\test-classes
[INFO] /C:/FACULDADE/LAPR3/repo/JavaApp/shared-library/src/test/java/com/example/domain/DeliverySpotTest.java: Some input files use or override a deprecated API.
[INFO] /C:/FACULDADE/LAPR3/repo/JavaApp/shared-library/src/test/java/com/example/domain/DeliverySpotTest.java: Recompile with -Xlint:deprecation for details.
[INFO] ------------------------------------------------------------------------
[INFO] Reactor Summary for java-apps 1.0.0:
[INFO] 
[INFO] java-apps .......................................... SUCCESS [  0.423 s]
[INFO] shared-library ..................................... SUCCESS [  6.411 s]
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  6.998 s
[INFO] Finished at: 2026-12-04T14:03:15Z
[INFO] ------------------------------------------------------------------------

Show more

O passo 1 passou: BUILD SUCCESS, e os 169 ficheiros de código e os 90 de teste compilam, incluindo os 7 novos. Isto confirma que os testes e a API da #381 batem certo.

Há dois avisos no output, e nenhum deles é nosso:

DeliverySpotTest.java usa uma API deprecated. É um ficheiro que já existia, não o mexemos, e é só um aviso.
JAVA_TOOL_OPTIONS: -Dfile.encoding=IBM850. Os nossos ficheiros são só ASCII, por isso não são afetados. Se um dia aparecerem acentos estranhos na consola do Planning, a causa é esta variável.

Agora faz os passos 2 e 3. No IntelliJ, podes usar Run Anything (Ctrl duas vezes) ou o terminal na pasta JavaApp:

Passo 2: os testes novos falham (o vermelho esperado)

mvn -pl shared-library test -Dtest="UnionFindTest,CablePlannerTest,CablePlanOnNavigationGraphTest"

✅ Esperado: Tests run: 24, nenhum a passar, e BUILD FAILURE.

Passo 3: os testes antigos continuam verdes

mvn -pl shared-library test -Dtest="!UnionFindTest,!CablePlannerTest,!CablePlanOnNavigationGraphTest"

✅ Esperado: BUILD SUCCESS.

Cola-me aqui o resumo de cada um (as linhas Tests run: … e o resultado final). Se estiver tudo como esperado, fazes o commit da #381 sem push, e seguimos para a #382.

Está certo os resultados estão como o esperado vou fazer commit que mensagem devo colocar. podes passar já para a proxima sub issue

Commit da #381
[USEI14] Write the unit tests first (one component, several components, a single vertex, equal lengths) refs #381

Lembra-te de não fazer push ainda.

Sub-issue #382: floresta de cobertura mínima (Kruskal + Union-Find)
O que se pretende

Implementar os dois stubs da #381 para pôr os 24 testes a verde:

o UnionFind, com path compression e union by size;
o CablePlanner.plan: tirar os segmentos repetidos, ordená-los do mais curto para o mais longo, aplicar o Kruskal e agrupar o resultado por partes, numeradas como na USEI11.

Nesta sub-issue não mexo em testes nem nos records.

Como funciona o plan, passo a passo
Validar a entrada: null dá NOT_LOADED; um grafo dirigido dá DIRECTED.
Cada segmento uma vez: do graph.edges(), que traz cada segmento nos dois sentidos, fico só com o sentido em que o id de origem é menor que o de destino.
Ordenar com o comparador da D4: comprimento, depois o menor e o maior dos dois ids do NavEdge, como pediste.
Kruskal: para cada segmento, forest.union(origem, destino). Se devolver true, os vértices ainda não estavam ligados e o segmento entra no plano. Se devolver false, fecharia um ciclo e fica de fora.
Agrupar por partes: cada vértice pertence à parte da sua raiz, forest.find(v). Os segmentos escolhidos vão para a parte da raiz da sua origem.
Numerar as partes como na USEI11: mais vértices primeiro, depois mais ligações, depois o menor id.
Decisões e fundamentação
#	Decisão	Porquê
1	O find é iterativo, em duas passagens: a primeira sobe até à raiz, a segunda liga todos os elementos do caminho diretamente à raiz.	Sem recursão não há risco de StackOverflowError, em caso nenhum. Continua a fazer path compression completa.
2	Os elementos são comparados com equals e nunca com ==.	O Integer só reaproveita os mesmos objetos entre -128 e 127. Com ==, o teste dos 200 000 falhava a partir do 128.
3	parent e size são HashMaps.	O UnionFind é genérico e os ids dos vértices não são seguidos (0…n-1), por isso arrays exigiam uma tradução de id para índice. O HashMap dá O(1) e mantém a classe simples.
4	Depois de uma união, a raiz que deixou de ser raiz sai do mapa size.	Só interessa o tamanho das raízes, e assim o mapa não guarda tamanhos desatualizados.
5	A deduplicação usa os ids das pontas da Edge (origem < destino).	Custa O(E) e não precisa de um Set extra. Um anel (aresta de um vértice para ele próprio) nunca entra, e está certo: nunca faz parte de uma árvore.
6	Ordeno objetos Edge<NavVertex, NavEdge> e não NavEdge.	A Edge traz os objetos NavVertex do próprio grafo, que passo diretamente ao UnionFind. Não é preciso um mapa extra de id para vértice.
7	Os vértices são ordenados por id uma vez, no início.	As listas de vértices de cada parte já saem ordenadas, que é o que o CablePart promete.
8	O agrupamento por partes é feito depois do ciclo do Kruskal.	Durante as uniões as raízes ainda mudam. Só no fim é que find(v) dá a raiz final de cada parte.
9	O número de ligações de cada parte é contado sobre todos os segmentos, não só os escolhidos.	É o mesmo critério de desempate que a USEI11 usa em sortedParts, por isso a "Part N" corresponde.
10	O ciclo não termina mais cedo.	Para parar mais cedo seria preciso saber o número de partes antes de correr o algoritmo. O ganho era pequeno face ao O(E log E) da ordenação, e o código ficava mais complicado.

Complexidade:

Passo	Custo
Deduplicação	O(E)
Ordenação	O(E log E)
Kruskal	O(E·α(V))
Agrupamento	O(V + E·α(V))
Ordenação das partes	O(P log P)
Total	O(E log E + V), com memória O(V + E)
Código
shared-library/src/main/java/com/example/graph/UnionFind.java (substitui o stub)
java
package com.example.graph;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Disjoint sets (Union-Find) over a fixed set of elements, with path compression and union by size (USEI14, D2).
 *
 * <p>Each element starts in a set of its own. {@link #union(Object, Object)} joins two sets and
 * {@link #find(Object)} gives the representative of the set of an element: two elements are in the same set when
 * they have the same representative. With both optimisations each operation is almost O(1)
 * (inverse Ackermann).</p>
 *
 * <p>Each set is a tree: every element points to a parent and the root is the representative. Union by size hangs
 * the smaller tree under the larger one, so a tree never grows taller than log2(n); path compression makes every
 * element on the way to the root point straight at it.</p>
 *
 * @param <V> type of the elements; they are used as map keys, so they need {@code equals} and {@code hashCode}
 */
public final class UnionFind<V> {

    /** Parent of each element; a root is its own parent. */
    private final Map<V, V> parent = new HashMap<>();

    /** Number of elements of each set, kept only for the roots. */
    private final Map<V, Integer> size = new HashMap<>();

    /** Number of sets. */
    private int count;

    /**
     * Creates one set for each element. Repeated elements are counted once. O(n).
     *
     * @param elements the elements of the structure
     */
    public UnionFind(Collection<V> elements) {
        for (V element : elements) {
            if (parent.putIfAbsent(element, element) == null) {
                size.put(element, 1);
                count++;
            }
        }
    }

    /**
     * The representative of the set of an element. Iterative, in two passes: the first one finds the root, the
     * second one points every element of the path straight at it (path compression). No recursion, so no
     * stack overflow however long the path is.
     *
     * @param element an element of the structure
     * @return the representative of its set
     * @throws IllegalArgumentException if the element is not in the structure
     */
    public V find(V element) {
        checkKnown(element);
        V root = element;
        V up = parent.get(root);
        while (!up.equals(root)) {
            root = up;
            up = parent.get(root);
        }
        V current = element;
        while (!current.equals(root)) {
            V next = parent.get(current);
            parent.put(current, root);
            current = next;
        }
        return root;
    }

    /**
     * Joins the sets of two elements: the root of the smaller set goes under the root of the larger one
     * (union by size).
     *
     * @param a an element of the structure
     * @param b an element of the structure
     * @return true if they were in different sets and were joined; false if they were already together
     * @throws IllegalArgumentException if an element is not in the structure
     */
    public boolean union(V a, V b) {
        V rootA = find(a);
        V rootB = find(b);
        if (rootA.equals(rootB)) {
            return false;
        }
        int sizeA = size.get(rootA);
        int sizeB = size.get(rootB);
        V big = sizeA >= sizeB ? rootA : rootB;
        V small = big == rootA ? rootB : rootA;
        parent.put(small, big);
        size.put(big, sizeA + sizeB);
        size.remove(small);
        count--;
        return true;
    }

    /** Number of sets. */
    public int count() {
        return count;
    }

    /** Refuses an element that was not given to the constructor. */
    private void checkKnown(V element) {
        if (!parent.containsKey(element)) {
            throw new IllegalArgumentException("Element not in the structure: " + element);
        }
    }
}

big == rootA usa == de propósito: aqui não estou a comparar valores, estou a ver qual dos dois objetos acabei de escolher na linha anterior.

shared-library/src/main/java/com/example/navigation/cable/CablePlanner.java (substitui o stub)
java
package com.example.navigation.cable;

import com.example.graph.Edge;
import com.example.graph.Graph;
import com.example.graph.UnionFind;
import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Plans the cable trays of USEI14: the existing segments that keep every part of the navigation graph connected
 * with the least total length (minimum spanning forest, Kruskal with Union-Find).
 */
public final class CablePlanner {

    /** Message when there is no graph (D10). */
    public static final String NOT_LOADED = "Load the navigation graph first.";

    /** Message when the graph is directed: a spanning tree is only defined for an undirected graph. */
    static final String DIRECTED = "The cable plan needs an undirected graph.";

    /**
     * Order of Kruskal (D4): shortest segment first; with the same length, by the smaller and then the larger id
     * of its two vertices. The ids go through min and max, so the order does not depend on which end the
     * {@link NavEdge} lists first.
     */
    static final Comparator<Edge<NavVertex, NavEdge>> SHORTEST_FIRST =
            Comparator.<Edge<NavVertex, NavEdge>>comparingDouble(e -> e.getWeight().distanceM())
                    .thenComparingInt(e -> Math.min(e.getWeight().vertexA(), e.getWeight().vertexB()))
                    .thenComparingInt(e -> Math.max(e.getWeight().vertexA(), e.getWeight().vertexB()));

    private CablePlanner() {
    }

    /**
     * Minimum spanning forest of the graph (AC1 to AC3). The graph is not changed.
     *
     * <p>Complexity: O(E log E + V), the sort of the segments dominates; memory O(V + E).</p>
     *
     * @param graph the navigation graph of USEI11 (reference or original)
     * @return one minimum spanning tree per connected part
     * @throws IllegalArgumentException if the graph is null or directed
     */
    public static CablePlan plan(Graph<NavVertex, NavEdge> graph) {
        if (graph == null) {
            throw new IllegalArgumentException(NOT_LOADED);
        }
        if (graph.isDirected()) {
            throw new IllegalArgumentException(DIRECTED);
        }

        List<NavVertex> vertices = new ArrayList<>(graph.vertices());
        vertices.sort(Comparator.comparingInt(NavVertex::id));
        List<Edge<NavVertex, NavEdge>> segments = segmentsOnce(graph);
        segments.sort(SHORTEST_FIRST);

        // Kruskal (D1): take each segment that joins two vertices that are not connected yet (AC2)
        UnionFind<NavVertex> forest = new UnionFind<>(vertices);
        List<Edge<NavVertex, NavEdge>> chosen = new ArrayList<>();
        for (Edge<NavVertex, NavEdge> segment : segments) {
            if (forest.union(segment.getVOrig(), segment.getVDest())) {
                chosen.add(segment);
            }
        }
        return new CablePlan(parts(vertices, segments, chosen, forest));
    }

    /**
     * Each segment once: the undirected graph of the lessons keeps every segment in both directions, so only the
     * direction from the smaller to the larger vertex id is kept. A loop (same vertex at both ends) is never kept,
     * because it can never be part of a tree. O(E).
     */
    private static List<Edge<NavVertex, NavEdge>> segmentsOnce(Graph<NavVertex, NavEdge> graph) {
        List<Edge<NavVertex, NavEdge>> once = new ArrayList<>(graph.numEdges() / 2);
        for (Edge<NavVertex, NavEdge> edge : graph.edges()) {
            if (edge.getVOrig().id() < edge.getVDest().id()) {
                once.add(edge);
            }
        }
        return once;
    }

    /**
     * Groups the vertices and the chosen segments by the representative of their set (D3) and numbers the parts
     * like USEI11: most vertices first, then most connections (all the segments of the part, chosen or not), then
     * the smallest vertex id.
     *
     * @param vertices all the vertices, ordered by id (so each part keeps them ordered)
     * @param segments every segment once, to count the connections of each part
     * @param chosen   the segments chosen by Kruskal, in the order they were taken
     * @param forest   the disjoint sets after Kruskal: one set per part
     */
    private static List<CablePart> parts(List<NavVertex> vertices, List<Edge<NavVertex, NavEdge>> segments,
                                         List<Edge<NavVertex, NavEdge>> chosen, UnionFind<NavVertex> forest) {
        Map<NavVertex, List<NavVertex>> verticesOf = new LinkedHashMap<>();
        for (NavVertex vertex : vertices) {
            verticesOf.computeIfAbsent(forest.find(vertex), k -> new ArrayList<>()).add(vertex);
        }
        Map<NavVertex, List<NavEdge>> segmentsOf = new HashMap<>();
        for (Edge<NavVertex, NavEdge> segment : chosen) {
            segmentsOf.computeIfAbsent(forest.find(segment.getVOrig()), k -> new ArrayList<>())
                    .add(segment.getWeight());
        }
        Map<NavVertex, Integer> connectionsOf = new HashMap<>();
        for (Edge<NavVertex, NavEdge> segment : segments) {
            connectionsOf.merge(forest.find(segment.getVOrig()), 1, Integer::sum);
        }

        /* A part with the number of connections it had in the graph, used only to number the parts. */
        record Numbered(CablePart part, int connections) {
        }
        List<Numbered> numbered = new ArrayList<>(verticesOf.size());
        verticesOf.forEach((root, members) -> numbered.add(new Numbered(
                new CablePart(members, segmentsOf.getOrDefault(root, List.of())),
                connectionsOf.getOrDefault(root, 0))));
        numbered.sort(Comparator.<Numbered>comparingInt(n -> -n.part().vertices().size())
                .thenComparingInt(n -> -n.connections())
                .thenComparingInt(n -> n.part().vertices().get(0).id()));

        List<CablePart> parts = new ArrayList<>(numbered.size());
        for (Numbered n : numbered) {
            parts.add(n.part());
        }
        return parts;
    }
}
Verificação à mão com os testes da #381
Exemplo do readme: a ordem fica 1-3 (1), 2-3 (2), 5-6 (3), 1-2 (4), 2-4 (5), 3-4 (8). Os escolhidos são 10, 11, 15 e 13. Agrupado por partes: {1, 2, 3, 4} com [10, 11, 13] e 8 m, {5, 6} com [15] e 3 m, {7} com [] e 0 m. ✔
segAsGiven(1, 2, 1): o comparador usa min = 1 e max = 2, por isso o segmento fica antes do 1-3. Os escolhidos são [1, 2]. ✔
Partes do mesmo tamanho: o triângulo {4, 5, 6} tem 3 ligações e o caminho {1, 2, 3} tem 2, por isso o triângulo fica em 1.º lugar. ✔
Mini centro comercial (USEI11): a ordem é 3-4 (1,5), 1-2 (2), 2-3 (3), 4-5 (4), 5-6 (5), ou seja, os ids [3, 1, 2, 5, 6], com 15,5 + 1 + 0 = 16,5 m. ✔
Testes depois de eu aplicar

Nesta sub-issue não há testes novos: o objetivo é pôr verdes os da #381.

mvn -pl shared-library test -Dtest="UnionFindTest,CablePlannerTest,CablePlanOnNavigationGraphTest" → 24 de 24 verdes.
mvn -pl shared-library test → BUILD SUCCESS, com todos os testes do módulo.
Commit da #382
[USEI14] Find the minimum spanning forest of the detailed graph, one tree per connected component refs #382

Depois deste commit já podes fazer push dos dois juntos (#381 e #382).

Revê à vontade. Quando estiveres satisfeito, dá-me autorização e eu substituo os dois stubs no repositório.

n era melhor por o kruskal la como os outros algoritmos. esses resultados dos testes q puseste ainda n correste

Tens razão nos dois pontos.

Os resultados que escrevi não foram corridos. Verifiquei-os à mão, não com testes reais: a máquina onde corro comandos sobre a tua pasta não tem javac nem mvn.
Pôr o Kruskal no Algorithms. Vou ver como estão escritos os outros algoritmos antes de te dar uma resposta fundamentada.

Vou fazer as duas coisas agora: ler o Algorithms e tentar correr os testes num ambiente meu, com uma cópia dos ficheiros, sem tocar na tua pasta.

O container tem JDK 21 e Maven, por isso dá para correr os testes a sério. Antes de propor a alteração, confirmo que o Maven consegue descarregar o JUnit.

Agora escrevo, no meu ambiente, a versão da #382 com o Kruskal no Algorithms.

Fiz as duas coisas. Os testes passam, e concordo que o Kruskal fica melhor no Algorithms.

1. Os testes: tinhas razão, e agora já correram

Na proposta anterior, os resultados esperados tinham sido verificados só à mão. Agora corri tudo num ambiente meu, com cópias dos ficheiros (a tua pasta não foi alterada):

UnionFindTest:                  Tests run: 8,  Failed: 0
KruskalTest (novo):             Tests run: 4,  Failed: 0
ConnectedComponentsTest:        Tests run: 9,  Failed: 0   (USEI11, para confirmar que não parti nada)
CablePlannerTest:               Tests run: 14, Failed: 0
CablePlanOnNavigationGraphTest: Tests run: 2,  Failed: 0
NavigationGraphTest:            Tests run: 25, Failed: 0   (USEI11)
TOTAL:                          Tests run: 62, Failed: 0

Uma ressalva: o meu ambiente não consegue aceder ao Maven Central, por isso não tenho o JUnit. Compilei o código e os testes reais, sem mudar uma linha, e corri-os com um pequeno substituto das anotações e dos Assertions do JUnit, com a mesma semântica. É uma verificação forte, mas a prova oficial continua a ser o teu mvn (no fim da mensagem).

2. Kruskal no Algorithms: sim, é melhor
A favor	Contra / cuidado
É onde estão os algoritmos de grafos das aulas: BFS, DFS, Dijkstra, Floyd, e o connectedComponents que o João acrescentou para a USEI11. Já há esse precedente.	O Algorithms é um ficheiro das aulas (DEI-ISEP). Só acrescento um método, não mudo nada do que lá está.
Fica genérico (<V, E> mais um Comparator<E>, como o shortestPath e o minDistGraph), por isso pode ser reutilizado noutras US.	O método genérico devolve um grafo, não as "partes". Isso passa a ser trabalho do CablePlanner.
Separa bem as responsabilidades: o algoritmo fica no Algorithms; a regra de negócio (ordem D4, partes numeradas como na USEI11, records) fica no CablePlanner.	Os segmentos de cada parte são reordenados no fim para ficarem na ordem do Kruskal, com custo O(V log V).
O CablePlanner fica mais curto: reutiliza o connectedComponents em vez de agrupar à mão pelas raízes do Union-Find.	
O que mudou em relação à proposta anterior
Algorithms.kruskal(g, ce): método novo que devolve um MapGraph não dirigido com todos os vértices e só as arestas da floresta.
Deduplicação implícita: deixa de haver o passo de tirar os repetidos. O segundo sentido de cada segmento encontra os dois vértices já ligados (union devolve false), por isso nunca entra duas vezes. A ordenação passa a ter 2E elementos em vez de E, o que continua a ser O(E log E). Não usei g.key() para deduplicar porque, como o João anotou no connectedComponents, nas classes das aulas é O(V).
CablePlanner: passa a chamar Algorithms.kruskal e Algorithms.connectedComponents. Monta cada parte e numera as partes como na USEI11, contando as ligações com outDegree / 2, que é o mesmo cálculo do sortedParts da USEI11.
SHORTEST_FIRST: passa a ser um Comparator<NavEdge>, mantendo o menor e o maior id dos dois vértices, como pediste.
KruskalTest: 4 testes novos para o método genérico. Ficam neste commit porque a decisão de pôr o Kruskal no Algorithms foi tomada na #382.
UnionFind: igual à proposta anterior, só com um comentário a mais na linha big == rootA.
Código
Algorithms.java: só o que acrescentei

Um import novo:

java
import com.example.graph.map.MapGraph;

E este método, inserido antes do BreadthFirstSearch:

java
    /**
     * Minimum spanning forest of an undirected graph with Kruskal's algorithm (USEI14): one minimum spanning tree
     * per connected part, so a disconnected graph needs no extra work.
     *
     * <p>The edges are sorted with {@code ce} (smallest first) and each one is taken when it joins two vertices
     * that are not connected yet; a {@link UnionFind} answers "connected yet?" in almost O(1). The undirected
     * graph of the lessons keeps every edge in both directions: the second direction always finds its two
     * vertices already joined, so it is never taken twice. Time O(E log E), memory O(V + E).</p>
     *
     * @param g  Graph instance, undirected; it is not changed
     * @param ce comparator between elements of type E: smaller first. To get always the same forest when there
     *           are ties, it must order every pair of different edges
     * @return a new undirected graph with every vertex of g and only the edges of the forest
     * @throws IllegalArgumentException if g is directed
     */
    public static <V, E> Graph<V, E> kruskal(Graph<V, E> g, Comparator<E> ce) {

        if (g.isDirected())
            throw new IllegalArgumentException("Kruskal needs an undirected graph");

        Graph<V, E> forest = new MapGraph<>(false);
        for (V vert : g.vertices())
            forest.addVertex(vert);

        List<Edge<V, E>> edges = new ArrayList<>(g.edges());
        edges.sort((a, b) -> ce.compare(a.getWeight(), b.getWeight()));

        UnionFind<V> joined = new UnionFind<>(g.vertices());
        for (Edge<V, E> edge : edges) {
            if (joined.union(edge.getVOrig(), edge.getVDest()))
                forest.addEdge(edge.getVOrig(), edge.getVDest(), edge.getWeight());
        }
        return forest;
    }

(As chavetas e o estilo seguem os do próprio Algorithms.)

CablePlanner.java (substitui o stub)
java
package com.example.navigation.cable;

import com.example.graph.Algorithms;
import com.example.graph.Edge;
import com.example.graph.Graph;
import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Plans the cable trays of USEI14: the existing segments that keep every part of the navigation graph connected
 * with the least total length. The minimum spanning forest itself is {@link Algorithms#kruskal}; this class
 * gives it the order of the segments (D4) and turns the forest into numbered parts (D3, D6).
 */
public final class CablePlanner {

    /** Message when there is no graph (D10). */
    public static final String NOT_LOADED = "Load the navigation graph first.";

    /** Message when the graph is directed: a spanning tree is only defined for an undirected graph. */
    static final String DIRECTED = "The cable plan needs an undirected graph.";

    /**
     * Order of Kruskal (D4): shortest segment first; with the same length, by the smaller and then the larger id
     * of its two vertices. The ids go through min and max, so the order does not depend on which end the
     * {@link NavEdge} lists first.
     */
    static final Comparator<NavEdge> SHORTEST_FIRST = Comparator.comparingDouble(NavEdge::distanceM)
            .thenComparingInt(e -> Math.min(e.vertexA(), e.vertexB()))
            .thenComparingInt(e -> Math.max(e.vertexA(), e.vertexB()));

    private CablePlanner() {
    }

    /**
     * Minimum spanning forest of the graph (AC1 to AC3). The graph is not changed.
     *
     * <p>Complexity: O(E log E + V log V): the sort of the segments in Kruskal dominates, plus the sort of the
     * vertices of each part; memory O(V + E).</p>
     *
     * @param graph the navigation graph of USEI11 (reference or original)
     * @return one minimum spanning tree per connected part, numbered like USEI11
     * @throws IllegalArgumentException if the graph is null or directed
     */
    public static CablePlan plan(Graph<NavVertex, NavEdge> graph) {
        if (graph == null) {
            throw new IllegalArgumentException(NOT_LOADED);
        }
        if (graph.isDirected()) {
            throw new IllegalArgumentException(DIRECTED);
        }

        Graph<NavVertex, NavEdge> forest = Algorithms.kruskal(graph, SHORTEST_FIRST);

        /* A part with the number of connections it had in the graph, used only to number the parts. */
        record Numbered(CablePart part, int connections) {
        }
        List<Numbered> numbered = new ArrayList<>();
        for (List<NavVertex> members : Algorithms.connectedComponents(forest)) {
            numbered.add(new Numbered(part(forest, members), connections(graph, members)));
        }
        numbered.sort(Comparator.<Numbered>comparingInt(n -> -n.part().vertices().size())
                .thenComparingInt(n -> -n.connections())
                .thenComparingInt(n -> n.part().vertices().get(0).id()));

        List<CablePart> parts = new ArrayList<>(numbered.size());
        for (Numbered n : numbered) {
            parts.add(n.part());
        }
        return new CablePlan(parts);
    }

    /**
     * One part of the forest: its vertices ordered by id and its segments in the order Kruskal took them. The
     * forest keeps each segment in both directions, so it is taken only from its end with the smaller id; sorting
     * with {@link #SHORTEST_FIRST} gives back the order of Kruskal, which took the segments in that order.
     */
    private static CablePart part(Graph<NavVertex, NavEdge> forest, List<NavVertex> members) {
        List<NavVertex> vertices = new ArrayList<>(members);
        vertices.sort(Comparator.comparingInt(NavVertex::id));
        List<NavEdge> segments = new ArrayList<>(Math.max(0, members.size() - 1));
        for (NavVertex vertex : vertices) {
            for (Edge<NavVertex, NavEdge> edge : forest.outgoingEdges(vertex)) {
                if (vertex.id() < edge.getVDest().id()) {
                    segments.add(edge.getWeight());
                }
            }
        }
        segments.sort(SHORTEST_FIRST);
        return new CablePart(vertices, segments);
    }

    /** Connections of a part in the graph, each segment counted once: the same count USEI11 uses to number parts. */
    private static int connections(Graph<NavVertex, NavEdge> graph, List<NavVertex> members) {
        int degrees = 0;
        for (NavVertex vertex : members) {
            degrees += graph.outDegree(vertex);
        }
        return degrees / 2;
    }
}
shared-library/src/test/java/com/example/graph/KruskalTest.java (novo)
java
package com.example.graph;

import com.example.graph.map.MapGraph;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** USEI14 (#382): Kruskal's algorithm in the algorithms of the lessons, on a generic graph. */
class KruskalTest {

    /** Undirected graph with three parts: A, B, C, D (with cycles), E-F, and G alone. */
    private static Graph<String, Integer> graphWithThreeParts() {
        Graph<String, Integer> g = new MapGraph<>(false);
        g.addEdge("A", "C", 1);
        g.addEdge("B", "C", 2);
        g.addEdge("A", "B", 4);
        g.addEdge("B", "D", 5);
        g.addEdge("C", "D", 8);
        g.addEdge("E", "F", 3);
        g.addVertex("G");
        return g;
    }

    /** Sum of the weights of an undirected graph, each edge counted once (the graph keeps both directions). */
    private static int totalWeight(Graph<String, Integer> g) {
        int total = 0;
        for (Edge<String, Integer> edge : g.edges()) {
            total += edge.getWeight();
        }
        return total / 2;
    }

    /** The parts of a graph as sets of vertices, so the order does not matter. */
    private static Set<Set<String>> partsOf(Graph<String, Integer> g) {
        Set<Set<String>> sets = new HashSet<>();
        for (List<String> part : Algorithms.connectedComponents(g)) {
            sets.add(new HashSet<>(part));
        }
        return sets;
    }

    @Test
    @DisplayName("Given a graph with three parts, when Kruskal, then the forest has the shortest edges with no cycle")
    void givenGraphWithThreeParts_whenKruskal_thenMinimumSpanningForest() {
        Graph<String, Integer> forest = Algorithms.kruskal(graphWithThreeParts(), Comparator.naturalOrder());

        assertEquals(7, forest.numVertices());
        assertEquals(2 * (7 - 3), forest.numEdges(), "V - parts edges, each kept in both directions");
        assertEquals(1 + 2 + 3 + 5, totalWeight(forest));
        assertNotNull(forest.edge("A", "C"));
        assertNotNull(forest.edge("B", "C"));
        assertNotNull(forest.edge("B", "D"));
        assertNotNull(forest.edge("E", "F"));
        assertNull(forest.edge("A", "B"), "A and B were already joined through C");
        assertNull(forest.edge("C", "D"), "C and D were already joined through B");
    }

    @Test
    @DisplayName("Given a graph with three parts, when Kruskal, then the forest has the same parts")
    void givenGraphWithThreeParts_whenKruskal_thenSameParts() {
        Graph<String, Integer> g = graphWithThreeParts();

        Graph<String, Integer> forest = Algorithms.kruskal(g, Comparator.naturalOrder());

        assertEquals(partsOf(g), partsOf(forest));
    }

    @Test
    @DisplayName("Given a directed graph, when Kruskal, then refused")
    void givenDirectedGraph_whenKruskal_thenRefused() {
        Graph<String, Integer> g = new MapGraph<>(true);
        g.addEdge("A", "B", 1);

        assertThrows(IllegalArgumentException.class, () -> Algorithms.kruskal(g, Comparator.naturalOrder()));
    }

    @Test
    @DisplayName("Given a graph, when Kruskal, then the graph is not changed")
    void givenGraph_whenKruskal_thenGraphIsNotChanged() {
        Graph<String, Integer> g = graphWithThreeParts();
        Graph<String, Integer> before = g.clone();

        Algorithms.kruskal(g, Comparator.naturalOrder());

        assertEquals(before, g);
    }
}
Os teus testes, depois de eu aplicar
mvn -pl shared-library test -Dtest="UnionFindTest,KruskalTest,CablePlannerTest,CablePlanOnNavigationGraphTest" → esperado: 28 de 28 verdes (8 + 4 + 14 + 2).
mvn -pl shared-library test → esperado: BUILD SUCCESS, com todos os testes do módulo.
Commit da #382
[USEI14] Find the minimum spanning forest of the detailed graph, one tree per connected component refs #382

Depois deste commit, faz push da #381 e da #382 juntas.

Quando estiveres satisfeito, dá-me autorização e eu aplico no repositório: substituo os stubs do UnionFind e do CablePlanner, acrescento o método ao Algorithms e crio o KruskalTest.

ok percebi o codigo acho que esta tudo direito, ja fiz os dois testes que me pediste deram os dois os resultados esperados podes adicionar isso ao repo

Checking whether the tests were already run.

Vou aplicar a #382 na tua pasta. Uma nota antes: os testes que pedi só podem ser corridos depois disto, porque até agora o código estava apenas no meu ambiente. Se o que correste foi a #381, estava certo, mas os da #382 ainda são para fazer. Primeiro passo os 4 ficheiros para CRLF, como o resto do repositório.

O Algorithms.java ficou com um "CR" solto, provavelmente no fim do ficheiro. Vou confirmar e corrigir, para o git diff mostrar só o método novo.

A #382 está no repositório, e estes são os ficheiros que mudaram:

M  JavaApp/shared-library/src/main/java/com/example/graph/Algorithms.java            (+ import MapGraph, + método kruskal)
M  JavaApp/shared-library/src/main/java/com/example/graph/UnionFind.java             (stub → implementação)
M  JavaApp/shared-library/src/main/java/com/example/navigation/cable/CablePlanner.java (stub → implementação)
A  JavaApp/shared-library/src/test/java/com/example/graph/KruskalTest.java           (4 testes)

Ficaram todos com CRLF. O Algorithms.java termina, como o original, em } sem nova linha, por isso o git diff desse ficheiro só deve mostrar o import e o método novo.

Testes a fazer agora (na pasta JavaApp)

1. Os testes da USEI14 passam

mvn -pl shared-library test -Dtest="UnionFindTest,KruskalTest,CablePlannerTest,CablePlanOnNavigationGraphTest"

✅ Esperado: Tests run: 28, Failures: 0, Errors: 0 e BUILD SUCCESS.

2. O módulo inteiro continua verde

mvn -pl shared-library test

✅ Esperado: BUILD SUCCESS, com todos os testes da USEI11 e das outras US a passar.

3. git diff
✅ Esperado: aparecem só os 3 ficheiros modificados e o KruskalTest novo. No Algorithms.java o diff deve ter só o import e o método kruskal. Se aparecer o ficheiro inteiro como alterado, avisa-me, porque seria um problema de fim de linha.

Commit e push
git add JavaApp/shared-library/src/main/java/com/example/graph/Algorithms.java JavaApp/shared-library/src/main/java/com/example/graph/UnionFind.java JavaApp/shared-library/src/main/java/com/example/navigation/cable/CablePlanner.java JavaApp/shared-library/src/test/java/com/example/graph/KruskalTest.java
git commit -m "[USEI14] Find the minimum spanning forest of the detailed graph, one tree per connected component refs #382"

Se os dois testes passarem, já podes fazer push dos dois commits juntos (#381 e #382).

No board: a #382 estava estimada em 1,5 h. Põe as Spent da #381 e da #382 e muda a USEI14 para 3/6.

Quando quiseres, diz "começa #383". É a opção no Planning: CablePlanUI, escolha do grafo, CSV e feature flag.

ok esta feito podemos passar para a proxima sub issue

Vou começar a #383. Primeiro leio o teste do menu do Planning e vejo como as outras US escrevem ficheiros de saída, para seguir o mesmo padrão.

github.com
You stopped Claude’s response

antes podes alterar o readme de acordo com o que temos definido durante a conversa e manda me a mesagem que tenho que colocar no commit

Vou atualizar o doc/USEI14/readme.md com o que ficou definido. A #383 fica como está: o código existe só no meu ambiente e ainda não to apresentei. Primeiro vejo o formato do ficheiro.

O readme da USEI14 está atualizado. Alterei só doc/USEI14/readme.md; mantive o UTF-8 e os fins de linha originais.

O que mudou
Cabeçalho: packages reais e o estado In progress (#381 and #382 done).
DoR: marquei como feitos a dependência da USEI11, as classes das aulas e os datasets, e a opção 2 do menu.
A1: confirmado que os dois grafos existem. Mantive a nota de que falta confirmar no fórum qual deles o enunciado quer.
A3: reescrita. A USEI11 já junta os registos repetidos e descarta os que têm comprimentos diferentes (fórum), e o MapGraph recusa uma segunda aresta entre os mesmos vértices. Por isso o teste parallelSegmentsUseTheShortest foi retirado.
Decisões:
D1: Kruskal no Algorithms.kruskal, genérico.
D2: UnionFind iterativo, com equals e HashMap.
D3: partes calculadas com connectedComponents e numeradas como na USEI11.
D4: desempate pelo menor e pelo maior id dos dois vértices, sem confiar na ordem dentro do NavEdge.
D5: cada segmento é guardado duas vezes no MapGraph; o porquê de não usar g.key().
D6: sem CableSegment, e valores calculados a partir das partes.
D8: opção 2, com a flag ligada por defeito.
D10: IllegalArgumentException para grafo null e para grafo dirigido.
Implementation: a tabela de classes passou a usar os packages reais e inclui o Algorithms.kruskal.
Skeletons: substituídos por Main signatures, com as assinaturas reais.
Edge Cases: atualizado o caso dos registos repetidos e acrescentado o do grafo dirigido.
Testes automáticos: os 28 testes reais, por classe. O CablePlanCsvWriterTest e o CablePlanUITest ficam marcados como "planned with #383".
Complexidade: passa a O(E log E + V log V), sem a linha "keep the shortest".
Related Modules e Flow of a plan: atualizados com os nomes reais.
Generative AI Use: passa a incluir o apoio no código da #381 e da #382, e as alterações que pediste.
DoD: marcado "Graph built with the classes of the ESINF lessons".

Ficam para as sub-issues seguintes: os detalhes do CSV e da UI (#383), a tabela do estudo empírico (#384), o diagrama de sequência e as horas.

Commit
git add doc/USEI14/readme.md
git commit -m "[USEI14] Update the technical report with the decisions and tests of #381 and #382 refs #385"

Confirma com git diff doc/USEI14/readme.md antes do commit. Só esse ficheiro deve aparecer alterado.

Sobre a #383

Interrompeste-me quando estava a correr os testes da #383 no meu ambiente, por isso ainda não tenho os resultados. Esse código existe só lá, e na tua pasta não há nada da #383. Quando disseres "continua a #383", corro primeiro os testes e só depois te apresento a proposta, já com os resultados reais.