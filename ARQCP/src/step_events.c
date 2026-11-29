#include <stdio.h>
#include <stdlib.h>
#include "asm.h"
#include "step_events.h"

/* USAC02 - Step Event tables (§5.2.6.3) - Carlos Pires */

/* Inserts the same event and penalty `times` times with insert_step_event */
int add_step_events(StepEventTable *table, short tindex, short penalty, int times)
{
    if (table == NULL || table->events == NULL || times < 0) {
        return 0;
    }
    for (int i = 0; i < times; i++) {
        if (!insert_step_event(table->events, STEP_EVENTS_SIZE, &table->count, tindex, penalty)) {
            return 0;
        }
    }
    return 1;
}

/* Moving to a place: the only step where the robot can crash or get a flat tire */
static int fill_moving(StepEventTable *t)
{
    return add_step_events(t, EVENT_NOTHING, 0, 8)
        && add_step_events(t, EVENT_DELAY, 5, 2)
        && add_step_events(t, EVENT_DELAY, 10, 1)
        && add_step_events(t, EVENT_OBSTACLE, 3, 2)
        && add_step_events(t, EVENT_CRASH, PENALTY_IMMOBILISED, 1)
        && add_step_events(t, EVENT_FLAT_TIRE, PENALTY_IMMOBILISED, 1)
        && add_step_events(t, EVENT_HARDWARE_FAILURE, PENALTY_IMMOBILISED, 1);
}

/* Pausing at a shop to collect the order items */
static int fill_pausing(StepEventTable *t)
{
    return add_step_events(t, EVENT_NOTHING, 0, 9)
        && add_step_events(t, EVENT_ORDER_NOT_READY, 10, 2)
        && add_step_events(t, EVENT_ORDER_NOT_READY, 15, 1)
        && add_step_events(t, EVENT_DELAY, 5, 3)
        && add_step_events(t, EVENT_HARDWARE_FAILURE, PENALTY_IMMOBILISED, 1);
}

/* Stopping at the delivery spot to deliver the order items */
static int fill_stopping(StepEventTable *t)
{
    return add_step_events(t, EVENT_NOTHING, 0, 10)
        && add_step_events(t, EVENT_CUSTOMER_ABSENT, 5, 1)
        && add_step_events(t, EVENT_CUSTOMER_ABSENT, 10, 2)
        && add_step_events(t, EVENT_DELAY, 5, 2)
        && add_step_events(t, EVENT_HARDWARE_FAILURE, PENALTY_IMMOBILISED, 1);
}

/* Changing level by elevator: an out-of-service elevator means waiting for another one */
static int fill_changing(StepEventTable *t)
{
    return add_step_events(t, EVENT_NOTHING, 0, 8)
        && add_step_events(t, EVENT_ELEVATOR_FULL, 5, 3)
        && add_step_events(t, EVENT_DELAY, 5, 2)
        && add_step_events(t, EVENT_ELEVATOR_OUT, 15, 2)
        && add_step_events(t, EVENT_HARDWARE_FAILURE, PENALTY_IMMOBILISED, 1);
}

/* Sets the header of a table and allocates its 16 entries */
static int init_table(StepEventTable *t, int id, StepTableType type, const char *description)
{
    t->id = id;
    t->type = type;
    t->description = description;
    t->count = 0;
    t->events = malloc(STEP_EVENTS_SIZE * sizeof(int));
    return t->events != NULL;
}

/* Creates the four step event tables, all 16 entries filled; NULL on failure */
StepEventTable *create_step_event_tables(int *n)
{
    StepEventTable *tables = calloc(STEP_TABLES_COUNT, sizeof(StepEventTable));
    if (n != NULL) {
        *n = 0;
    }
    if (tables == NULL) {
        return NULL;
    }

    int ok = init_table(&tables[0], 1, STEP_TABLE_MOVING, "Moving to a place")
        && fill_moving(&tables[0])
        && init_table(&tables[1], 2, STEP_TABLE_PAUSING, "Pausing at a shop to collect order items")
        && fill_pausing(&tables[1])
        && init_table(&tables[2], 3, STEP_TABLE_STOPPING, "Stopping at the delivery spot to deliver order items")
        && fill_stopping(&tables[2])
        && init_table(&tables[3], 4, STEP_TABLE_CHANGING, "Changing level by elevator")
        && fill_changing(&tables[3]);

    for (int i = 0; ok && i < STEP_TABLES_COUNT; i++) {
        ok = tables[i].count == STEP_EVENTS_SIZE;
    }
    if (!ok) {
        free_step_event_tables(tables, STEP_TABLES_COUNT);
        return NULL;
    }
    if (n != NULL) {
        *n = STEP_TABLES_COUNT;
    }
    return tables;
}

/* Frees the entries of every table and the array of tables */
void free_step_event_tables(StepEventTable *tables, int n)
{
    if (tables == NULL) {
        return;
    }
    for (int i = 0; i < n; i++) {
        free(tables[i].events);
        tables[i].events = NULL;
    }
    free(tables);
}

/* Returns the table of a step type, or NULL if there is none */
StepEventTable *find_step_event_table(StepEventTable *tables, int n, StepTableType type)
{
    if (tables == NULL) {
        return NULL;
    }
    for (int i = 0; i < n; i++) {
        if (tables[i].type == type) {
            return &tables[i];
        }
    }
    return NULL;
}

/* Number of entries of the table that hold the event (read with get_step_event) */
int count_step_event(StepEventTable *table, short tindex)
{
    short event;
    short penalty;
    int total = 0;

    if (table == NULL || table->events == NULL) {
        return 0;
    }
    for (int i = 0; i < table->count; i++) {
        if (get_step_event(table->events, STEP_EVENTS_SIZE, i, &event, &penalty) && event == tindex) {
            total++;
        }
    }
    return total;
}

/* Writes one entry as text with get_step_event and get_event */
int format_step_event(StepEventTable *table, int index, char *event_table[], int n_events,
                      char *out, int size)
{
    short event;
    short penalty;
    char penalty_text[32];

    if (table == NULL || table->events == NULL || out == NULL || size <= 0) {
        return 0;
    }
    out[0] = '\0';
    if (index < 0 || index >= table->count
        || !get_step_event(table->events, STEP_EVENTS_SIZE, index, &event, &penalty)) {
        return 0;
    }

    if (penalty < 0) {
        snprintf(penalty_text, sizeof(penalty_text), "%d (immobilised)", penalty);
    } else if (penalty == 0) {
        snprintf(penalty_text, sizeof(penalty_text), "0 (no penalty)");
    } else {
        snprintf(penalty_text, sizeof(penalty_text), "+%d min", penalty);
    }

    char *name = get_event(event_table, n_events, event);
    if (name != NULL) {
        snprintf(out, size, "%2d | 0x%08X | %-24s | %s", index,
                 (unsigned int) table->events[index], name, penalty_text);
    } else {
        snprintf(out, size, "%2d | 0x%08X | Unknown event %-10d | %s", index,
                 (unsigned int) table->events[index], event, penalty_text);
    }
    return 1;
}

/* Prints every table with all its entries */
void print_step_event_tables(StepEventTable *tables, int n, char *event_table[], int n_events)
{
    char line[128];

    if (tables == NULL) {
        printf("There are no step event tables.\n");
        return;
    }
    for (int i = 0; i < n; i++) {
        printf("\nStep event table %d - %s (%d entries)\n", tables[i].id,
               tables[i].description, tables[i].count);
        printf(" # | entry      | event                    | penalty\n");
        for (int e = 0; e < tables[i].count; e++) {
            if (format_step_event(&tables[i], e, event_table, n_events, line, sizeof(line))) {
                printf("%s\n", line);
            }
        }
    }
}

/* Creates the tables, prints them and frees them (robot control app menu option) */
int show_step_event_tables(char *event_table[], int n_events)
{
    int n = 0;
    StepEventTable *tables = create_step_event_tables(&n);

    if (tables == NULL) {
        printf("The step event tables could not be created.\n");
        return 0;
    }
    print_step_event_tables(tables, n, event_table, n_events);
    free_step_event_tables(tables, n);
    return 1;
}
