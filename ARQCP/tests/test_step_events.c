#include <stdlib.h>
#include <string.h>
#include "asm.h"
#include "unity.h"
#include "../src/step_events.h"

/* USAC02 - unit tests of the step event tables - Carlos Pires */

/* event table of USAC01 used only by these tests (same indexes as step_events.h) */
static char *test_events[TABLE_SIZE] = {
    "Nothing", "Crash", "Delay", "Flat tire", "Hardware failure",
    "Out-of-service elevator", "Obstacle", "Order not ready",
    "Customer not at the spot", "Elevator full"
};
#define TEST_EVENTS_COUNT 10

/* Unpacks one entry with get_step_event */
static void entry(StepEventTable *t, int i, short *tindex, short *penalty)
{
    TEST_ASSERT_EQUAL_INT(1, get_step_event(t->events, STEP_EVENTS_SIZE, i, tindex, penalty));
}

/* Checks that a table of the given type has every event of the list */
static void assert_has_events(StepTableType type, const short *expected, int n_expected)
{
    int n = 0;
    StepEventTable *tables = create_step_event_tables(&n);
    StepEventTable *t = find_step_event_table(tables, n, type);
    TEST_ASSERT_NOT_NULL(t);
    for (int i = 0; i < n_expected; i++) {
        TEST_ASSERT_TRUE_MESSAGE(count_step_event(t, expected[i]) > 0, test_events[expected[i]]);
    }
    free_step_event_tables(tables, n);
}

/* AC1 - every table has an identifier, a description and 16 entries */
void test_step_events_each_table_has_id_description_and_16_entries(void)
{
    int n = 0;
    StepEventTable *tables = create_step_event_tables(&n);

    TEST_ASSERT_NOT_NULL(tables);
    TEST_ASSERT_EQUAL_INT(STEP_TABLES_COUNT, n);
    for (int i = 0; i < n; i++) {
        TEST_ASSERT_TRUE(tables[i].id > 0);
        TEST_ASSERT_NOT_NULL(tables[i].description);
        TEST_ASSERT_TRUE(strlen(tables[i].description) > 0);
        TEST_ASSERT_NOT_NULL(tables[i].events);
        for (int j = i + 1; j < n; j++) {
            TEST_ASSERT_NOT_EQUAL(tables[i].id, tables[j].id);
        }
    }
    free_step_event_tables(tables, n);
}

/* AC1 - every entry points to an event of the event table */
void test_step_events_every_entry_is_an_event_of_the_event_table(void)
{
    int n = 0;
    StepEventTable *tables = create_step_event_tables(&n);
    short tindex;
    short penalty;

    for (int i = 0; i < n; i++) {
        for (int e = 0; e < STEP_EVENTS_SIZE; e++) {
            entry(&tables[i], e, &tindex, &penalty);
            TEST_ASSERT_TRUE(tindex >= 0 && tindex < TEST_EVENTS_COUNT);
        }
    }
    free_step_event_tables(tables, n);
}

/* AC1 - penalties follow §5.2.6.3: Nothing 0, immobilising events < 0, the others > 0 */
void test_step_events_penalties_match_the_kind_of_event(void)
{
    int n = 0;
    StepEventTable *tables = create_step_event_tables(&n);
    short tindex;
    short penalty;

    for (int i = 0; i < n; i++) {
        for (int e = 0; e < STEP_EVENTS_SIZE; e++) {
            entry(&tables[i], e, &tindex, &penalty);
            if (tindex == EVENT_NOTHING) {
                TEST_ASSERT_EQUAL_INT16(0, penalty);
            } else if (tindex == EVENT_CRASH || tindex == EVENT_FLAT_TIRE
                       || tindex == EVENT_HARDWARE_FAILURE) {
                TEST_ASSERT_EQUAL_INT16(PENALTY_IMMOBILISED, penalty);
            } else {
                TEST_ASSERT_TRUE(penalty > 0);
            }
        }
    }
    free_step_event_tables(tables, n);
}

/* AC2 - there is one table for each of the four step types */
void test_step_events_one_table_per_step_type(void)
{
    int n = 0;
    StepEventTable *tables = create_step_event_tables(&n);

    TEST_ASSERT_NOT_NULL(find_step_event_table(tables, n, STEP_TABLE_MOVING));
    TEST_ASSERT_NOT_NULL(find_step_event_table(tables, n, STEP_TABLE_PAUSING));
    TEST_ASSERT_NOT_NULL(find_step_event_table(tables, n, STEP_TABLE_STOPPING));
    TEST_ASSERT_NOT_NULL(find_step_event_table(tables, n, STEP_TABLE_CHANGING));
    free_step_event_tables(tables, n);
}

/* AC3 - moving: nothing, crash, delay, flat tire, hardware failure and obstacle */
void test_step_events_moving_table_has_all_its_events(void)
{
    const short expected[] = {EVENT_NOTHING, EVENT_CRASH, EVENT_DELAY, EVENT_FLAT_TIRE,
                              EVENT_HARDWARE_FAILURE, EVENT_OBSTACLE};
    assert_has_events(STEP_TABLE_MOVING, expected, 6);
}

/* AC3 - pausing at a shop: nothing, delay, order not ready and hardware failure */
void test_step_events_pausing_table_has_all_its_events(void)
{
    const short expected[] = {EVENT_NOTHING, EVENT_DELAY, EVENT_ORDER_NOT_READY,
                              EVENT_HARDWARE_FAILURE};
    assert_has_events(STEP_TABLE_PAUSING, expected, 4);
}

/* AC3 - stopping at the delivery spot: nothing, delay, customer absent and hardware failure */
void test_step_events_stopping_table_has_all_its_events(void)
{
    const short expected[] = {EVENT_NOTHING, EVENT_DELAY, EVENT_CUSTOMER_ABSENT,
                              EVENT_HARDWARE_FAILURE};
    assert_has_events(STEP_TABLE_STOPPING, expected, 4);
}

/* AC3 - changing level: nothing, delay, elevator out of service, elevator full, hardware failure */
void test_step_events_changing_table_has_all_its_events(void)
{
    const short expected[] = {EVENT_NOTHING, EVENT_DELAY, EVENT_ELEVATOR_OUT,
                              EVENT_ELEVATOR_FULL, EVENT_HARDWARE_FAILURE};
    assert_has_events(STEP_TABLE_CHANGING, expected, 5);
}

/* AC3 - a robot cannot crash or get a flat tire while it is stopped */
void test_step_events_stationary_tables_have_no_crash_or_flat_tire(void)
{
    int n = 0;
    StepEventTable *tables = create_step_event_tables(&n);

    for (int i = 0; i < n; i++) {
        if (tables[i].type != STEP_TABLE_MOVING) {
            TEST_ASSERT_EQUAL_INT(0, count_step_event(&tables[i], EVENT_CRASH));
            TEST_ASSERT_EQUAL_INT(0, count_step_event(&tables[i], EVENT_FLAT_TIRE));
        }
    }
    free_step_event_tables(tables, n);
}

/* AC4 - the 16 entries of every table are filled */
void test_step_events_all_16_entries_are_filled(void)
{
    int n = 0;
    StepEventTable *tables = create_step_event_tables(&n);

    for (int i = 0; i < n; i++) {
        TEST_ASSERT_EQUAL_INT(STEP_EVENTS_SIZE, tables[i].count);
    }
    free_step_event_tables(tables, n);
}

/* add_step_events packs the event in the high 16 bits and the penalty in the low 16 bits */
void test_add_step_events_packs_event_and_penalty(void)
{
    StepEventTable t = {1, STEP_TABLE_MOVING, "test", NULL, 0};
    t.events = malloc(STEP_EVENTS_SIZE * sizeof(int));
    TEST_ASSERT_NOT_NULL(t.events);

    TEST_ASSERT_EQUAL_INT(1, add_step_events(&t, EVENT_CRASH, PENALTY_IMMOBILISED, 2));

    TEST_ASSERT_EQUAL_INT(2, t.count);
    TEST_ASSERT_EQUAL_HEX32(0x0001FFFF, (unsigned int) t.events[0]);
    TEST_ASSERT_EQUAL_HEX32(0x0001FFFF, (unsigned int) t.events[1]);
    free(t.events);
}

/* add_step_events refuses more than 16 entries and keeps the table full */
void test_add_step_events_returns_0_when_the_table_is_full(void)
{
    StepEventTable t = {1, STEP_TABLE_MOVING, "test", NULL, 0};
    t.events = malloc(STEP_EVENTS_SIZE * sizeof(int));
    TEST_ASSERT_NOT_NULL(t.events);

    TEST_ASSERT_EQUAL_INT(1, add_step_events(&t, EVENT_NOTHING, 0, STEP_EVENTS_SIZE));
    TEST_ASSERT_EQUAL_INT(0, add_step_events(&t, EVENT_DELAY, 5, 1));
    TEST_ASSERT_EQUAL_INT(STEP_EVENTS_SIZE, t.count);
    free(t.events);
}

/* find_step_event_table returns NULL when there are no tables */
void test_find_step_event_table_without_tables_returns_null(void)
{
    TEST_ASSERT_NULL(find_step_event_table(NULL, 0, STEP_TABLE_MOVING));
}

/* format_step_event shows the entry with the event name from the event table and the penalty */
void test_format_step_event_shows_name_and_penalty(void)
{
    StepEventTable t = {1, STEP_TABLE_MOVING, "test", NULL, 0};
    char out[100];
    t.events = malloc(STEP_EVENTS_SIZE * sizeof(int));
    TEST_ASSERT_NOT_NULL(t.events);
    add_step_events(&t, EVENT_DELAY, 10, 1);
    add_step_events(&t, EVENT_CRASH, PENALTY_IMMOBILISED, 1);

    TEST_ASSERT_EQUAL_INT(1, format_step_event(&t, 0, test_events, TEST_EVENTS_COUNT, out, sizeof(out)));
    TEST_ASSERT_NOT_NULL(strstr(out, "Delay"));
    TEST_ASSERT_NOT_NULL(strstr(out, "10 min"));

    TEST_ASSERT_EQUAL_INT(1, format_step_event(&t, 1, test_events, TEST_EVENTS_COUNT, out, sizeof(out)));
    TEST_ASSERT_NOT_NULL(strstr(out, "Crash"));
    TEST_ASSERT_NOT_NULL(strstr(out, "immobilised"));
    free(t.events);
}

/* format_step_event shows "Unknown event" when the event is not in the event table */
void test_format_step_event_unknown_event(void)
{
    StepEventTable t = {1, STEP_TABLE_MOVING, "test", NULL, 0};
    char out[100];
    t.events = malloc(STEP_EVENTS_SIZE * sizeof(int));
    TEST_ASSERT_NOT_NULL(t.events);
    add_step_events(&t, EVENT_ELEVATOR_FULL, 5, 1);

    TEST_ASSERT_EQUAL_INT(1, format_step_event(&t, 0, test_events, 3, out, sizeof(out)));
    TEST_ASSERT_NOT_NULL(strstr(out, "Unknown event 9"));
    free(t.events);
}

/* format_step_event returns 0 for an entry outside the table */
void test_format_step_event_invalid_index_returns_0(void)
{
    int n = 0;
    StepEventTable *tables = create_step_event_tables(&n);
    char out[100];

    TEST_ASSERT_EQUAL_INT(0, format_step_event(&tables[0], STEP_EVENTS_SIZE, test_events,
                                               TEST_EVENTS_COUNT, out, sizeof(out)));
    TEST_ASSERT_EQUAL_INT(0, format_step_event(&tables[0], -1, test_events,
                                               TEST_EVENTS_COUNT, out, sizeof(out)));
    free_step_event_tables(tables, n);
}

/* free_step_event_tables accepts NULL (nothing to free) */
void test_free_step_event_tables_accepts_null(void)
{
    free_step_event_tables(NULL, 0);
    TEST_PASS();
}
