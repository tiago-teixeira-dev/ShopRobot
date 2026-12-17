#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include "asm.h"
#include "batch_sim.h"
#include "config.h"
#include "csv_line.h"
#include "events.h"
#include "menu.h"
#include "pico_sensors.h"
#include "step_assign.h"
#include "trip_replay.h"
#include "trip_sim.h"

/* #480 - Robot Control App menu (skeleton): console UI of §5.2.3 - Tiago Teixeira */

#define MENU_LINE_SIZE 64
#define SENSOR_PATH_SIZE 256

/* Simulated readings of the refrigerated robot: option 6 when the Pico is not used, and option 8 */
static const char *SIMULATED_READINGS[] = {
    "{\"hum\":60, \"temp\":4}", "{\"hum\":62, \"temp\":5}", "{\"hum\":75, \"temp\":8}",
    "{\"hum\":58, \"temp\":3}", "{\"hum\":80, \"temp\":9}"
};
#define SIMULATED_COUNT 5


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

    free_routes(state->routes, state->route_count);
    free_orders(state->orders);
    free_robots(state->robots);
    free_stations(state->stations);
    free_step_event_tables(state->step_tables, state->step_table_count);
    free_event_table(); /* USAC01: the global event table */

    app_state_init(state); /* empty again: a second free does nothing */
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

    for (;;) { /* §5.2.3: wrong input is refused and asked again */

        fprintf(out, "Option (0 to %d): ", max);

        if (fgets(line, sizeof(line), in) == NULL) {
            return -1;
        }

        if (strchr(line, '\n') == NULL) { /* line longer than the buffer: it is ONE wrong answer */
            int c;
            int too_long = 0;

            while ((c = fgetc(in)) != EOF && c != '\n') {
                too_long = 1;
            }
            if (too_long) {
                fprintf(out, "Invalid option: type a number from 0 to %d.\n", max);
                continue;
            }
        }

        csv_strip_eol(line);
        trim_string(line); /* Sprint 2 assembly */

        value = strtol(line, &end, 10);

        if (line[0] != '\0' &&
            *end == '\0' &&
            value >= 0 &&
            value <= max) {
            return (int) value;
        }

        fprintf(out, "Invalid option: type a number from 0 to %d.\n", max);
    }
}


/* Robot of the fleet with this id, or NULL */
static const Robot *fleet_robot(const AppState *state, const char *id)
{
    for (int i = 0; i < state->robot_count; i++) {
        if (strcmp(state->robots[i].id, id) == 0) {
            return &state->robots[i];
        }
    }
    return NULL;
}


/* 1 if there are routes and every step has the table given by option 5 */
static int tables_assigned(const AppState *state)
{
    for (int r = 0; r < state->route_count; r++) {
        for (int s = 0; s < state->routes[r].n_steps; s++) {
            if (state->routes[r].steps[s].table_id == 0) {
                return 0;
            }
        }
    }
    return 1;
}


/* Kind of a USAC08 step for a type of USAC06 route step */
static StepKind trip_step_kind(RouteStepType type)
{
    switch (type) {
        case ROUTE_STEP_SHOP:     return STEP_SHOP;
        case ROUTE_STEP_ELEVATOR: return STEP_ELEVATOR;
        case ROUTE_STEP_DELIVERY: return STEP_DELIVERY;
        case ROUTE_STEP_MOVE:     break;
    }
    return STEP_MOVE;
}


/* Frees the steps of every trip order and the array */
static void free_trip_orders(TripOrder *trips, int n)
{
    for (int i = 0; i < n; i++) {
        trip_order_free(&trips[i]);
    }
    free(trips);
}


/* One TripOrder per route (order_id = sub_order_id); NULL with the reason written to `out` */
static TripOrder *build_trip_orders(FILE *out, const AppState *state)
{
    TripOrder *trips = calloc((size_t) state->route_count, sizeof(TripOrder));

    if (trips == NULL) {
        fprintf(out, "The trips could not be prepared (no memory).\n");
        return NULL;
    }

    for (int r = 0; r < state->route_count; r++) {
        const Route *route = &state->routes[r];
        const Robot *robot = fleet_robot(state, route->robot_id);

        if (robot == NULL) { /* the fleet was loaded again after the routes */
            fprintf(out, "Robot %s is not loaded: load the routes again (option 4).\n",
                    route->robot_id);
            free_trip_orders(trips, state->route_count);
            return NULL;
        }

        int ok = trip_order_init(&trips[r], route->sub_order_id, robot->id, robot->cooling,
                                 (int) robot->battery);

        for (int s = 0; ok && s < route->n_steps; s++) {
            const RouteStep *step = &route->steps[s];

            ok = trip_order_add_step(&trips[r], trip_step_kind(step->type), step->from, step->to,
                                     (int) step->level, step->minutes * 60);
        }

        if (!ok) {
            fprintf(out, "The trip of sub-order %d of order %s could not be prepared.\n",
                    route->sub_order_id, route->order_id);
            free_trip_orders(trips, state->route_count);
            return NULL;
        }
    }
    return trips;
}


/* Asks for the sensors: 1 Pico, 2 simulated readings; 0 if the input ends */
static int choose_sensors(FILE *in, FILE *out, SensorSource *sensors, PicoSensors *pico,
                          SimulatedSensors *sim)
{
    char line[SENSOR_PATH_SIZE];

    for (;;) {
        fprintf(out, "Sensors of the refrigerated robot: 1) Raspberry Pi Pico  2) simulated readings: ");
        if (fgets(line, sizeof(line), in) == NULL) {
            return 0;
        }
        csv_strip_eol(line);
        trim_string(line);

        if (strcmp(line, "2") == 0) {
            simulated_sensors_init(sensors, sim, SIMULATED_READINGS, SIMULATED_COUNT);
            return 1;
        }
        if (strcmp(line, "1") != 0) {
            fprintf(out, "Invalid option: type 1 or 2.\n");
            continue;
        }

        fprintf(out, "Serial port of the Pico [%s]: ", PICO_DEFAULT_DEVICE);
        if (fgets(line, sizeof(line), in) == NULL) {
            return 0;
        }
        csv_strip_eol(line);
        trim_string(line);

        const char *device = line[0] != '\0' ? line : PICO_DEFAULT_DEVICE;

        if (pico_sensors_open(pico, device, PICO_MIN_INTERVAL_MS)) {
            pico_sensor_source(sensors, pico);
            return 1;
        }
        fprintf(out, "The port %s could not be opened (see doc/PICO).\n", device);
    }
}


/* USAC08: turns the loaded routes into trip orders and simulates the chosen one */
static void simulate_trip_option(FILE *in, FILE *out, const AppState *state)
{
    StepEventTable *by_type[STEP_TABLES_COUNT] = { NULL };
    SensorSource sensors = { NULL, NULL };
    PicoSensors pico = { .fd = -1, .last_read_ms = -1 };
    SimulatedSensors sim;
    SimConfig cfg;

    if (event_count == 0 && !load_event_table()) { /* USAC01 */
        fprintf(out, "The event table could not be prepared.\n");
        return;
    }

    TripOrder *trips = build_trip_orders(out, state);
    if (trips == NULL) {
        return;
    }

    for (int type = 0; type < STEP_TABLES_COUNT; type++) {
        by_type[type] = find_step_event_table(state->step_tables, state->step_table_count,
                                              (StepTableType) type);
    }
    sim_default_config(&cfg);

    if (choose_sensors(in, out, &sensors, &pico, &sim)) {
        /* TripOrder only holds a number: show which order each line of the list is */
        fprintf(out, "The order number below is the sub-order id:\n");
        for (int r = 0; r < state->route_count; r++) {
            fprintf(out, "%2d) order %s, sub-order %d\n", r + 1, state->routes[r].order_id,
                    state->routes[r].sub_order_id);
        }
        simulate_trip_from_console(in, out, trips, state->route_count, by_type, &cfg,
                                   get_rnd_value, &sensors, event_table, event_count);
    }

    pico_sensors_close(&pico);
    free_trip_orders(trips, state->route_count);
}


/* USAC10 - João Teixeira: the loaded routes as trips, a chosen set simulated one after the other
 * with the simulated readings (nothing is asked between trips, D6), then the statistics */
static void batch_simulation_option(FILE *in, FILE *out, const AppState *state)
{
    StepEventTable *by_type[STEP_TABLES_COUNT] = { NULL };
    SensorSource sensors = { NULL, NULL };
    SimulatedSensors sim;
    SimConfig cfg;

    TripOrder *trips = build_trip_orders(out, state);
    if (trips == NULL) {
        return;
    }

    for (int type = 0; type < STEP_TABLES_COUNT; type++) {
        by_type[type] = find_step_event_table(state->step_tables, state->step_table_count,
                                              (StepTableType) type);
    }
    sim_default_config(&cfg);
    simulated_sensors_init(&sensors, &sim, SIMULATED_READINGS, SIMULATED_COUNT);

    /* TripOrder only holds a number: the order numbers of the list are the sub-order ids */
    batch_simulation_from_console(in, out, trips, state->route_count, by_type, &cfg,
                                  get_rnd_value, &sensors);

    free_trip_orders(trips, state->route_count);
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

            case 7: /* USAC09 - Tiago Teixeira */

                if (event_count == 0 && !load_event_table()) { /* USAC01 */
                    fprintf(out, "The event table could not be prepared.\n");
                    break;
                }

                replay_trip_from_console(in, out, event_table, event_count);
                break;


            case 2: /* USAC04 - Carlos Pires */

                if (state->station_count == 0) { /* robots need their stations */
                    fprintf(out, "Load the robot stations first (option 1).\n");
                    break;
                }

                import_robots_from_console(
                    in,
                    out,
                    state->stations,
                    state->station_count,
                    &state->robots,
                    &state->robot_count
                );
                break;


            case 9: /* USAC01 - Gonçalo Leite */

#if FEATURE_EVENT_TABLE
                show_event_table_from_console(out);
#else
                fprintf(out, "This feature is not available yet.\n");
#endif
                break;


            case 1: /* USAC03 - João Teixeira */

                import_stations_from_console(in, out, &state->stations, &state->station_count);
                break;


            case 3: /* USAC05 - João Teixeira */

                if (state->robot_count == 0) { /* orders need their robots */
                    fprintf(out, "Load the robots first (option 2).\n");
                    break;
                }

                import_orders_from_console(in, out, state->robots, state->robot_count,
                                           &state->orders, &state->order_count);
                break;


            case 4: /* USAC06 - Gonçalo Leite */

#if FEATURE_ROUTES
                if (state->order_count == 0) { /* routes need their orders */
                    fprintf(out, "Load the orders first (option 3).\n");
                    break;
                }

                import_routes_from_console(in, out, state->orders, state->order_count,
                                           state->robots, state->robot_count,
                                           &state->routes, &state->route_count);
#else
                fprintf(out, "This feature is not available yet.\n");
#endif
                break;


            case 5: /* USAC07 - Gonçalo Leite */

#if FEATURE_STEP_TABLES
                if (state->route_count == 0) {
                    fprintf(out, "Load the routes first (option 4).\n");
                    break;
                }

                if (state->step_tables == NULL) { /* USAC02 */
                    state->step_tables = create_step_event_tables(&state->step_table_count);
                    if (state->step_tables == NULL) {
                        fprintf(out, "The step event tables could not be created.\n");
                        break;
                    }
                }

                assign_step_tables_from_console(out, state->routes, state->route_count,
                                                state->step_tables, state->step_table_count);
#else
                fprintf(out, "This feature is not available yet.\n");
#endif
                break;


            case 6: /* USAC08 - João Teixeira */

#if FEATURE_TRIP_SIMULATION
                if (state->route_count == 0) {
                    fprintf(out, "Load the routes first (option 4).\n");
                    break;
                }
                if (!tables_assigned(state)) {
                    fprintf(out, "Assign the step event tables first (option 5).\n");
                    break;
                }

                simulate_trip_option(in, out, state);
#else
                fprintf(out, "This feature is not available yet.\n");
#endif
                break;


            case 8: /* USAC10 - João Teixeira */

#if FEATURE_BATCH_SIMULATION
                if (state->route_count == 0) {
                    fprintf(out, "Load the routes first (option 4).\n");
                    break;
                }
                if (!tables_assigned(state)) {
                    fprintf(out, "Assign the step event tables first (option 5).\n");
                    break;
                }

                batch_simulation_option(in, out, state);
#else
                fprintf(out, "This feature is not available yet.\n");
#endif
                break;


            default: /* 0 = exit, -1 = end of the input */
                break;
        }

    } while (option > 0);

    return 0;
}