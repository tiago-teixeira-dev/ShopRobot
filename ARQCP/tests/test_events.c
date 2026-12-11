#include <stdio.h>
#include <string.h>
#include "asm.h"
#include "unity.h"
#include "../src/config.h"

/* USAC01 - unit tests of the event table - Gonçalo Leite
 * Written before the code (#405); they run when FEATURE_EVENT_TABLE is 1. */

#if FEATURE_EVENT_TABLE

#include "../src/events.h"
#include "../src/step_events.h"

/* Name saved at an index, read with the Sprint 2 function get_event */
static char *name_at(int index)
{
    return get_event(event_table, TABLE_SIZE, index);
}

/* AC1 - the events of the statement and of the team are at the indexes agreed with USAC02 */
void test_events_load_puts_every_event_at_its_index(void)
{
    free_event_table();
    TEST_ASSERT_EQUAL_INT(1, load_event_table());
    TEST_ASSERT_EQUAL_INT(DEFAULT_EVENTS_COUNT, event_count);

    TEST_ASSERT_EQUAL_STRING("Nothing", name_at(EVENT_NOTHING));
    TEST_ASSERT_EQUAL_STRING("Crash", name_at(EVENT_CRASH));
    TEST_ASSERT_EQUAL_STRING("Delay", name_at(EVENT_DELAY));
    TEST_ASSERT_EQUAL_STRING("Flat tire", name_at(EVENT_FLAT_TIRE));
    TEST_ASSERT_EQUAL_STRING("Hardware failure", name_at(EVENT_HARDWARE_FAILURE));
    TEST_ASSERT_EQUAL_STRING("Out-of-service elevator", name_at(EVENT_ELEVATOR_OUT));
    TEST_ASSERT_EQUAL_STRING("Obstacle", name_at(EVENT_OBSTACLE));
    TEST_ASSERT_EQUAL_STRING("Order not ready", name_at(EVENT_ORDER_NOT_READY));
    TEST_ASSERT_EQUAL_STRING("Customer not at the spot", name_at(EVENT_CUSTOMER_ABSENT));
    TEST_ASSERT_EQUAL_STRING("Elevator full", name_at(EVENT_ELEVATOR_FULL));
    TEST_ASSERT_NULL(name_at(DEFAULT_EVENTS_COUNT));     /* the rest is free */

    free_event_table();
}

/* AC1 - loading again replaces the table instead of adding the events twice */
void test_events_load_twice_keeps_one_copy(void)
{
    free_event_table();
    TEST_ASSERT_EQUAL_INT(1, load_event_table());
    TEST_ASSERT_EQUAL_INT(1, load_event_table());
    TEST_ASSERT_EQUAL_INT(DEFAULT_EVENTS_COUNT, event_count);
    TEST_ASSERT_EQUAL_STRING("Elevator full", name_at(EVENT_ELEVATOR_FULL));
    free_event_table();
}

/* AC1 - room for 50 events: the 51st is refused and nothing changes */
void test_events_table_has_room_for_50_events(void)
{
    char name[32];

    free_event_table();
    TEST_ASSERT_EQUAL_INT(1, load_event_table());
    for (int i = event_count; i < TABLE_SIZE; i++) {
        snprintf(name, sizeof(name), "Event %d", i);
        TEST_ASSERT_EQUAL_INT(1, add_event(name));
    }
    TEST_ASSERT_EQUAL_INT(TABLE_SIZE, event_count);
    TEST_ASSERT_EQUAL_STRING("Event 49", name_at(TABLE_SIZE - 1));

    TEST_ASSERT_EQUAL_INT(0, add_event("One too many"));
    TEST_ASSERT_EQUAL_INT(TABLE_SIZE, event_count);
    TEST_ASSERT_EQUAL_STRING("Event 49", name_at(TABLE_SIZE - 1));

    free_event_table();
}

/* AC2 - spaces at the start, at the end and between words are removed with trim_string */
void test_events_name_is_trimmed(void)
{
    const char *typed = "   Flat    tire  ";

    free_event_table();
    TEST_ASSERT_EQUAL_INT(1, add_event(typed));
    TEST_ASSERT_EQUAL_STRING("Flat tire", name_at(0));
    TEST_ASSERT_EQUAL_STRING("   Flat    tire  ", typed);    /* the original is not changed */
    free_event_table();
}

/* AC2 - a name that is already clean is kept as it is */
void test_events_clean_name_is_kept(void)
{
    free_event_table();
    TEST_ASSERT_EQUAL_INT(1, add_event("Out-of-service elevator"));
    TEST_ASSERT_EQUAL_STRING("Out-of-service elevator", name_at(0));
    free_event_table();
}

/* The table keeps its own copy in dynamic memory, not the pointer it was given */
void test_events_name_is_a_copy(void)
{
    char typed[] = "Delay";

    free_event_table();
    TEST_ASSERT_EQUAL_INT(1, add_event(typed));
    TEST_ASSERT_TRUE(name_at(0) != typed);
    typed[0] = 'X';                                  /* changing the original ... */
    TEST_ASSERT_EQUAL_STRING("Delay", name_at(0));   /* ... does not change the table */
    free_event_table();
}

/* NULL, empty and only-spaces names are refused and the table is not changed */
void test_events_invalid_names_are_refused(void)
{
    free_event_table();
    TEST_ASSERT_EQUAL_INT(0, add_event(NULL));
    TEST_ASSERT_EQUAL_INT(0, add_event(""));
    TEST_ASSERT_EQUAL_INT(0, add_event("     "));
    TEST_ASSERT_EQUAL_INT(0, event_count);
    TEST_ASSERT_NULL(name_at(0));
}

/* free_event_table empties the table and a second call does nothing */
void test_events_free_empties_the_table(void)
{
    free_event_table();
    TEST_ASSERT_EQUAL_INT(1, load_event_table());
    free_event_table();
    TEST_ASSERT_EQUAL_INT(0, event_count);
    for (int i = 0; i < TABLE_SIZE; i++) {
        TEST_ASSERT_NULL(name_at(i));
    }
    free_event_table();
    TEST_ASSERT_EQUAL_INT(0, event_count);
}

/* Console option: one line "index - name" per event */
void test_events_print_lists_every_event(void)
{
    char text[1024];
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);

    free_event_table();
    TEST_ASSERT_EQUAL_INT(1, load_event_table());
    TEST_ASSERT_EQUAL_INT(DEFAULT_EVENTS_COUNT, print_event_table(out));

    rewind(out);
    size_t n = fread(text, 1, sizeof(text) - 1, out);
    text[n] = '\0';
    fclose(out);

    TEST_ASSERT_NOT_NULL(strstr(text, "0 - Nothing\n"));
    TEST_ASSERT_NOT_NULL(strstr(text, "3 - Flat tire\n"));
    TEST_ASSERT_NOT_NULL(strstr(text, "9 - Elevator full\n"));
    TEST_ASSERT_NULL(strstr(text, "10 - "));

    free_event_table();
}

/* Console option with an empty table or no output does not crash */
void test_events_print_empty_table_or_null_output(void)
{
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);

    free_event_table();
    TEST_ASSERT_EQUAL_INT(0, print_event_table(out));
    fclose(out);

    TEST_ASSERT_EQUAL_INT(1, load_event_table());
    TEST_ASSERT_EQUAL_INT(0, print_event_table(NULL));
    free_event_table();
}

/* Console option: an empty table is loaded first, then listed with its size */
void test_events_console_loads_and_lists_the_table(void)
{
    char text[1024];
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);

    free_event_table();
    TEST_ASSERT_EQUAL_INT(1, show_event_table_from_console(out));
    TEST_ASSERT_EQUAL_INT(DEFAULT_EVENTS_COUNT, event_count);

    rewind(out);
    size_t n = fread(text, 1, sizeof(text) - 1, out);
    text[n] = '\0';
    fclose(out);

    TEST_ASSERT_NOT_NULL(strstr(text, "Event table (10 of 50):\n0 - Nothing\n"));
    TEST_ASSERT_NOT_NULL(strstr(text, "9 - Elevator full\n"));
    TEST_ASSERT_EQUAL_INT(0, show_event_table_from_console(NULL));

    free_event_table();
}

#endif
