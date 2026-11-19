# int median(int *vec, int length, int *me) - NFR12AC11 - João Teixeira
# sorts vec with sort_array, then writes the median to *me (even length: average of the two middle values)
    .section .text
    .globl median

median:
    beqz    a0, early_fail      # if vec == NULL, go to early_fail
    beqz    a2, early_fail      # if me == NULL, go to early_fail
    ble     a1, zero, early_fail # if length <= 0, go to early_fail

    addi    sp, sp, -16         # reserve 16 bytes on the stack
    sw      ra, 12(sp)          # save ra (we call sort_array)
    sw      s0, 8(sp)           # save s0
    sw      s1, 4(sp)           # save s1
    sw      s2, 0(sp)           # save s2
    mv      s0, a2              # s0 = me
    mv      s1, a1              # s1 = length
    mv      s2, a0              # s2 = vec

    li      a2, 1               # order = 1 (ascending); a0 = vec and a1 = length are already set
    call    sort_array          # sort_array(vec, length, 1)
    beqz    a0, fail            # if sort_array failed, go to fail

    srli    t0, s1, 1           # t0 = length / 2 (index of the middle element)
    slli    t1, t0, 2           # t1 = middle * 4
    add     t1, s2, t1          # t1 = address of vec[middle]
    lw      t2, 0(t1)           # t2 = vec[middle]
    andi    t3, s1, 1           # t3 = length % 2
    bnez    t3, store           # if length is odd, the median is vec[middle]

    lw      t4, -4(t1)          # t4 = vec[middle - 1]
    add     t2, t2, t4          # t2 = vec[middle - 1] + vec[middle]
    li      t5, 2
    div     t2, t2, t5          # t2 = sum / 2 (truncated towards zero)

store:
    sw      t2, 0(s0)           # *me = t2
    li      a0, 1               # return 1
    j       end

fail:
    li      a0, 0               # return 0

end:
    lw      ra, 12(sp)          # restore ra
    lw      s0, 8(sp)           # restore s0
    lw      s1, 4(sp)           # restore s1
    lw      s2, 0(sp)           # restore s2
    addi    sp, sp, 16          # free the stack
    ret

early_fail:
    li      a0, 0               # return 0 (nothing on the stack yet)
    ret
