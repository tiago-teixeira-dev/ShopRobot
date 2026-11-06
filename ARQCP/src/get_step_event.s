# int get_step_event(int *steps, int n, int index, short int *tindex, short int *penalty)
    .section .text
    .globl get_step_event

get_step_event:
    blt     a2, zero, fail      # invalid index
    bge     a2, a1, fail

    slli    t0, a2, 2           # address of steps[index]
    add     t0, a0, t0
    lw      t1, 0(t0)

    srai    t2, t1, 16          # tindex = upper 16 bits
    sh      t2, 0(a3)
    sh      t1, 0(a4)           # penalty = lower 16 bits
    li      a0, 1
    ret

fail:
    sh      zero, 0(a3)
    sh      zero, 0(a4)
    li      a0, 0
    ret
