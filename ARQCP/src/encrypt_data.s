# int encrypt_data(char* in, unsigned int key, char *out) - NFR12AC01 - Tiago Teixeira
#
# Caesar cipher on the wheel of the 90 printable characters from '!' (33) to 'z' (122).
# Each character moves forward (key % 90) places and goes back to '!' after 'z'.
#
# Parameters: a0 = in (string ending in '\0'), a1 = key, a2 = out (at least as big as in)
# Return:     a0 = 1 if the whole string was encrypted
#             a0 = 0 if out is NULL (nothing is written), or if in is NULL or has a character
#             outside 33..122 (out becomes an empty string)
#
# Leaf function: it only uses a and t registers, so it does not save ra or anything on the stack.
#   t0 = pointer to the current character of in     t1 = pointer to the current place of out
#   t2 = current character, then its position on the wheel
#   t3 = limit of the valid characters (33 and 122), used only for the comparisons
#   t4 = 90 (size of the wheel)                      t5 = key % 90 (the shift)
    .section .text
    .globl encrypt_data

encrypt_data:
    beqz    a2, fail_no_out         # no output: nothing to write
    beqz    a0, fail                # no input: empty output

    li      t4, 90                  # size of the wheel
    remu    t5, a1, t4              # shift = key % 90
    mv      t0, a0
    mv      t1, a2

loop:
    lbu     t2, 0(t0)
    beqz    t2, done                # end of the string

    li      t3, 33
    blt     t2, t3, fail            # below '!'
    li      t3, 122
    bgt     t2, t3, fail            # above 'z'

    addi    t2, t2, -33             # position on the wheel (0..89)
    add     t2, t2, t5              # move forward
    blt     t2, t4, store           # still on the wheel
    sub     t2, t2, t4              # went past the end: go back to the start
store:
    addi    t2, t2, 33              # position back to the character

    sb      t2, 0(t1)
    addi    t0, t0, 1
    addi    t1, t1, 1
    j       loop

done:
    sb      zero, 0(t1)             # end of the output string
    li      a0, 1
    ret

fail:
    sb      zero, 0(a2)             # empty output
fail_no_out:
    li      a0, 0
    ret
