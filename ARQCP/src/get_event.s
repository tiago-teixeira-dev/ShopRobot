# char* get_event(char *table[TABLE_SIZE], int n, int index)
# NFR12AC04 - Gonçalo Leite
#
# Returns the string pointer saved in table[index], or NULL if the index is invalid.
# A free entry returns what it holds (NULL in a table started with NULL).
#
# a0 = table, a1 = n, a2 = index

    .equ    TABLE_SIZE, 50      # the same value as in asm.h

    .section .text
    .globl get_event

get_event:
    beqz    a0, invalid         # if (table == NULL) goto invalid;
    blez    a1, invalid         # if (n <= 0) goto invalid;
    li      t1, TABLE_SIZE      # t1 = TABLE_SIZE;
    bgt     a1, t1, invalid     # if (n > TABLE_SIZE) goto invalid;
    bltz    a2, invalid         # if (index < 0) goto invalid;
    bge     a2, a1, invalid     # if (index >= n) goto invalid;

    slli    t0, a2, 2           # t0 = index * 4;   (a pointer has 4 bytes in RV32)
    add     t0, a0, t0          # t0 = &table[index];
    lw      a0, 0(t0)           # result = table[index];
    ret                         # return result;

invalid:
    li      a0, 0               # result = NULL;
    ret                         # return result;
