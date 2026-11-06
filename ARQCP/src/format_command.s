# char format_command(char *op, int arg)
    .section .text
    .globl format_command

format_command:
    beqz    a0, invalid         # null string
    lbu     t0, 0(a0)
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
    blt     a1, zero, invalid   # arg must fit in 6 bits (0 to 63)
    li      t1, 63
    bgt     a1, t1, invalid
    li      t0, 0x80            # 10 000000
    or      a0, t0, a1
    ret

invalid:
    li      a0, 0
    ret
