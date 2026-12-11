#ifndef EVENTS_H
#define EVENTS_H

#include <stdio.h>
#include "asm.h"

/* USAC01 - Event table (§5.2.6.1) - Gonçalo Leite
 *
 * One global table with room for TABLE_SIZE (50) events, defined in src/event_table.s.
 * Each event is referred to by its position (the indexes of step_events.h).
 * Every name is a copy in dynamic memory, trimmed with trim_string and saved with insert_event. */

#define DEFAULT_EVENTS_COUNT 10     /* events loaded by load_event_table */

extern char *event_table[TABLE_SIZE];   /* the global event table (src/event_table.s) */
extern int event_count;                 /* filled entries = next free entry */

/* Copies the name, trims it with trim_string and saves it with insert_event.
 * Returns 1 if it was saved, 0 if the name is NULL, empty (after trimming) or the table is full. */
int add_event(const char *name);

/* Empties the table and fills it with the events of the statement and of the team,
 * in the order of the indexes of step_events.h. Returns 1 on success, 0 otherwise (table empty). */
int load_event_table(void);

/* Frees every name and leaves the table empty; calling it twice does nothing */
void free_event_table(void);

/* Writes one line per event, "index - name" (console option); returns the number of lines */
int print_event_table(FILE *out);

#endif
