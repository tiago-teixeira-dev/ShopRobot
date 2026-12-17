# int trim_string(char *str) - NFR12AC12 - Tiago Teixeira
#
# Cleans the spaces of a string, in place: removes the spaces (and tabs) at the start and at the end
# and keeps only one space between words (a tab between words becomes one space).
#
# Parameter: a0 = str (string ending in '\0'; it is changed)
# Return:    a0 = number of spaces and tabs removed (0 if str is NULL)
#
# Leaf function: it only uses a and t registers (a1 holds the tab), so it does not save ra or anything on the stack.
# The string is read with t0 and written with t1 (t1 never goes ahead of t0).
#   t0 = pointer to read      t1 = pointer to write      t6 = current character
#   t2 = spaces counted (at the end: spaces removed)
#   t3 = 1 if there is a space waiting between two words
#   t4 = 32 (space)           t5 = 1 after the first letter was seen
    .section .text
    .globl trim_string

trim_string:
    beqz    a0, null_string
    mv      t0, a0
    mv      t1, a0
    li      t2, 0                   # spaces counted
    li      t3, 0                   # 1 if there is a space waiting between words
    li      t4, ' '                 # 32
    li      t5, 0                   # 1 after the first letter
    li      a1, 9                   # tab (counts as a space)

loop:
    lbu     t6, 0(t0)
    beqz    t6, end
    addi    t0, t0, 1
    beq     t6, t4, is_space
    bne     t6, a1, not_space
is_space:
    addi    t2, t2, 1               # count the space
    beqz    t5, loop                # space at the start: skipped
    li      t3, 1                   # space after a word: waits for the next letter
    j       loop

not_space:
    beqz    t3, write
    sb      t4, 0(t1)               # keep one space between the words
    addi    t1, t1, 1
    addi    t2, t2, -1              # this space was kept, not removed
    li      t3, 0
write:
    sb      t6, 0(t1)
    addi    t1, t1, 1
    li      t5, 1
    j       loop

end:
    sb      zero, 0(t1)             # spaces at the end are left out
    mv      a0, t2
    ret

null_string:
    li      a0, 0
    ret
