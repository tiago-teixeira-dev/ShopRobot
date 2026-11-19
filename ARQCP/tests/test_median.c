#include "asm.h"
#include "unity.h"

int callfunc(int (*f)(int *vec, int length, int *me), int *vec, int length, int *me);

void test_median_odd_length(void)
{
    int vec[] = {9, 1, 5, 3, 7};
    int me = 0;

    TEST_ASSERT_EQUAL_INT(1, callfunc(median, vec, 5, &me));
    TEST_ASSERT_EQUAL_INT(5, me);
}

void test_median_even_length_averages_the_two_middle_values(void)
{
    int vec[] = {10, 2, 8, 4};
    int me = 0;

    TEST_ASSERT_EQUAL_INT(1, callfunc(median, vec, 4, &me));
    TEST_ASSERT_EQUAL_INT(6, me);
}

void test_median_sorts_the_array_in_place(void)
{
    int vec[] = {9, 1, 5, 3, 7};
    int expected[] = {1, 3, 5, 7, 9};
    int me = 0;

    TEST_ASSERT_EQUAL_INT(1, callfunc(median, vec, 5, &me));
    TEST_ASSERT_EQUAL_INT_ARRAY(expected, vec, 5);
}

void test_median_single_element(void)
{
    int vec[] = {42};
    int me = 0;

    TEST_ASSERT_EQUAL_INT(1, callfunc(median, vec, 1, &me));
    TEST_ASSERT_EQUAL_INT(42, me);
}

void test_median_length_0_returns_0_and_keeps_me(void)
{
    int vec[] = {2, 1};
    int me = 99;

    TEST_ASSERT_EQUAL_INT(0, callfunc(median, vec, 0, &me));
    TEST_ASSERT_EQUAL_INT(99, me);
}

void test_median_negative_length_returns_0(void)
{
    int vec[] = {2, 1};
    int me = 99;

    TEST_ASSERT_EQUAL_INT(0, callfunc(median, vec, -2, &me));
    TEST_ASSERT_EQUAL_INT(99, me);
}

void test_median_null_pointer_returns_0(void)
{
    int vec[] = {2, 1};
    int me = 99;

    TEST_ASSERT_EQUAL_INT(0, callfunc(median, NULL, 2, &me));
    TEST_ASSERT_EQUAL_INT(99, me);
    TEST_ASSERT_EQUAL_INT(0, callfunc(median, vec, 2, NULL));
}
