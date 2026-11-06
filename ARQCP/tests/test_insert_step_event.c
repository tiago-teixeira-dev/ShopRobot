#include "asm.h"
#include "unity.h"

int callfunc(int (*f)(int *steps, int n, int *index, short int tindex, short int penalty),
             int *steps, int n, int *index, short int tindex, short int penalty);

void test_insert_step_event_packs_tindex_and_penalty(void)
{
    int steps[16] = {0};
    int index = 0;

    int ok = callfunc(insert_step_event, steps, 16, &index, 3, 7);

    TEST_ASSERT_EQUAL_INT(1, ok);
    TEST_ASSERT_EQUAL_HEX32(0x00030007, steps[0]);
    TEST_ASSERT_EQUAL_INT(1, index);
}

void test_insert_step_event_keeps_a_negative_penalty_in_16_bits(void)
{
    int steps[16] = {0};
    int index = 0;

    callfunc(insert_step_event, steps, 16, &index, 1, -1);

    TEST_ASSERT_EQUAL_HEX32(0x0001FFFF, steps[0]);
}

void test_insert_step_event_returns_0_when_full(void)
{
    int steps[16] = {0};
    int index = 16;

    int ok = callfunc(insert_step_event, steps, 16, &index, 1, 1);

    TEST_ASSERT_EQUAL_INT(0, ok);
    TEST_ASSERT_EQUAL_INT(16, index);
}
