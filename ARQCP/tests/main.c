/*
 * Runs every unit test of NFR12 (#223).
 *
 * To add the test of a new function: declare its test functions below, in the section of its
 * test_<function>.c file, and add one RUN_TEST line for each of them in main.
 */
#include "unity.h"

/* Unity calls these before and after each test; they are not needed yet. */
void setUp(void) {}
void tearDown(void) {}

/* test_example_sum.c */
void test_example_sum_positive(void);
void test_example_sum_overflow_wraps(void);

int main(void)
{
    UNITY_BEGIN();

    /* test_example_sum.c */
    RUN_TEST(test_example_sum_positive);
    RUN_TEST(test_example_sum_overflow_wraps);

    return UNITY_END();
}
