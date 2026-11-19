# int sort_array(int *vec, int length, char order) - NFR12AC10 - João Teixeira
# selection sort in place: order 1 = ascending, 0 = descending, anything else fails
    .section .text
    .globl sort_array

sort_array:
    beqz    a0, fail            # if vec == NULL, go to fail
    ble     a1, zero, fail      # if length <= 0, go to fail
    li      t0, 1
    bgtu    a2, t0, fail        # if order > 1 (unsigned), go to fail
    addi    t6, a1, -1          # t6 = length - 1
    li      t0, 0               # t0 = i = 0

outer:
    bge     t0, t6, done        # if i >= length - 1, the array is sorted
    mv      t2, t0              # t2 = best = i
    addi    t1, t0, 1           # t1 = j = i + 1

inner:
    bge     t1, a1, swap        # if j >= length, go to swap
    slli    t3, t1, 2           # t3 = j * 4
    add     t3, a0, t3          # t3 = address of vec[j]
    lw      t4, 0(t3)           # t4 = vec[j]
    slli    t3, t2, 2           # t3 = best * 4
    add     t3, a0, t3          # t3 = address of vec[best]
    lw      t5, 0(t3)           # t5 = vec[best]
    beqz    a2, descending      # if order == 0, go to descending
    bge     t4, t5, next        # ascending: if vec[j] >= vec[best], keep best
    mv      t2, t1              # best = j
    j       next

descending:
    ble     t4, t5, next        # descending: if vec[j] <= vec[best], keep best
    mv      t2, t1              # best = j

next:
    addi    t1, t1, 1           # j++
    j       inner

swap:
    slli    t3, t0, 2           # t3 = i * 4
    add     t3, a0, t3          # t3 = address of vec[i]
    lw      t4, 0(t3)           # t4 = vec[i]
    slli    t5, t2, 2           # t5 = best * 4
    add     t5, a0, t5          # t5 = address of vec[best]
    lw      t1, 0(t5)           # t1 = vec[best]
    sw      t1, 0(t3)           # vec[i] = vec[best]
    sw      t4, 0(t5)           # vec[best] = old vec[i]
    addi    t0, t0, 1           # i++
    j       outer

done:
    li      a0, 1               # return 1
    ret

fail:
    li      a0, 0               # return 0
    ret
