#include <stdio.h>
#include "asm.h"
#include "../src/menu.h"

/* #480 - Robot Control App: the program of the menu (make app) - Tiago Teixeira
 *
 * Only creates the shared state, runs the menu and frees the state at the end. Each story fills
 * what it needs inside its own option (see doc/ARQCP-MENU). When every story is linked here,
 * app/trip_sim_main.c (make trip) and app/trip_replay_main.c (make replay) are removed. */

int main(void)
{
    AppState state;

    app_state_init(&state);
    run_menu(stdin, stdout, &state);
    app_state_free(&state);
    return 0;
}