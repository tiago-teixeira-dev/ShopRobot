#include <stdio.h>
#include "asm.h"
#include "../src/trip_replay.h"

/* USAC09 - runs the trip replay from the console, with the lights on the Pico - Tiago Teixeira
 *
 * The robot control application has no menu yet, so this small program is the entry point of the
 * story (make replay), as app/trip_sim_main.c is for USAC08. When the menu exists, its option calls
 * replay_trip_from_console with the same arguments and this file can be removed. */

/* Global event table (USAC01), filled with insert_event; same indexes as step_events.h */
static char *events[TABLE_SIZE];

static int fill_events(int *count)
{
    static char *names[] = {
        "Nothing", "Crash", "Delay", "Flat tire", "Hardware failure", "Out-of-service elevator",
        "Obstacle", "Order not ready", "Customer not at the spot", "Elevator full"
    };
    int index = 0;
    for (size_t i = 0; i < sizeof(names) / sizeof(names[0]); i++) {
        if (!insert_event(events, TABLE_SIZE, &index, names[i])) {
            return 0;
        }
    }
    *count = index;
    return 1;
}

int main(void)
{
    int n_events = 0;

    if (!fill_events(&n_events)) {
        fprintf(stderr, "The event table could not be prepared.\n");
        return 1;
    }
    return replay_trip_from_console(stdin, stdout, events, n_events) ? 0 : 1;
}