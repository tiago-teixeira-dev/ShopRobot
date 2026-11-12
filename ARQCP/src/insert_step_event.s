# int insert_step_event(int *steps, int n, int *index, short int tindex, short int penalty)
    .section .text
    .globl insert_step_event

insert_step_event:
    lw      t0, 0(a2)           # t0 = *index;
    blt     t0, zero, full      # if (t0 < 0) goto full;
    bge     t0, a1, full        # if (t0 >= n) goto full;

    slli    t1, a3, 16          # t1 = tindex << 16;
    slli    t2, a4, 16          # t2 = penalty << 16;
    srli    t2, t2, 16          # t2 = (unsigned) t2 >> 16;
    or      t1, t1, t2          # t1 = t1 | t2;

    slli    t3, t0, 2           # t3 = t0 << 2;
    add     t3, a0, t3          # t3 = &steps[t0];
    sw      t1, 0(t3)           # steps[t0] = t1;

    addi    t0, t0, 1           # t0 = t0 + 1;
    sw      t0, 0(a2)           # *index = t0;
    li      a0, 1               # result = 1;
    ret                         # return result;

full:
    li      a0, 0               # result = 0;
    ret                         # return result;
