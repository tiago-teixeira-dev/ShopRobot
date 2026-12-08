# int update_battery(BatteryUse *use) - USAC08 AC7 - João Teixeira
#
# typedef struct {
#     int charge;            offset 0   battery units (100% = 28 800 000)
#     int moving_seconds;    offset 4
#     int stopped_seconds;   offset 8
#     int factor_percent;    offset 12  100 regular, 110 refrigerated, 120 out of range
# } BatteryUse;
#
# At 100% a robot works 8 hours: 28 800 s * 1000 units per second = 28 800 000 units.
# Stopped it uses 40% less: 600 units per second.
# cost = (moving * 1000 + stopped * 600) * factor / 100 = (moving * 10 + stopped * 6) * factor,
# exact in integers. At 120% one second moving costs 1200 units, so 32 bits hold up to ~1.79 million
# seconds (~20 days) in one update; the C side (trip_sim.c) never passes more than 24 h.
# charge = charge - cost, never below 0. Returns 1 if charge > 0, otherwise 0.
# NULL or a negative value: returns 0 and changes nothing.
#
# Leaf function: only a0 and t0 to t3 are used, so no register has to be saved.

    .equ    CHARGE, 0
    .equ    MOVING, 4
    .equ    STOPPED, 8
    .equ    FACTOR, 12
    .equ    MOVING_RATE, 10     # 1000 units per second / 100 (factor in percent)
    .equ    STOPPED_RATE, 6     # 600 units per second / 100 (40% less)

    .section .text
    .globl update_battery

update_battery:
    beqz    a0, invalid             # if (use == NULL) return 0;
    lw      t0, MOVING(a0)          # t0 = use->moving_seconds;
    lw      t1, STOPPED(a0)         # t1 = use->stopped_seconds;
    lw      t2, FACTOR(a0)          # t2 = use->factor_percent;
    bltz    t0, invalid             # a negative value is refused
    bltz    t1, invalid
    bltz    t2, invalid

    li      t3, MOVING_RATE
    mul     t0, t0, t3              # t0 = moving * 10;
    li      t3, STOPPED_RATE
    mul     t1, t1, t3              # t1 = stopped * 6;
    add     t0, t0, t1              # t0 = moving * 10 + stopped * 6;
    mul     t0, t0, t2              # t0 = cost = t0 * factor;

    lw      t1, CHARGE(a0)          # t1 = use->charge;
    sub     t1, t1, t0              # t1 = charge - cost;
    bgez    t1, store               # if (t1 >= 0) goto store;
    li      t1, 0                   # the charge never goes below 0

store:
    sw      t1, CHARGE(a0)          # use->charge = t1;
    sgtz    a0, t1                  # return t1 > 0;
    ret

invalid:
    li      a0, 0                   # return 0;
    ret
