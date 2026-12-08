# int count_robots_in_station(const Robot *robots, int count, const char *station_id) - USAC04 - Carlos Pires
# Robot: station_id at offset 8, 80 bytes per robot (src/robots.h)
    .section .text
    .globl count_robots_in_station

count_robots_in_station:
    li      t0, 0               # t0 = robots found
    beqz    a0, done            # robots == NULL
    beqz    a2, done            # station_id == NULL
    blez    a1, done            # count <= 0

next_robot:
    addi    t1, a0, 8           # t1 = robots[i].station_id
    mv      t2, a2              # t2 = station_id

compare:
    lbu     t3, 0(t1)           # t3 = character of the robot's station
    lbu     t4, 0(t2)           # t4 = character of station_id
    bne     t3, t4, not_same    # different character: other station
    beqz    t3, same            # both ended: same station
    addi    t1, t1, 1
    addi    t2, t2, 1
    j       compare

same:
    addi    t0, t0, 1           # one more robot in the station

not_same:
    addi    a0, a0, 80          # next robot
    addi    a1, a1, -1
    bnez    a1, next_robot

done:
    mv      a0, t0              # return the number of robots
    ret
