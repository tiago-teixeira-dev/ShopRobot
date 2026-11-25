# int trim_string(char *str) - NFR12AC12 - Tiago Teixeira
    .section .text
    .globl trim_string

trim_string:
    beqz    a0, null_string
    mv      t0, a0
    mv      t1, a0
    li      t2, 0       # t2 = espaços contados
    li      t3, 0       # t3 = 1 se há um espaço "pendente" entre palavras
    li      t4, ' '     # t4 = 32
    li      t5, 0       # t5 = 1 depois de ver a primeira letra

loop:
    lbu     t6, 0(t0)
    beqz    t6, end
    addi    t0, t0, 1
    bne     t6, t4, not_space
    addi    t2, t2, 1
    beqz    t5, loop
    li      t3, 1
    j       loop

not_space:
    beqz    t3, write
    sb      t4, 0(t1)
    addi    t1, t1, 1
    addi    t2, t2, -1
    li      t3, 0
write:
    sb      t6, 0(t1)
    addi    t1, t1, 1
    li      t5, 1
    j       loop

end:
    sb      zero, 0(t1)
    mv      a0, t2
    ret

null_string:
    li      a0, 0
    ret
