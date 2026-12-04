---
name: implementar-us
description: Implementa uma US do ShopRobot a partir da issue do GitHub e das sub-issues - plano, testes JUnit por critério de aceitação, implementação verificada e explicação para a defesa
disable-model-invocation: true
---
US: issue #$ARGUMENTS

## Fase 1 · Perceber (não edites nada)
1. Lê a US e as sub-issues:
    - `gh issue view $ARGUMENTS --comments`
    - `gh api repos/{owner}/{repo}/issues/$ARGUMENTS/sub_issues` e depois `gh issue view <n>` para cada sub-issue (se o comando falhar, usa as sub-issues ligadas na descrição da US).
2. Usa subagentes Explore para encontrar o código e os scripts SQL relacionados. Não leias o repo inteiro.
3. Atualiza a main (`git switch main && git pull --rebase`) e cria o branch LOCAL `us-$ARGUMENTS-<nome-curto>` (se já existir, muda para ele). Este branch nunca vai para o remoto.

## Fase 2 · Plano
4. Escreve `docs/plans/US-$ARGUMENTS.md`, por esta ordem:
    - **Resumo para revisão (máx. 10 linhas):** camadas tocadas (Java, BD ou ambas), classes e tabelas novas/alteradas, o que pode partir noutras US.
    - **Decisões difíceis de desfazer:** tabelas e colunas, assinaturas usadas por outras US, regras de negócio ambíguas. 2 opções para cada, com a tua recomendação. Não decidas por mim.
    - **Mapa critérios → testes:** cada Given/When/Then com o nome do teste JUnit (`givenX_whenY_thenZ`).
    - **Passos:** um bloco por sub-issue (#número), com checkboxes.
5. PÁRA e espera o meu OK. Se eu responder com alterações, atualiza o plano e volta a parar.

## Fase 3 · Implementar (só depois do OK)
6. Por cada sub-issue: primeiro os testes (têm de falhar), depois o código até passarem. Corre só a classe de teste relevante (`mvn -q -B test -Dtest=...`). Mostra o output.
7. No fim de cada sub-issue: marca as checkboxes e faz um commit local com a mensagem `US$ARGUMENTS: <o que fez> (refs #<sub-issue>)`. Não faças push.
8. Parte Oracle: escreve os scripts e o script de teste, mas não os corras na BD sem me perguntar.
9. Se a realidade não bater com o plano, pára e explica antes de improvisar.
10. No fim corre `mvn -q -B test` completo e mostra o resumo.

## Fase 4 · Rever e explicar
11. Pede ao subagente `revisor-us` que reveja o diff contra a issue #$ARGUMENTS. Corrige só o que ele marcar como bloqueio e faz commit.
12. Escreve `docs/explicacoes/US-$ARGUMENTS.md` em português simples: o que mudou, porquê, que alternativa foi rejeitada, onde é mais frágil, e 3 perguntas que um professor faria, com resposta.
13. Diz-me se esta US é de risco (mexe no esquema da BD, em código partilhado com outras US, ou tem mais de ~400 linhas alteradas). Se for, lembra-me de correr `/codex:adversarial-review --base main`.

## Fase 5 · Integrar na main (trunk-based, só quando eu disser "integra")
15. `git switch main && git pull --rebase`, depois `git switch us-$ARGUMENTS-...` e `git rebase main`. Se houver conflitos, para e explica-me cada um antes de resolver.
16. Corre `mvn -q -B test` completo no branch já rebaseado. Se falhar, para.
17. `git switch main` e `git merge --ff-only us-$ARGUMENTS-...`.
18. Mostra-me `git log --oneline origin/main..main` e pede-me OK para `git push origin main`. Nunca faças push do branch local nem force push.
19. Depois do push: apaga o branch local (`git branch -d us-$ARGUMENTS-...`) e diz-me que sub-issues posso fechar na board.
