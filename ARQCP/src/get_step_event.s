# int get_step_event(int *steps, int n, int index, short int *tindex, short int *penalty)
    .section .text
    .globl get_step_event

get_step_event:
    blt     a2, zero, fail      # if index < 0, go to fail
    bge     a2, a1, fail        # if index >= n, go to fail

    slli    t0, a2, 2           # t0 = index * 4
    add     t0, a0, t0          # t0 = address of steps[index]
    lw      t1, 0(t0)           # t1 = steps[index]

    srai    t2, t1, 16          # t2 = upper 16 bits of t1
    sh      t2, 0(a3)           # *tindex = t2
    sh      t1, 0(a4)           # *penalty = lower 16 bits of t1
    li      a0, 1               # return 1
    ret

fail:
    sh      zero, 0(a3)         # *tindex = 0
    sh      zero, 0(a4)         # *penalty = 0
    li      a0, 0               # return 0
    ret
