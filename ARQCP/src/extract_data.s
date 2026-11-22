# int extract_data(char *str, int *tvalue, int *hvalue) - NFR12AC09 - João Teixeira
# Parses {"hum":xx, "temp":xx}. As the ARQCP teacher said in the forum (31/10): the two keys can come in
# any order, with extra spaces, and the values can be negative; a decimal value fails.
# Returns 1 and writes both values, or returns 0 and sets both outputs to 0.
#
# Registers: a0 cursor, a1 tvalue, a2 hvalue, a3 pairs read, a4 keys already read (bit 0 hum, bit 1 temp),
#            a5 humidity, a6 temperature, a7 key of the current pair (1 hum, 2 temp),
#            t0 current char, t1 constant, t2 number, t3 sign, t4 '0', t5 '9', t6 return address of skip_ws.
    .section .text
    .globl extract_data

extract_data:
    beqz    a1, pointer_fail      # tvalue must be writable
    beqz    a2, pointer_fail      # hvalue must be writable
    sw      zero, 0(a1)           # both outputs are 0 in every failure path
    sw      zero, 0(a2)
    beqz    a0, return_0          # str must not be NULL
    li      a3, 0
    li      a4, 0
    li      a5, 0
    li      a6, 0

    jal     t6, skip_ws
    lbu     t0, 0(a0)
    li      t1, '{'
    bne     t0, t1, fail
    addi    a0, a0, 1

pair:
    jal     t6, skip_ws
    lbu     t0, 0(a0)
    li      t1, '"'
    bne     t0, t1, fail
    addi    a0, a0, 1
    lbu     t0, 0(a0)             # first letter of the key
    li      t1, 'h'
    beq     t0, t1, key_hum
    li      t1, 't'
    bne     t0, t1, fail
    lbu     t0, 1(a0)             # "temp"
    li      t1, 'e'
    bne     t0, t1, fail
    lbu     t0, 2(a0)
    li      t1, 'm'
    bne     t0, t1, fail
    lbu     t0, 3(a0)
    li      t1, 'p'
    bne     t0, t1, fail
    addi    a0, a0, 4
    li      a7, 2
    j       key_end

key_hum:
    lbu     t0, 1(a0)             # "hum"
    li      t1, 'u'
    bne     t0, t1, fail
    lbu     t0, 2(a0)
    li      t1, 'm'
    bne     t0, t1, fail
    addi    a0, a0, 3
    li      a7, 1

key_end:
    and     t0, a4, a7            # the same key twice fails
    bnez    t0, fail
    or      a4, a4, a7
    lbu     t0, 0(a0)
    li      t1, '"'
    bne     t0, t1, fail
    addi    a0, a0, 1
    jal     t6, skip_ws
    lbu     t0, 0(a0)
    li      t1, ':'
    bne     t0, t1, fail
    addi    a0, a0, 1
    jal     t6, skip_ws

    li      t3, 1                 # sign, positive by default
    lbu     t0, 0(a0)
    li      t1, '-'
    bne     t0, t1, first_digit
    li      t3, -1
    addi    a0, a0, 1

first_digit:
    li      t4, '0'
    li      t5, '9'
    lbu     t0, 0(a0)
    bltu    t0, t4, fail          # at least one digit
    bgtu    t0, t5, fail
    li      t2, 0

digits:
    lbu     t0, 0(a0)
    bltu    t0, t4, digits_done
    bgtu    t0, t5, digits_done
    addi    t0, t0, -48
    li      t1, 10
    mul     t2, t2, t1
    add     t2, t2, t0
    addi    a0, a0, 1
    j       digits

digits_done:
    mul     t2, t2, t3
    li      t1, 1
    bne     a7, t1, store_temp
    mv      a5, t2                # humidity
    j       value_done

store_temp:
    mv      a6, t2                # temperature

value_done:
    jal     t6, skip_ws
    lbu     t0, 0(a0)             # after the value: "," or "}" (a decimal point fails here)
    addi    a3, a3, 1
    li      t1, 2
    beq     a3, t1, last_pair
    li      t1, ','
    bne     t0, t1, fail
    addi    a0, a0, 1
    j       pair

last_pair:
    li      t1, '}'
    bne     t0, t1, fail
    addi    a0, a0, 1
    jal     t6, skip_ws
    lbu     t0, 0(a0)
    bnez    t0, fail              # nothing after the closing brace
    sw      a6, 0(a1)             # the outputs are written only after the whole string is valid
    sw      a5, 0(a2)
    li      a0, 1
    ret

# skips spaces, tabs and line breaks; returns with jr t6 (a leaf routine, ra is not used)
skip_ws:
    lbu     t0, 0(a0)
    li      t1, ' '
    beq     t0, t1, ws_next
    li      t1, 9
    beq     t0, t1, ws_next
    li      t1, 10
    beq     t0, t1, ws_next
    li      t1, 13
    bne     t0, t1, ws_done
ws_next:
    addi    a0, a0, 1
    j       skip_ws
ws_done:
    jr      t6

pointer_fail:
    li      a0, 0
    ret
fail:
    sw      zero, 0(a1)           # reset both outputs, also after a partial parse
    sw      zero, 0(a2)
return_0:
    li      a0, 0
    ret
