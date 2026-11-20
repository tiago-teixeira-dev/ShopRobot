# int extract_data(char *str, int *tvalue, int *hvalue) - NFR12AC09
# Parse the exact sensor format {"hum":N, "temp":M}; temperature may be negative.
    .section .text
    .globl extract_data

extract_data:
    beqz    a1, pointer_fail      # tvalue must be writable
    beqz    a2, pointer_fail      # hvalue must be writable
    sw      zero, 0(a1)           # initialize temperature output for every failure path
    sw      zero, 0(a2)           # initialize humidity output for every failure path
    mv      t6, a1                # save tvalue pointer
    mv      a7, a2                # save hvalue pointer
    beqz    a0, fail              # str must not be NULL
    mv      t0, a0                # parser cursor

    li      t1, '{'
    lbu     t2, 0(t0)
    bne     t2, t1, fail
    addi    t0, t0, 1
    li      t1, '"'
    lbu     t2, 0(t0)
    bne     t2, t1, fail
    addi    t0, t0, 1
    li      t1, 'h'
    lbu     t2, 0(t0)
    bne     t2, t1, fail
    addi    t0, t0, 1
    li      t1, 'u'
    lbu     t2, 0(t0)
    bne     t2, t1, fail
    addi    t0, t0, 1
    li      t1, 'm'
    lbu     t2, 0(t0)
    bne     t2, t1, fail
    addi    t0, t0, 1
    li      t1, '"'
    lbu     t2, 0(t0)
    bne     t2, t1, fail
    addi    t0, t0, 1
    li      t1, ':'
    lbu     t2, 0(t0)
    bne     t2, t1, fail
    addi    t0, t0, 1
    li      t3, 0                 # humidity accumulator
    li      t4, '0'
    li      t5, '9'
    lbu     t2, 0(t0)
    bltu    t2, t4, fail
    bgtu    t2, t5, fail

hum_digits:
    lbu     t2, 0(t0)
    bltu    t2, t4, hum_done
    bgtu    t2, t5, hum_done
    addi    t2, t2, -48
    li      a4, 10
    mul     t3, t3, a4
    add     t3, t3, t2
    addi    t0, t0, 1
    j       hum_digits

hum_done:
    sw      t3, 0(a7)            # commit parsed humidity
    li      t1, ','
    bne     t2, t1, fail
    addi    t0, t0, 1
    li      t1, ' '
    lbu     t2, 0(t0)
    bne     t2, t1, fail
    addi    t0, t0, 1
    li      t1, '"'
    lbu     t2, 0(t0)
    bne     t2, t1, fail
    addi    t0, t0, 1
    li      t1, 't'
    lbu     t2, 0(t0)
    bne     t2, t1, fail
    addi    t0, t0, 1
    li      t1, 'e'
    lbu     t2, 0(t0)
    bne     t2, t1, fail
    addi    t0, t0, 1
    li      t1, 'm'
    lbu     t2, 0(t0)
    bne     t2, t1, fail
    addi    t0, t0, 1
    li      t1, 'p'
    lbu     t2, 0(t0)
    bne     t2, t1, fail
    addi    t0, t0, 1
    li      t1, '"'
    lbu     t2, 0(t0)
    bne     t2, t1, fail
    addi    t0, t0, 1
    li      t1, ':'
    lbu     t2, 0(t0)
    bne     t2, t1, fail
    addi    t0, t0, 1
    li      t3, 1                 # temperature sign, default positive
    li      t1, '-'
    lbu     t2, 0(t0)
    bne     t2, t1, temp_first_digit
    li      t3, -1
    addi    t0, t0, 1

temp_first_digit:
    li      t4, '0'
    li      t5, '9'
    lbu     t2, 0(t0)
    bltu    t2, t4, fail
    bgtu    t2, t5, fail
    li      a5, 0                 # temperature magnitude accumulator

temp_digits:
    lbu     t2, 0(t0)
    bltu    t2, t4, temp_done
    bgtu    t2, t5, temp_done
    addi    t2, t2, -48
    li      a4, 10
    mul     a5, a5, a4
    add     a5, a5, t2
    addi    t0, t0, 1
    j       temp_digits

temp_done:
    li      t1, '}'
    bne     t2, t1, fail
    addi    t0, t0, 1
    lbu     t2, 0(t0)
    bnez    t2, fail
    mul     a5, a5, t3
    sw      a5, 0(t6)             # commit temperature only after full validation
    li      a0, 1
    ret

pointer_fail:
    li      a0, 0
    ret
fail:
    sw      zero, 0(t6)           # reset both outputs, including partial parse failures
    sw      zero, 0(a7)
    li      a0, 0
    ret
