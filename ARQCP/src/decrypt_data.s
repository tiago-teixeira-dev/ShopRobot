# int decrypt_data(char* in, unsigned int key, char *out) - NFR12AC02 - Tiago Teixeira
    .section .text
    .globl decrypt_data

decrypt_data:
    beqz    a2, fail_no_out
    beqz    a0, fail

    li      t4, 90
    remu    t5, a1, t4
    mv      t0, a0
    mv      t1, a2

loop:
    lbu     t2, 0(t0)
    beqz    t2, done

    li      t3, 33
    blt     t2, t3, fail
    li      t3, 122
    bgt     t2, t3, fail

    addi    t2, t2, -33
    sub     t2, t2, t5
    bge     t2, zero, store
    add     t2, t2, t4
store:
    addi    t2, t2, 33

    sb      t2, 0(t1)
    addi    t0, t0, 1
    addi    t1, t1, 1
    j       loop

done:
    sb      zero, 0(t1)
    li      a0, 1
    ret

fail:
    sb      zero, 0(a2)
fail_no_out:
    li      a0, 0
    ret
