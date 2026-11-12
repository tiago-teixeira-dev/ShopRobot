# char format_command(char *op, int arg)
    .section .text
    .globl format_command

format_command:
    beqz    a0, invalid         # if (op == NULL) goto invalid;
    lbu     t0, 0(a0)           # t0 = op[0];
    li      t1, 'g'             # t1 = 'g';
    beq     t0, t1, check_gth   # if (t0 == t1) goto check_gth;
    li      t1, 's'             # t1 = 's';
    beq     t0, t1, check_sli   # if (t0 == t1) goto check_sli;
    j       invalid             # goto invalid;

check_gth:
    lbu     t0, 1(a0)           # t0 = op[1];
    li      t1, 't'             # t1 = 't';
    bne     t0, t1, invalid     # if (t0 != t1) goto invalid;
    lbu     t0, 2(a0)           # t0 = op[2];
    li      t1, 'h'             # t1 = 'h';
    bne     t0, t1, invalid     # if (t0 != t1) goto invalid;
    lbu     t0, 3(a0)           # t0 = op[3];
    bnez    t0, invalid         # if (t0 != '\0') goto invalid;
    li      a0, 0x40            # result = 0x40;
    ret                         # return result;

check_sli:
    lbu     t0, 1(a0)           # t0 = op[1];
    li      t1, 'l'             # t1 = 'l';
    bne     t0, t1, invalid     # if (t0 != t1) goto invalid;
    lbu     t0, 2(a0)           # t0 = op[2];
    li      t1, 'i'             # t1 = 'i';
    bne     t0, t1, invalid     # if (t0 != t1) goto invalid;
    lbu     t0, 3(a0)           # t0 = op[3];
    bnez    t0, invalid         # if (t0 != '\0') goto invalid;
    blt     a1, zero, invalid   # if (arg < 0) goto invalid;
    li      t1, 63              # t1 = 63;
    bgt     a1, t1, invalid     # if (arg > t1) goto invalid;
    li      t0, 0x80            # t0 = 0x80;
    or      a0, t0, a1          # result = t0 | arg;
    ret                         # return result;

invalid:
    li      a0, 0               # result = 0;
    ret                         # return result;
