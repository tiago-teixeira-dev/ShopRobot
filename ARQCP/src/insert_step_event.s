# int insert_step_event(int *steps, int n, int *index, short int tindex, short int penalty)
    .section .text
    .globl insert_step_event

insert_step_event:
    lw      t0, 0(a2)           # t0 = *index
    blt     t0, zero, full      # invalid index
    bge     t0, a1, full        # no room left

    slli    t1, a3, 16          # tindex in the upper 16 bits
    slli    t2, a4, 16          # clear the sign bits of penalty
    srli    t2, t2, 16
    or      t1, t1, t2

    slli    t3, t0, 2           # address of steps[index]
    add     t3, a0, t3
    sw      t1, 0(t3)

    addi    t0, t0, 1           # *index = next free entry
    sw      t0, 0(a2)
    li      a0, 1
    ret

full:
    li      a0, 0
    ret
