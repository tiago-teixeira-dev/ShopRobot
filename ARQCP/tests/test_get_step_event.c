#include "asm.h"
#include "unity.h"

int callfunc(int (*f)(int *steps, int n, int index, short int *tindex, short int *penalty),
             int *steps, int n, int index, short int *tindex, short int *penalty);

void test_get_step_event_unpacks_both_values(void)
{
    int steps[16] = {0};
    short int tindex = 9;
    short int penalty = 9;
    steps[2] = 0x0005FFFE;

    int ok = callfunc(get_step_event, steps, 16, 2, &tindex, &penalty);

    TEST_ASSERT_EQUAL_INT(1, ok);
    TEST_ASSERT_EQUAL_INT16(5, tindex);
    TEST_ASSERT_EQUAL_INT16(-2, penalty);
}

void test_get_step_event_invalid_index_sets_both_to_0(void)
{
    int steps[16] = {0};
    short int tindex = 9;
    short int penalty = 9;

    int ok = callfunc(get_step_event, steps, 16, 16, &tindex, &penalty);

    TEST_ASSERT_EQUAL_INT(0, ok);
    TEST_ASSERT_EQUAL_INT16(0, tindex);
    TEST_ASSERT_EQUAL_INT16(0, penalty);
}
