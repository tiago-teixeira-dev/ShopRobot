#include <stddef.h>
#include "asm.h"
#include "unity.h"

/* signature of the function under test, with callfunc's function pointer first */
char *callfunc(char *(*f)(char *table[TABLE_SIZE], int n, int index),
               char *table[TABLE_SIZE], int n, int index);

void test_get_event_returns_the_pointer_of_the_entry(void)
{
    char *table[TABLE_SIZE] = {NULL};
    char first[] = "robot started";
    char second[] = "order delivered";
    table[0] = first;
    table[1] = second;

    char *event = callfunc(get_event, table, TABLE_SIZE, 1);

    TEST_ASSERT_EQUAL_PTR(second, event);
    TEST_ASSERT_EQUAL_STRING("order delivered", event);
}

void test_get_event_first_and_last_entry(void)
{
    char *table[TABLE_SIZE] = {NULL};
    char first[] = "first";
    char last[] = "last";
    table[0] = first;
    table[TABLE_SIZE - 1] = last;

    TEST_ASSERT_EQUAL_PTR(first, callfunc(get_event, table, TABLE_SIZE, 0));
    TEST_ASSERT_EQUAL_PTR(last, callfunc(get_event, table, TABLE_SIZE, TABLE_SIZE - 1));
}

void test_get_event_reads_what_insert_event_saved(void)
{
    char *table[TABLE_SIZE] = {NULL};
    char first[] = "first";
    char second[] = "second";
    char third[] = "third";
    int index = 0;
    insert_event(table, TABLE_SIZE, &index, first);
    insert_event(table, TABLE_SIZE, &index, second);
    insert_event(table, TABLE_SIZE, &index, third);

    TEST_ASSERT_EQUAL_STRING("first", callfunc(get_event, table, TABLE_SIZE, 0));
    TEST_ASSERT_EQUAL_STRING("second", callfunc(get_event, table, TABLE_SIZE, 1));
    TEST_ASSERT_EQUAL_STRING("third", callfunc(get_event, table, TABLE_SIZE, 2));
}

void test_get_event_free_entry_returns_null(void)
{
    char *table[TABLE_SIZE] = {NULL};
    char event[] = "event";
    table[0] = event;

    TEST_ASSERT_NULL(callfunc(get_event, table, TABLE_SIZE, 1));
}

void test_get_event_index_n_or_more_returns_null(void)
{
    char *table[TABLE_SIZE] = {NULL};
    char event[] = "event";
    for (int i = 0; i < TABLE_SIZE; i++) {
        table[i] = event;
    }

    TEST_ASSERT_NULL(callfunc(get_event, table, TABLE_SIZE, TABLE_SIZE));
    TEST_ASSERT_NULL(callfunc(get_event, table, TABLE_SIZE, TABLE_SIZE + 10));
}

void test_get_event_uses_n_as_the_length(void)
{
    char *table[TABLE_SIZE] = {NULL};
    char event[] = "event";
    for (int i = 0; i < TABLE_SIZE; i++) {
        table[i] = event;
    }

    TEST_ASSERT_EQUAL_PTR(event, callfunc(get_event, table, 2, 1));
    TEST_ASSERT_NULL(callfunc(get_event, table, 2, 2));
}

void test_get_event_negative_index_returns_null(void)
{
    char *table[TABLE_SIZE] = {NULL};
    char event[] = "event";
    table[0] = event;

    TEST_ASSERT_NULL(callfunc(get_event, table, TABLE_SIZE, -1));
}

void test_get_event_n_out_of_range_returns_null(void)
{
    char *table[TABLE_SIZE] = {NULL};
    char event[] = "event";
    table[0] = event;

    TEST_ASSERT_NULL(callfunc(get_event, table, 0, 0));
    TEST_ASSERT_NULL(callfunc(get_event, table, TABLE_SIZE + 1, 0));
}

void test_get_event_null_table_returns_null(void)
{
    TEST_ASSERT_NULL(callfunc(get_event, NULL, TABLE_SIZE, 0));
}
