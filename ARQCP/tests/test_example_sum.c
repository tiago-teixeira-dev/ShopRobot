/*
 * Tests of example_sum (NFR12, #223): they only prove that the build, Unity and callfunc.s work.
 * example_sum is not one of the twelve NFR12 functions.
 *
 * Every call goes through callfunc (tests/callfunc.s), which calls the function and checks that it
 * respects the RISC-V register convention (it stops the program with code 33 otherwise).
 */
#include <limits.h>

#include "asm.h"
#include "unity.h"

/* callfunc calls f with the arguments that follow it (up to 7). Declared with the signature of the function under test. */
int callfunc(int (*f)(int a, int b), int a, int b);

/* Success case: two positive numbers. */
void test_example_sum_positive(void)
{
    TEST_ASSERT_EQUAL_INT(5, callfunc(example_sum, 2, 3));
}

/* Edge case: the largest int plus one wraps around to the smallest int (the RV32 add instruction does not trap). */
void test_example_sum_overflow_wraps(void)
{
    TEST_ASSERT_EQUAL_INT(INT_MIN, callfunc(example_sum, INT_MAX, 1));
}
