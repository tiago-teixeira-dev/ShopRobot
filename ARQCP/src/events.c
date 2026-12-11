#include <stdlib.h>
#include <string.h>
#include "asm.h"
#include "events.h"

/* USAC01 - Event table (§5.2.6.1) - Gonçalo Leite
 * The table itself is the global variable of src/event_table.s. */

/* Events of the statement (0 to 5, Figure 8) and of the team (6 to 9),
 * in the order of the indexes of step_events.h (agreed with USAC02) */
static const char *default_events[DEFAULT_EVENTS_COUNT] = {
    "Nothing", "Crash", "Delay", "Flat tire", "Hardware failure", "Out-of-service elevator",
    "Obstacle", "Order not ready", "Customer not at the spot", "Elevator full"
};

int add_event(const char *name)
{
    if (name == NULL) {
        return 0;
    }

    /* The table keeps its own copy in dynamic memory: the name given may be a text that cannot
     * be changed or that the caller reuses. */
    char *copy = malloc(strlen(name) + 1);
    if (copy == NULL) {
        return 0;
    }
    strcpy(copy, name);
    trim_string(copy);              /* Sprint 2: no spaces at the ends nor twice between words */

    /* insert_event saves the pointer in event_table[event_count] and moves event_count on;
     * it returns 0 when the table is full. An empty name (or only spaces) is not an event. */
    if (copy[0] == '\0' || !insert_event(event_table, TABLE_SIZE, &event_count, copy)) {
        free(copy);
        return 0;
    }
    return 1;
}

void free_event_table(void)
{
    for (int i = 0; i < event_count && i < TABLE_SIZE; i++) {
        free(event_table[i]);
        event_table[i] = NULL;
    }
    event_count = 0;
}

int load_event_table(void)
{
    free_event_table();                         /* loading again replaces the table */
    for (int i = 0; i < DEFAULT_EVENTS_COUNT; i++) {
        if (!add_event(default_events[i])) {
            free_event_table();                 /* all or nothing */
            return 0;
        }
    }
    return 1;
}

int print_event_table(FILE *out)
{
    int lines = 0;

    if (out == NULL) {
        return 0;
    }
    for (int i = 0; i < event_count; i++) {
        char *name = get_event(event_table, TABLE_SIZE, i);   /* Sprint 2: read an entry */
        if (name != NULL) {
            fprintf(out, "%d - %s\n", i, name);
            lines++;
        }
    }
    return lines;
}

int show_event_table_from_console(FILE *out)
{
    if (out == NULL) {
        return 0;
    }
    if (event_count == 0 && !load_event_table()) {
        fprintf(out, "The event table could not be prepared.\n");
        return 0;
    }
    fprintf(out, "Event table (%d of %d):\n", event_count, TABLE_SIZE);
    print_event_table(out);
    return 1;
}
