#ifndef MENU_H
#define MENU_H

#include <stdio.h>
#include "asm.h"
#include "stations.h"
#include "robots.h"
#include "step_events.h"
#include "orders.h"
#include "routes.h"

/* #480 - Robot Control App menu (skeleton): console UI of §5.2.3 - Tiago Teixeira
 *
 * The menu only shows the options, reads the choice and calls the console function of each user
 * story; the rules stay in each story. To link a story: replace its line in the "not linked yet"
 * cases of run_menu with a case that calls its *_from_console function (see doc/ARQCP-MENU). */

/* Options 1 to 9 (0 = exit) */
#define MENU_LAST_OPTION 9

/* Data shared by the options: one option uses what another loaded (robots need the stations).
 * Each story adds its fields here when it links its option, and frees them in app_state_free.
 * The event table (USAC01) is not here: it is the global event_table of src/event_table.s
 * (src/events.h), freed in app_state_free with free_event_table. */
typedef struct {
    Station *stations;                      /* USAC03 */
    int station_count;
    Robot *robots;                          /* USAC04 */
    int robot_count;
    SubOrder *orders;                       /* USAC05 */
    int order_count;                        /* sub-orders */
    Route *routes;                          /* USAC06 */
    int route_count;
    StepEventTable *step_tables;            /* USAC02 */
    int step_table_count;
} AppState;

/* Empty state: nothing loaded */
void app_state_init(AppState *state);

/* Frees everything the state holds and leaves it empty; NULL is accepted */
void app_state_free(AppState *state);

/* Prints the title and the options */
void show_menu(FILE *out);

/* Reads an option from 0 to max (fgets + trim_string). Text, numbers out of the list and empty
 * lines are refused with "Invalid option: type a number from 0 to max." and asked again.
 * Returns the option, -1 if the input ends or an argument is NULL. */
int read_menu_option(FILE *in, FILE *out, int max);

/* Shows the menu and runs the chosen options until 0 or the end of the input.
 * Returns 0 when it leaves, -1 if an argument is NULL. */
int run_menu(FILE *in, FILE *out, AppState *state);

#endif