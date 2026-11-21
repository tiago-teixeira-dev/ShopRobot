#include <stddef.h>
#include "asm.h"
#include "unity.h"

/* signature of the function under test, with callfunc's function pointer first */
int callfunc(int (*f)(char *table[TABLE_SIZE], int n, int *index, char *event),
             char *table[TABLE_SIZE], int n, int *index, char *event);

void test_insert_event_stores_the_event_and_moves_the_index(void)
{
    char *table[TABLE_SIZE] = {NULL};
    char event[] = "robot started";
    int index = 0;

    int ok = callfunc(insert_event, table, TABLE_SIZE, &index, event);

    TEST_ASSERT_EQUAL_INT(1, ok);
    TEST_ASSERT_EQUAL_PTR(event, table[0]);
    TEST_ASSERT_EQUAL_STRING("robot started", table[0]);
    TEST_ASSERT_EQUAL_INT(1, index);
}

void test_insert_event_fills_the_entries_in_order(void)
{
    char *table[TABLE_SIZE] = {NULL};
    char first[] = "first";
    char second[] = "second";
    char third[] = "third";
    int index = 0;

    callfunc(insert_event, table, TABLE_SIZE, &index, first);
    callfunc(insert_event, table, TABLE_SIZE, &index, second);
    callfunc(insert_event, table, TABLE_SIZE, &index, third);

    TEST_ASSERT_EQUAL_STRING("first", table[0]);
    TEST_ASSERT_EQUAL_STRING("second", table[1]);
    TEST_ASSERT_EQUAL_STRING("third", table[2]);
    TEST_ASSERT_NULL(table[3]);
    TEST_ASSERT_EQUAL_INT(3, index);
}

void test_insert_event_last_free_entry(void)
{
    char *table[TABLE_SIZE] = {NULL};
    char event[] = "last";
    int index = TABLE_SIZE - 1;

    int ok = callfunc(insert_event, table, TABLE_SIZE, &index, event);

    TEST_ASSERT_EQUAL_INT(1, ok);
    TEST_ASSERT_EQUAL_PTR(event, table[TABLE_SIZE - 1]);
    TEST_ASSERT_EQUAL_INT(TABLE_SIZE, index);
}

void test_insert_event_returns_0_when_full(void)
{
    char *table[TABLE_SIZE] = {NULL};
    char event[] = "no room";
    int index = TABLE_SIZE;

    int ok = callfunc(insert_event, table, TABLE_SIZE, &index, event);

    TEST_ASSERT_EQUAL_INT(0, ok);
    TEST_ASSERT_EQUAL_INT(TABLE_SIZE, index);
}

void test_insert_event_uses_n_as_the_capacity(void)
{
    char *table[TABLE_SIZE] = {NULL};
    char event[] = "event";
    int index = 0;

    int first = callfunc(insert_event, table, 2, &index, event);
    int second = callfunc(insert_event, table, 2, &index, event);
    int third = callfunc(insert_event, table, 2, &index, event);

    TEST_ASSERT_EQUAL_INT(1, first);
    TEST_ASSERT_EQUAL_INT(1, second);
    TEST_ASSERT_EQUAL_INT(0, third);
    TEST_ASSERT_NULL(table[2]);
    TEST_ASSERT_EQUAL_INT(2, index);
}

void test_insert_event_negative_index_returns_0(void)
{
    char *table[TABLE_SIZE] = {NULL};
    char event[] = "event";
    int index = -1;

    int ok = callfunc(insert_event, table, TABLE_SIZE, &index, event);

    TEST_ASSERT_EQUAL_INT(0, ok);
    TEST_ASSERT_EQUAL_INT(-1, index);
}

void test_insert_event_n_out_of_range_returns_0(void)
{
    char *table[TABLE_SIZE] = {NULL};
    char event[] = "event";
    int index = 0;

    int zero = callfunc(insert_event, table, 0, &index, event);
    int too_big = callfunc(insert_event, table, TABLE_SIZE + 1, &index, event);

    TEST_ASSERT_EQUAL_INT(0, zero);
    TEST_ASSERT_EQUAL_INT(0, too_big);
    TEST_ASSERT_NULL(table[0]);
    TEST_ASSERT_EQUAL_INT(0, index);
}

void test_insert_event_null_pointer_returns_0(void)
{
    char *table[TABLE_SIZE] = {NULL};
    char event[] = "event";
    int index = 0;

    TEST_ASSERT_EQUAL_INT(0, callfunc(insert_event, NULL, TABLE_SIZE, &index, event));
    TEST_ASSERT_EQUAL_INT(0, callfunc(insert_event, table, TABLE_SIZE, NULL, event));
    TEST_ASSERT_EQUAL_INT(0, callfunc(insert_event, table, TABLE_SIZE, &index, NULL));
    TEST_ASSERT_NULL(table[0]);
    TEST_ASSERT_EQUAL_INT(0, index);
}
