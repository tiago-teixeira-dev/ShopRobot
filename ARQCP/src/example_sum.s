    .section .text
    .global example_sum

example_sum:
    add     a0, a0, a1          # a0 = a + b (result returned in a0)
    ret
