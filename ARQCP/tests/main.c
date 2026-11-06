#include "unity.h"

// Unity calls these before and after each test;
void setUp(void) {}
void tearDown(void) {}

// test_example_sum.c
void test_example_sum_positive(void);
void test_example_sum_overflow_wraps(void);

// test_get_step_event.c
void test_get_step_event_unpacks_both_values(void);
void test_get_step_event_invalid_index_sets_both_to_0(void);

// test_insert_step_event.c
void test_insert_step_event_packs_tindex_and_penalty(void);
void test_insert_step_event_keeps_a_negative_penalty_in_16_bits(void);
void test_insert_step_event_returns_0_when_full(void);

int main(void)
{
    UNITY_BEGIN();

    // test_example_sum.c
    RUN_TEST(test_example_sum_positive);
    RUN_TEST(test_example_sum_overflow_wraps);

    // test_get_step_event.c
    RUN_TEST(test_get_step_event_unpacks_both_values);
    RUN_TEST(test_get_step_event_invalid_index_sets_both_to_0);

    // test_insert_step_event.c
    RUN_TEST(test_insert_step_event_packs_tindex_and_penalty);
    RUN_TEST(test_insert_step_event_keeps_a_negative_penalty_in_16_bits);
    RUN_TEST(test_insert_step_event_returns_0_when_full);

    return UNITY_END();
}
