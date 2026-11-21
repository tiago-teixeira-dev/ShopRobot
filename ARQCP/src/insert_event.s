# int insert_event(char *table[TABLE_SIZE], int n, int *index, char *event)
# NFR12AC03 - Gonçalo Leite
#
# Saves the pointer of the event string in the first free entry, table[*index],
# and moves *index to the next free entry. Returns 1 if there was room, 0 otherwise.
# Nothing is changed when it returns 0.
#
# a0 = table, a1 = n, a2 = index, a3 = event

    .equ    TABLE_SIZE, 50      # the same value as in asm.h

    .section .text
    .globl insert_event

insert_event:
    beqz    a0, fail            # if (table == NULL) goto fail;
    beqz    a2, fail            # if (index == NULL) goto fail;
    beqz    a3, fail            # if (event == NULL) goto fail;
    blez    a1, fail            # if (n <= 0) goto fail;
    li      t1, TABLE_SIZE      # t1 = TABLE_SIZE;
    bgt     a1, t1, fail        # if (n > TABLE_SIZE) goto fail;

    lw      t0, 0(a2)           # t0 = *index;
    bltz    t0, fail            # if (t0 < 0) goto fail;
    bge     t0, a1, fail        # if (t0 >= n) goto fail;   (no room)

    slli    t2, t0, 2           # t2 = t0 * 4;   (a pointer has 4 bytes in RV32)
    add     t2, a0, t2          # t2 = &table[t0];
    sw      a3, 0(t2)           # table[t0] = event;

    addi    t0, t0, 1           # t0 = t0 + 1;
    sw      t0, 0(a2)           # *index = t0;
    li      a0, 1               # result = 1;
    ret                         # return result;

fail:
    li      a0, 0               # result = 0;
    ret                         # return result;
