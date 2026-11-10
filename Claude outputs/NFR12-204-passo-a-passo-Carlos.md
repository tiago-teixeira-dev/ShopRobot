# Guia passo a passo – NFR12 #204 (AC05, AC06, AC08)

**Objetivo:** fazer as três funções em assembly RISC-V da #204, com os testes em C, o readme e a QA, do início ao fim.

**Ordem:** da mais fácil para a mais difícil.

| Passo | Sub-issue | O quê | Tempo previsto |
| :---: | :--- | :--- | :---: |
| 0 | – | Preparar o repositório, o board e a VM | 15 min |
| 1 | **#237** | AC06 `get_step_event` | 2,5 h |
| 2 | **#236** | AC05 `insert_step_event` | 2,5 h |
| 3 | **#238** | AC08 `format_command` | 3 h |
| 4 | **#239** | Documentar no `doc/NFR12/readme.md` | 1 h |
| 5 | **#240** | QA, feita por outra pessoa | – |
| 6 | **#204** | Fechar | 5 min |

O código e os testes deste guia são os do guia de estudo da M7. Foram montados e corridos em `qemu-riscv32` com o `callfunc.s` das aulas e deram `8 Tests 0 Failures`. Seguem as regras do harness do João (#223): um `.s` por função, um `test_<função>.c` por função, o `callfunc` declarado com os tipos da função e uma secção por ficheiro no `main.c`.

---

## Passo 0 – Preparar

### 0.1 Cuidado com o `git status`

Depois do `git pull`, o `git status` mostra 14 ficheiros modificados que não são teus (Java, `doc/USLP10/readme.md`, `doc/NFR12/readme.md`, ...). Verifiquei: **a única diferença são os fins de linha** (Windows CRLF e Linux LF). O conteúdo é igual.

- **Não faças `git add .`** nem `git commit -a`. Junta sempre ao commit só os teus ficheiros, pelo nome.
- Para os limpar, no terminal do IntelliJ, na pasta do repositório:

  ```
  git diff --ignore-cr-at-eol --stat
  ```

  Se não mostrar nada, são mesmo só fins de linha e podes repô-los com:

  ```
  git restore JavaApp doc/NFR08/qa-readme.md doc/NFR12/readme.md doc/USEI01/readme.md doc/USEI09/readme.md doc/USLP10/readme.md
  ```

  Faz isto **antes** de mexer no `doc/NFR12/readme.md` (passo 4).

### 0.2 Board

- **#204** e **#237** → **Doing**.
- As outras sub-issues ficam em ToDo até lhes pegares.

### 0.3 Confirmar que o harness funciona na VM

Na VM antiX:

```bash
cd /media/sf_repo/ARQCP
make clean
make run
```

Tem de dar:

```
tests/main.c:22:test_example_sum_positive:PASS
tests/main.c:23:test_example_sum_overflow_wraps:PASS

-----------------------
2 Tests 0 Failures 0 Ignored
OK
```

Se não der, pára aqui e fala com o João: o problema é do harness (#223/#224), não teu.

**Nota:** edita os ficheiros no IntelliJ, no Windows. Na VM só corres o `make`.

---

## Passo 1 – #237 AC06 `get_step_event`

**O que faz:** lê `steps[index]` e separa-o em dois `short`: `tindex` (os 16 bits de cima) e `penalty` (os 16 bits de baixo). Devolve 1. Se o índice for inválido, põe os dois a 0 e devolve 0.

A DoD da #204 diz **"C unit tests written first"**, por isso a ordem é: teste primeiro (falha), função depois (passa).

### 1.1 Escrever o teste

**Ficheiro novo:** `ARQCP/tests/test_get_step_event.c`

```c
#include "unity.h"
#include "asm.h"

/* callfunc.s (from the classes) calls the function and checks the register usage */
int callfunc(int (*f)(int *, int, int, short *, short *), int *steps, int n, int index,
             short *tindex, short *penalty);

void test_get_step_event_unpacks_both_values(void) {
    int steps[16] = {0};
    short tindex = 9;
    short penalty = 9;
    steps[2] = 0x0005FFFE;
    int ok = callfunc(get_step_event, steps, 16, 2, &tindex, &penalty);
    TEST_ASSERT_EQUAL_INT(1, ok);
    TEST_ASSERT_EQUAL_INT16(5, tindex);
    TEST_ASSERT_EQUAL_INT16(-2, penalty);
}

void test_get_step_event_invalid_index_sets_both_to_0(void) {
    int steps[16] = {0};
    short tindex = 9;
    short penalty = 9;
    int ok = callfunc(get_step_event, steps, 16, 16, &tindex, &penalty);
    TEST_ASSERT_EQUAL_INT(0, ok);
    TEST_ASSERT_EQUAL_INT16(0, tindex);
    TEST_ASSERT_EQUAL_INT16(0, penalty);
}
```

### 1.2 Registar o teste no `main.c`

**Ficheiro:** `ARQCP/tests/main.c` (do João). Acrescenta duas coisas, sem apagar nada:

**a)** Depois das declarações do `test_example_sum.c`, antes do `int main(void)`:

```c
/* test_get_step_event.c */
void test_get_step_event_unpacks_both_values(void);
void test_get_step_event_invalid_index_sets_both_to_0(void);
```

**b)** Dentro do `main`, depois dos `RUN_TEST` do `example_sum` e antes do `return UNITY_END();`:

```c
    /* test_get_step_event.c */
    RUN_TEST(test_get_step_event_unpacks_both_values);
    RUN_TEST(test_get_step_event_invalid_index_sets_both_to_0);
```

### 1.3 Ver o teste falhar (fase Red)

Na VM:

```bash
make clean
make run
```

Tem de dar um **erro de ligação**: `undefined reference to 'get_step_event'`. É o esperado, porque a função ainda não existe. Isto prova que escreveste o teste primeiro.

### 1.4 Escrever a função

**Ficheiro novo:** `ARQCP/src/get_step_event.s`

```asm
# int get_step_event(int *steps, int n, int index, short int *tindex, short int *penalty)
# NFR12AC06: unpacks the entry steps[index] into tindex (16 most significant bits)
# and penalty (16 least significant bits). Returns 1 if it succeeds, 0 otherwise
# (and then tindex and penalty are set to 0).
# a0 = steps, a1 = n, a2 = index, a3 = tindex (pointer), a4 = penalty (pointer)
# Author: Carlos Pires

    .section .text
    .globl get_step_event

get_step_event:
    blt     a2, zero, fail      # a negative index is invalid
    bge     a2, a1, fail        # index >= n is invalid

    slli    t0, a2, 2           # t0 = index * 4
    add     t0, a0, t0          # t0 = address of steps[index]
    lw      t1, 0(t0)           # t1 = steps[index]

    srai    t2, t1, 16          # t2 = tindex (the 16 most significant bits moved down)
    sh      t2, 0(a3)           # *tindex = t2 (sh stores only 16 bits)
    sh      t1, 0(a4)           # *penalty = the 16 least significant bits of t1
    li      a0, 1               # success
    ret

fail:
    sh      zero, 0(a3)         # *tindex = 0
    sh      zero, 0(a4)         # *penalty = 0
    li      a0, 0               # failure
    ret
```

**Por partes:**

- `blt` e `bge`: um índice negativo ou `>= n` é inválido e salta para `fail`.
- `slli t0, a2, 2` e `add`: o endereço de `steps[index]` é `steps + index × 4`, porque cada `int` tem 4 bytes.
- `lw`: lê o `int` de 32 bits.
- `srai t2, t1, 16`: traz os 16 bits de cima para baixo.
- `sh`: guarda só os 16 bits de baixo do registo num `short`. Por isso o `penalty` não precisa de nenhuma operação: já está nos 16 bits de baixo de `t1`.
- `fail`: escreve 0 nos dois `short` e devolve 0, como pede o AC06.
- Só usa registos `t` e `a`, por isso não precisa de guardar nada na pilha.

### 1.5 Ver o teste passar (fase Green)

```bash
make clean
make run
```

Tem de dar `4 Tests 0 Failures 0 Ignored` e `OK` (os 2 do `example_sum` mais os teus 2).

### 1.6 Commit

No IntelliJ, junta **só** estes três ficheiros:

- `ARQCP/src/get_step_event.s`
- `ARQCP/tests/test_get_step_event.c`
- `ARQCP/tests/main.c`

Mensagem:

```
NFR12: get_step_event with C unit tests #237
```

Push, e no board passa a **#237** para **Testing**. Na issue, deixa um comentário com o resultado (`4 Tests 0 Failures`).

---

## Passo 2 – #236 AC05 `insert_step_event`

**O que faz:** junta `tindex` (16 bits de cima) e `penalty` (16 bits de baixo) num `int`, guarda-o em `steps[*index]` e avança o `*index`. Devolve 1. Se não houver espaço, não muda nada e devolve 0.

Board: **#236** → **Doing**.

### 2.1 Teste

**Ficheiro novo:** `ARQCP/tests/test_insert_step_event.c`

```c
#include "unity.h"
#include "asm.h"

/* callfunc.s (from the classes) calls the function and checks the register usage */
int callfunc(int (*f)(int *, int, int *, short, short), int *steps, int n, int *index,
             short tindex, short penalty);

void test_insert_step_event_packs_tindex_and_penalty(void) {
    int steps[16] = {0};
    int index = 0;
    int ok = callfunc(insert_step_event, steps, 16, &index, 3, 7);
    TEST_ASSERT_EQUAL_INT(1, ok);
    TEST_ASSERT_EQUAL_HEX32(0x00030007, steps[0]);
    TEST_ASSERT_EQUAL_INT(1, index);
}

void test_insert_step_event_keeps_a_negative_penalty_in_16_bits(void) {
    int steps[16] = {0};
    int index = 0;
    callfunc(insert_step_event, steps, 16, &index, 1, -1);
    TEST_ASSERT_EQUAL_HEX32(0x0001FFFF, steps[0]);
}

void test_insert_step_event_returns_0_when_full(void) {
    int steps[16] = {0};
    int index = 16;
    int ok = callfunc(insert_step_event, steps, 16, &index, 1, 1);
    TEST_ASSERT_EQUAL_INT(0, ok);
    TEST_ASSERT_EQUAL_INT(16, index);
}
```

### 2.2 `main.c`

**a)** Declarações, a seguir às do `get_step_event`:

```c
/* test_insert_step_event.c */
void test_insert_step_event_packs_tindex_and_penalty(void);
void test_insert_step_event_keeps_a_negative_penalty_in_16_bits(void);
void test_insert_step_event_returns_0_when_full(void);
```

**b)** No `main`, a seguir aos `RUN_TEST` do `get_step_event`:

```c
    /* test_insert_step_event.c */
    RUN_TEST(test_insert_step_event_packs_tindex_and_penalty);
    RUN_TEST(test_insert_step_event_keeps_a_negative_penalty_in_16_bits);
    RUN_TEST(test_insert_step_event_returns_0_when_full);
```

### 2.3 Red

`make clean` e `make run` → `undefined reference to 'insert_step_event'`.

### 2.4 Função

**Ficheiro novo:** `ARQCP/src/insert_step_event.s`

```asm
# int insert_step_event(int *steps, int n, int *index, short int tindex, short int penalty)
# NFR12AC05: stores tindex (16 most significant bits) and penalty (16 least significant bits)
# in the first free entry of steps and moves index to the next free entry.
# Returns 1 if there is room, 0 otherwise.
# a0 = steps, a1 = n, a2 = index (pointer), a3 = tindex, a4 = penalty
# Author: Carlos Pires

    .section .text
    .globl insert_step_event

insert_step_event:
    lw      t0, 0(a2)           # t0 = *index (first free entry)
    blt     t0, zero, full      # a negative index is invalid
    bge     t0, a1, full        # index >= n: no room left

    slli    t1, a3, 16          # t1 = tindex in the 16 most significant bits
    slli    t2, a4, 16          # clear the sign bits of penalty:
    srli    t2, t2, 16          #   t2 = penalty in the 16 least significant bits only
    or      t1, t1, t2          # t1 = tindex | penalty

    slli    t3, t0, 2           # t3 = index * 4 (each int has 4 bytes)
    add     t3, a0, t3          # t3 = address of steps[index]
    sw      t1, 0(t3)           # steps[index] = t1

    addi    t0, t0, 1           # next free entry
    sw      t0, 0(a2)           # *index = index + 1
    li      a0, 1               # success
    ret

full:
    li      a0, 0               # no room: nothing changes
    ret
```

**Por partes:**

- `lw t0, 0(a2)`: o `index` é um **ponteiro**, por isso primeiro lê-se o valor (`*index`).
- `blt` e `bge`: sem espaço (ou índice negativo) → `full`, que devolve 0 sem mudar nada.
- `slli t1, a3, 16`: põe o `tindex` nos 16 bits de cima.
- `slli t2, a4, 16` e `srli t2, t2, 16`: **limpa os 16 bits de cima do `penalty`**. É o passo mais importante: um `short` negativo chega ao registo com o sinal estendido (-1 = `0xFFFFFFFF`). Sem limpar, o `or` estragava o `tindex`. O teste do `penalty` negativo existe para apanhar este erro.
- `or`: junta as duas metades.
- `slli t3, t0, 2`, `add` e `sw`: guarda em `steps[index]`.
- `addi` e `sw t0, 0(a2)`: avança o `*index` para a próxima posição livre.

### 2.5 Green

`make clean` e `make run` → `7 Tests 0 Failures 0 Ignored`.

### 2.6 Commit

Ficheiros: `ARQCP/src/insert_step_event.s`, `ARQCP/tests/test_insert_step_event.c`, `ARQCP/tests/main.c`.

```
NFR12: insert_step_event with C unit tests #236
```

Board: **#236** → **Testing**, com o resultado num comentário.

---

## Passo 3 – #238 AC08 `format_command`

**O que faz:** constrói o byte de comando do Raspberry Pi Pico (§5.2.5.1): os 2 bits de cima são o comando (`gth` = `01`, `sli` = `10`) e os 6 de baixo os argumentos.

- `"gth"` → `0x40` (não tem argumentos, o `arg` é ignorado);
- `"sli"` com `arg` de 0 a 63 → `0x80 | arg`;
- outra string, ou `arg` fora de 0 a 63 → 0.

**Atenção:** o AC08 do enunciado diz "Subsection 3.3.1", mas o formato do comando está na §5.2.5.1. É uma das perguntas para o fórum. Regista a decisão no readme (passo 4).

Board: **#238** → **Doing**.

### 3.1 Teste

**Ficheiro novo:** `ARQCP/tests/test_format_command.c`

```c
#include "unity.h"
#include "asm.h"

/* callfunc.s (from the classes) calls the function and checks the register usage */
char callfunc(char (*f)(char *, int), char *op, int arg);

void test_format_command_gth(void) {
    TEST_ASSERT_EQUAL_HEX8(0x40, (unsigned char) callfunc(format_command, "gth", 0));
}

void test_format_command_sli_with_arguments(void) {
    TEST_ASSERT_EQUAL_HEX8(0x85, (unsigned char) callfunc(format_command, "sli", 5));
}

void test_format_command_invalid_op_or_arg_returns_0(void) {
    TEST_ASSERT_EQUAL_HEX8(0, (unsigned char) callfunc(format_command, "abc", 1));
    TEST_ASSERT_EQUAL_HEX8(0, (unsigned char) callfunc(format_command, "gt", 0));
    TEST_ASSERT_EQUAL_HEX8(0, (unsigned char) callfunc(format_command, "gthx", 0));
    TEST_ASSERT_EQUAL_HEX8(0, (unsigned char) callfunc(format_command, "sli", 64));
    TEST_ASSERT_EQUAL_HEX8(0, (unsigned char) callfunc(format_command, "sli", -1));
}
```

Repara que aqui o `callfunc` é declarado a devolver `char`, porque o `format_command` devolve `char`. O cast para `unsigned char` serve para comparar o byte sem problemas de sinal (`0x85` como `char` com sinal seria negativo).

### 3.2 `main.c`

**a)** Declarações:

```c
/* test_format_command.c */
void test_format_command_gth(void);
void test_format_command_sli_with_arguments(void);
void test_format_command_invalid_op_or_arg_returns_0(void);
```

**b)** No `main`:

```c
    /* test_format_command.c */
    RUN_TEST(test_format_command_gth);
    RUN_TEST(test_format_command_sli_with_arguments);
    RUN_TEST(test_format_command_invalid_op_or_arg_returns_0);
```

### 3.3 Red

`make clean` e `make run` → `undefined reference to 'format_command'`.

### 3.4 Função

**Ficheiro novo:** `ARQCP/src/format_command.s`

```asm
# char format_command(char *op, int arg)
# NFR12AC08: builds the command byte of the Raspberry Pi Pico (statement §5.2.5.1):
# two most significant bits for the command (gth = 01, sli = 10), six bits for the arguments.
# gth has no arguments; sli needs arg between 0 and 63. Returns 0 if op or arg is invalid.
# a0 = op, a1 = arg
# Author: Carlos Pires

    .section .text
    .globl format_command

format_command:
    beqz    a0, invalid         # null string
    lbu     t0, 0(a0)           # first character
    li      t1, 'g'
    beq     t0, t1, check_gth
    li      t1, 's'
    beq     t0, t1, check_sli
    j       invalid

check_gth:
    lbu     t0, 1(a0)
    li      t1, 't'
    bne     t0, t1, invalid
    lbu     t0, 2(a0)
    li      t1, 'h'
    bne     t0, t1, invalid
    lbu     t0, 3(a0)
    bnez    t0, invalid         # the string must end after "gth"
    li      a0, 0x40            # 01 000000
    ret

check_sli:
    lbu     t0, 1(a0)
    li      t1, 'l'
    bne     t0, t1, invalid
    lbu     t0, 2(a0)
    li      t1, 'i'
    bne     t0, t1, invalid
    lbu     t0, 3(a0)
    bnez    t0, invalid         # the string must end after "sli"
    blt     a1, zero, invalid   # the arguments must fit in 6 bits:
    li      t1, 63              #   0 <= arg <= 63
    bgt     a1, t1, invalid
    li      t0, 0x80            # 10 000000
    or      a0, t0, a1          # command bits | argument bits
    ret

invalid:
    li      a0, 0
    ret
```

**Por partes:**

- `beqz a0, invalid`: protege contra uma string nula.
- `lbu`: lê um carácter (1 byte, sem sinal). Compara-se carácter a carácter com `li` e `beq`/`bne`.
- O primeiro carácter decide o caminho: `'g'` → `check_gth`, `'s'` → `check_sli`, outro → `invalid`.
- `lbu t0, 3(a0)` e `bnez`: a string tem de **acabar** ali (o quarto carácter é o `\0`). Assim `"gthx"` é inválido.
- `gth`: devolve `0x40` (`01 000000`).
- `sli`: valida o `arg` entre 0 e 63 (cabe em 6 bits) e devolve `0x80 | arg` (`10` nos bits de cima).
- `invalid`: devolve 0.

### 3.5 Green

`make clean` e `make run` → **`10 Tests 0 Failures 0 Ignored`** e `OK`.

### 3.6 Commit

Ficheiros: `ARQCP/src/format_command.s`, `ARQCP/tests/test_format_command.c`, `ARQCP/tests/main.c`.

```
NFR12: format_command with C unit tests #238
```

Board: **#238** → **Testing**.

---

## Passo 4 – #239 Documentar no `doc/NFR12/readme.md`

Board: **#239** → **Doing**.

O readme é do João (#223). **Não alteres o que lá está**: acrescenta uma secção nova no fim, antes da "Definition of Done" dele, ou logo a seguir a ela. Faz primeiro o `git restore` do passo 0.1, se ainda não fizeste.

Texto para acrescentar (em inglês, como o resto do readme):

```markdown
---

## 🔢 Step event and command byte functions (#204: AC05, AC06, AC08)

* **Author:** Carlos Pires
* **Issue:** #204 (sub-issues #236, #237, #238, #239; QA #240)
* **Statement:** §6.2.7 (NFR12AC05, AC06, AC08), §5.2.6.3 (step events), §5.2.5.1 (command byte)

| Function | File | Tests |
| :--- | :--- | :--- |
| `int insert_step_event(int *steps, int n, int *index, short int tindex, short int penalty)` | `src/insert_step_event.s` | `tests/test_insert_step_event.c` (3) |
| `int get_step_event(int *steps, int n, int index, short int *tindex, short int *penalty)` | `src/get_step_event.s` | `tests/test_get_step_event.c` (2) |
| `char format_command(char *op, int arg)` | `src/format_command.s` | `tests/test_format_command.c` (3) |

### Step event format (§5.2.6.3)

    bits 31 ............ 16 | 15 ............. 0
    [   tindex (event)    ] [      penalty      ]

* **insert_step_event:** `tindex` is shifted 16 bits to the left. The 16 upper bits of `penalty` are cleared first, because a negative `short` arrives sign-extended (-1 is `0xFFFFFFFF`); then both halves are joined with `or`.
* **get_step_event:** `tindex` is the upper half (`srai 16`). `penalty` needs no operation: `sh` stores only the 16 lower bits, so the sign is kept (`0xFFFE` is -2).

### Command byte (§5.2.5.1)

    bits 7 6 | 5 4 3 2 1 0
    [ cmd  ] [ arguments  ]

`gth` is `01` with no arguments (`0x40`); `sli` is `10` with the LED bits in `arg` (`0x80 | arg`).

### Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| D7 | A negative `*index` or `index` is invalid: the functions return 0 (and `get_step_event` sets both values to 0). | The statement only defines the "no room" case; a negative index would write outside the array. |
| D8 | `format_command` only accepts the exact strings `"gth"` and `"sli"` (case-sensitive). | They are the two commands of §5.2.5.1. |
| D9 | `gth` ignores `arg`. For `sli`, `arg` must be between 0 and 63; otherwise the function returns 0. | `gth` takes no arguments; the arguments have six bits (§5.2.5.1). |
| D10 | AC08 refers to "Subsection 3.3.1"; the command format is in §5.2.5.1, so that section is used. | Forum question pending. |

### Validation

| Check | Result |
| :--- | :--- |
| `make run` in the class VM | `10 Tests 0 Failures 0 Ignored` (2 of `example_sum` + 8) |
| Tests written before the functions | Each test first gave `undefined reference` (Red), then passed (Green) |
| Register convention (`callfunc.s`) | No "Please respect the correct register usage" message: only `t` and `a` registers are used |
```

**Antes de fazer commit,** corrige o resultado da tabela "Validation" se o teu `make run` der um número diferente.

Commit:

```
NFR12: document the step event and command functions in the readme #239
```

Board: **#239** → **Done** (é documentação; quem faz a QA revê-a também).

---

## Passo 5 – #240 QA (outra pessoa)

A QA **não pode ser tua** (DoD: "Verified by someone other than the author"). Fala com o João ou o Gonçalo:

1. Atribui-lhe a #240 no GitHub.
2. Ele faz `git pull` e, na VM dele, `make clean` e `make run`. Tem de dar `10 Tests 0 Failures`.
3. Ele confirma que cada função segue a assinatura do `asm.h`, que os testes cobrem os casos de falha e que o readme está certo.
4. Ele regista o resultado (no `qa-readme.md` do NFR12, se existir, ou num comentário na #240) e fecha a #240.

Quando a QA passar, a #236, a #237 e a #238 passam de **Testing** para **Done**.

---

## Passo 6 – Fechar a #204

Confirma a DoD da #204:

- [ ] RISC-V RV32IM, com a assinatura do enunciado e a convenção de chamada
- [ ] Testes em C escritos primeiro e a passar, incluindo os casos de falha
- [ ] Verificado por outra pessoa (#240)
- [ ] `doc/NFR12/readme.md` atualizado (#239)

Com as 5 sub-issues fechadas, passa a **#204** para **Done** e fecha-a.

---

## Se algo correr mal

| Problema | Causa |
| :--- | :--- |
| `undefined reference to 'get_step_event'` depois de criares o `.s` | Falta o `.globl get_step_event`, o nome tem um erro, ou o ficheiro não está em `ARQCP/src/` |
| `Please respect the correct register usage...` | Usaste um registo `s0` a `s11` sem o guardar na pilha |
| `penalty` negativo errado no AC05 (`Was 0xFFFFFFFF`) | Faltou limpar os bits de cima do `penalty` (`slli 16` e `srli 16`) |
| `tindex` errado no AC06 | Esqueceste o `srai 16` |
| `multiple definition of 'main'` ou de `setUp` | Puseste um `main`, `setUp` ou `tearDown` no teu `test_*.c`. Só podem estar no `main.c` |
| `make` não corre os testes | Normal: só o `make run` compila e corre os testes (limitação do Makefile, no readme do João) |
