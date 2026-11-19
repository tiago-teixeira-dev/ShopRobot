#include "asm.h"
#include "unity.h"

int callfunc(int (*f)(int *vec, int length, char order), int *vec, int length, char order);

void test_sort_array_ascending(void)
{
    int vec[] = {5, 1, 4, 2, 3};
    int expected[] = {1, 2, 3, 4, 5};

    TEST_ASSERT_EQUAL_INT(1, callfunc(sort_array, vec, 5, 1));
    TEST_ASSERT_EQUAL_INT_ARRAY(expected, vec, 5);
}

void test_sort_array_descending(void)
{
    int vec[] = {5, 1, 4, 2, 3};
    int expected[] = {5, 4, 3, 2, 1};

    TEST_ASSERT_EQUAL_INT(1, callfunc(sort_array, vec, 5, 0));
    TEST_ASSERT_EQUAL_INT_ARRAY(expected, vec, 5);
}

void test_sort_array_keeps_sorted_and_duplicate_values(void)
{
    int vec[] = {1, 2, 2, 3, 3, 3};
    int expected[] = {1, 2, 2, 3, 3, 3};

    TEST_ASSERT_EQUAL_INT(1, callfunc(sort_array, vec, 6, 1));
    TEST_ASSERT_EQUAL_INT_ARRAY(expected, vec, 6);
}

void test_sort_array_orders_negative_values(void)
{
    int vec[] = {3, -7, 0, -1, 10};
    int expected[] = {-7, -1, 0, 3, 10};

    TEST_ASSERT_EQUAL_INT(1, callfunc(sort_array, vec, 5, 1));
    TEST_ASSERT_EQUAL_INT_ARRAY(expected, vec, 5);
}

void test_sort_array_single_element_returns_1(void)
{
    int vec[] = {42};

    TEST_ASSERT_EQUAL_INT(1, callfunc(sort_array, vec, 1, 1));
    TEST_ASSERT_EQUAL_INT(42, vec[0]);
}

void test_sort_array_length_0_returns_0(void)
{
    int vec[] = {2, 1};

    TEST_ASSERT_EQUAL_INT(0, callfunc(sort_array, vec, 0, 1));
    TEST_ASSERT_EQUAL_INT(2, vec[0]);
    TEST_ASSERT_EQUAL_INT(1, vec[1]);
}

void test_sort_array_negative_length_returns_0(void)
{
    int vec[] = {2, 1};

    TEST_ASSERT_EQUAL_INT(0, callfunc(sort_array, vec, -3, 1));
    TEST_ASSERT_EQUAL_INT(2, vec[0]);
    TEST_ASSERT_EQUAL_INT(1, vec[1]);
}

void test_sort_array_null_vector_returns_0(void)
{
    TEST_ASSERT_EQUAL_INT(0, callfunc(sort_array, NULL, 3, 1));
}

void test_sort_array_invalid_order_returns_0_and_keeps_the_array(void)
{
    int vec[] = {3, 1, 2};

    TEST_ASSERT_EQUAL_INT(0, callfunc(sort_array, vec, 3, 2));
    TEST_ASSERT_EQUAL_INT(3, vec[0]);
    TEST_ASSERT_EQUAL_INT(1, vec[1]);
    TEST_ASSERT_EQUAL_INT(2, vec[2]);
}
