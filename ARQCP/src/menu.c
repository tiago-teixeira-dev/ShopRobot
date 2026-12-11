#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "asm.h"
#include "config.h"
#include "csv_line.h"
#include "events.h"
#include "menu.h"
#include "trip_replay.h"

/* #480 - Robot Control App menu (skeleton): console UI of §5.2.3 - Tiago Teixeira */

#define MENU_LINE_SIZE 64

void app_state_init(AppState *state)
{
    if (state != NULL) {
        memset(state, 0, sizeof(*state));
    }
}

void app_state_free(AppState *state)
{
    if (state == NULL) {
        return;
    }
    free_robots(state->robots);
    free_stations(state->stations);
    free_step_event_tables(state->step_tables, state->step_table_count);
    free_event_table();                      /* USAC01: the global event table */
    app_state_init(state);                   /* empty again: a second free does nothing */
}

void show_menu(FILE *out)
{
    if (out == NULL) {
        return;
    }
    fprintf(out, "\n=== Robot Control App ===\n");
    fprintf(out, "1) Load the robot stations (USAC03)\n");
    fprintf(out, "2) Load the robots (USAC04)\n");
    fprintf(out, "3) Load the orders (USAC05)\n");
    fprintf(out, "4) Load the routes (USAC06)\n");
    fprintf(out, "5) Assign step event tables (USAC07)\n");
    fprintf(out, "6) Simulate a trip (USAC08)\n");
    fprintf(out, "7) Replay a trip (USAC09)\n");
    fprintf(out, "8) Batch simulation (USAC10)\n");
    fprintf(out, "9) List the events (USAC01)\n");
    fprintf(out, "0) Exit\n");
}

int read_menu_option(FILE *in, FILE *out, int max)
{
    char line[MENU_LINE_SIZE];
    char *end;
    long value;

    if (in == NULL || out == NULL) {
        return -1;
    }
    for (;;) {                               /* §5.2.3: wrong input is refused and asked again */
        fprintf(out, "Option (0 to %d): ", max);
        if (fgets(line, sizeof(line), in) == NULL) {
            return -1;
        }
        csv_strip_eol(line);
        trim_string(line);                   /* Sprint 2 assembly */
        value = strtol(line, &end, 10);
        if (line[0] != '\0' && *end == '\0' && value >= 0 && value <= max) {
            return (int) value;
        }
        fprintf(out, "Invalid option: type a number from 0 to %d.\n", max);
    }
}

int run_menu(FILE *in, FILE *out, AppState *state)
{
    int option;

    if (in == NULL || out == NULL || state == NULL) {
        return -1;
    }
    do {
        show_menu(out);
        option = read_menu_option(in, out, MENU_LAST_OPTION);
        switch (option) {
        /* To link a story: take its number out of the "not linked yet" list and add its own
         * case that calls its *_from_console function, like case 7. */
        case 7:                              /* USAC09 - Tiago Teixeira */
            if (event_count == 0 && !load_event_table()) {         /* USAC01 */
                fprintf(out, "The event table could not be prepared.\n");
                break;
            }
            replay_trip_from_console(in, out, event_table, event_count);
            break;
        case 2:                              /* USAC04 - Carlos Pires */
            if (state->station_count == 0) {                       /* robots need their stations */
                fprintf(out, "Load the robot stations first (option 1).\n");
                break;
            }
            import_robots_from_console(in, out, state->stations, state->station_count,
                                       &state->robots, &state->robot_count);
            break;
        case 9:                              /* USAC01 - Gonçalo Leite */
#if FEATURE_EVENT_TABLE
            show_event_table_from_console(out);
#else
            fprintf(out, "This feature is not available yet.\n");
#endif
            break;
        case 1:                              /* USAC03 */
        case 3:                              /* USAC05 */
        case 4:                              /* USAC06 */
        case 5:                              /* USAC07 */
        case 6:                              /* USAC08 */
        case 8:                              /* USAC10 */
            fprintf(out, "This option is not linked yet.\n");
            break;
        default:                             /* 0 = exit, -1 = end of the input */
            break;
        }
    } while (option > 0);
    return 0;
}