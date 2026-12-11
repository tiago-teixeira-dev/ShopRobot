# USAC01 - Global event table (§5.2.6.1) - Gonçalo Leite
#
# char *event_table[TABLE_SIZE];   room for 50 events, one pointer (4 bytes in RV32) each
# int event_count;                 filled entries = next free entry (the index of insert_event)
#
# Both start at zero (.bss): an empty table where every entry is NULL.
# They are filled and emptied from C (src/events.c) with insert_event and free.

    .equ    TABLE_SIZE, 50          # the same value as in asm.h

    .section .bss

    .globl  event_table
    .align  2                       # aligned to 4 bytes, like any pointer
event_table:
    .space  TABLE_SIZE * 4          # 50 pointers * 4 bytes = 200 bytes

    .globl  event_count
    .align  2
event_count:
    .space  4                       # one int
