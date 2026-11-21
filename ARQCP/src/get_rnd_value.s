# unsigned char get_rnd_value()
# NFR12AC07 - Gonçalo Leite
#
# Reads the cycle control and status register (CSR), the number of clock cycles
# since the processor started, and returns its four least significant bits (0 to 15).
# The counter changes every cycle, so the value is different from call to call.

    .equ    LOW_4_BITS, 0x0F    # mask 0000 1111

    .section .text
    .globl get_rnd_value

get_rnd_value:
    rdcycle a0                  # a0 = cycle CSR (csrr a0, cycle);
    andi    a0, a0, LOW_4_BITS  # a0 = a0 & 0x0F;   (0 to 15)
    ret                         # return a0;
