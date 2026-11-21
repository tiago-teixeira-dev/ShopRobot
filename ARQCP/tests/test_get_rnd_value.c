#include "asm.h"
#include "unity.h"

/* signature of the function under test, with callfunc's function pointer first */
unsigned char callfunc(unsigned char (*f)(void));

#define CALLS 1000

void test_get_rnd_value_is_between_0_and_15(void)
{
    for (int i = 0; i < CALLS; i++) {
        unsigned char value = callfunc(get_rnd_value);

        TEST_ASSERT_LESS_OR_EQUAL_UINT8(15, value);
    }
}

void test_get_rnd_value_changes_between_calls(void)
{
    int seen[16] = {0};
    int different = 0;

    for (int i = 0; i < CALLS; i++) {
        unsigned char value = callfunc(get_rnd_value) & 0x0F;
        if (!seen[value]) {
            seen[value] = 1;
            different++;
        }
    }

    /* the cycle counter keeps moving, so its four lowest bits do not stay the same */
    TEST_ASSERT_GREATER_OR_EQUAL_INT(2, different);
}
