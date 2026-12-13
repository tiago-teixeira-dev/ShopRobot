#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "asm.h"
#include "unity.h"
#include "../src/config.h"
#include "../src/menu.h"
#include "../src/events.h"

/* #480 - unit tests of the robot control app menu (skeleton) - Tiago Teixeira */

/* Writes `keys` to a temporary file and rewinds it: what the user types */
static FILE *typed(const char *keys)
{
    FILE *in = tmpfile();
    TEST_ASSERT_NOT_NULL(in);
    fputs(keys, in);
    rewind(in);
    return in;
}

/* Reads everything written to a temporary file */
static void read_all(FILE *f, char *out, size_t size)
{
    rewind(f);
    size_t n = fread(out, 1, size - 1, f);
    out[n] = '\0';
}

/* Reads one option from `keys` with options 0..max; `text` gets what was printed */
static int option_from(const char *keys, int max, char *text, size_t size)
{
    FILE *in = typed(keys);
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);

    int option = read_menu_option(in, out, max);

    read_all(out, text, size);
    fclose(in);
    fclose(out);
    return option;
}

/* A valid option is returned */
void test_menu_reads_a_valid_option(void)
{
    char text[512];
    TEST_ASSERT_EQUAL_INT(2, option_from("2\n", MENU_LAST_OPTION, text, sizeof(text)));
    TEST_ASSERT_EQUAL_INT(0, option_from("0\n", MENU_LAST_OPTION, text, sizeof(text)));
    TEST_ASSERT_EQUAL_INT(MENU_LAST_OPTION, option_from("9\n", MENU_LAST_OPTION, text, sizeof(text)));
}

/* §5.2.3 - text instead of a number is refused and asked again */
void test_menu_refuses_text_and_asks_again(void)
{
    char text[512];

    TEST_ASSERT_EQUAL_INT(1, option_from("abc\n1x\n1\n", MENU_LAST_OPTION, text, sizeof(text)));

    TEST_ASSERT_NOT_NULL(strstr(text, "Invalid option"));
}

/* §5.2.3 - numbers out of the list and empty lines are refused */
void test_menu_refuses_out_of_range_and_empty_lines(void)
{
    char text[512];

    TEST_ASSERT_EQUAL_INT(3, option_from("10\n-1\n\n3\n", MENU_LAST_OPTION, text, sizeof(text)));

    TEST_ASSERT_NOT_NULL(strstr(text, "Invalid option"));
}

/* Spaces around the number are cleaned with trim_string */
void test_menu_trims_the_spaces(void)
{
    char text[512];
    TEST_ASSERT_EQUAL_INT(4, option_from("   4   \n", MENU_LAST_OPTION, text, sizeof(text)));
}

/* The end of the input returns -1 */
void test_menu_end_of_input_returns_minus_1(void)
{
    char text[512];
    TEST_ASSERT_EQUAL_INT(-1, option_from("", MENU_LAST_OPTION, text, sizeof(text)));
    TEST_ASSERT_EQUAL_INT(-1, option_from("abc\n", MENU_LAST_OPTION, text, sizeof(text)));
}

/* The menu shows every option and 0 exits */
void test_menu_shows_the_options_and_0_exits(void)
{
    char text[2048];
    AppState state;
    FILE *in = typed("0\n");
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);
    app_state_init(&state);

    TEST_ASSERT_EQUAL_INT(0, run_menu(in, out, &state));

    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL(strstr(text, "Robot Control App"));
    TEST_ASSERT_NOT_NULL(strstr(text, "1) Load the robot stations (USAC03)"));
    TEST_ASSERT_NOT_NULL(strstr(text, "7) Replay a trip (USAC09)"));
    TEST_ASSERT_NOT_NULL(strstr(text, "9) List the events (USAC01)"));
    TEST_ASSERT_NOT_NULL(strstr(text, "0) Exit"));
    app_state_free(&state);
    fclose(in);
    fclose(out);
}

/* The end of the input leaves the menu like 0 */
void test_menu_end_of_input_leaves_the_menu(void)
{
    AppState state;
    FILE *in = typed("");
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);
    app_state_init(&state);

    TEST_ASSERT_EQUAL_INT(0, run_menu(in, out, &state));

    app_state_free(&state);
    fclose(in);
    fclose(out);
}

/* The shared state starts empty and is freed without errors, also twice and NULL */
void test_menu_app_state_starts_empty_and_is_freed(void)
{
    AppState state;
    app_state_init(&state);

    TEST_ASSERT_NULL(state.stations);
    TEST_ASSERT_EQUAL_INT(0, state.station_count);
    TEST_ASSERT_NULL(state.robots);
    TEST_ASSERT_EQUAL_INT(0, state.robot_count);

    app_state_free(&state);
    app_state_free(&state);
    app_state_free(NULL);
}

/* Null arguments do not crash */
void test_menu_null_arguments(void)
{
    TEST_ASSERT_EQUAL_INT(-1, read_menu_option(NULL, NULL, MENU_LAST_OPTION));
    TEST_ASSERT_EQUAL_INT(-1, run_menu(NULL, NULL, NULL));
}
/* USAC04 - option 2 without stations asks to load them first and keeps no robots */
void test_menu_option_2_without_stations_asks_for_them_first(void)
{
    char text[2048];
    AppState state;
    FILE *in = typed("2\n0\n");
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);
    app_state_init(&state);

    TEST_ASSERT_EQUAL_INT(0, run_menu(in, out, &state));

    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL(strstr(text, "Load the robot stations first (option 1)."));
    TEST_ASSERT_NULL(state.robots);
    TEST_ASSERT_EQUAL_INT(0, state.robot_count);
    app_state_free(&state);
    fclose(in);
    fclose(out);
}

/* USAC04 - option 2 imports the robots into the state, with the stations already loaded */
void test_menu_option_2_loads_the_robots(void)
{
    char text[4096];
    AppState state;
    const char *file = "test_menu_robots_tmp.csv";
    FILE *f = fopen(file, "wb");
    TEST_ASSERT_NOT_NULL(f);
    fputs("robot_id;battery;status;station_id;level;longitude;latitude;max_weight_kg;max_volume_l;cooling\n"
          "R0002;87.00;READY;S001;0;-8.65600000;41.18000000;25.00;80.00;0\n"
          "R0005;64.50;READY;S002;1;-8.65300000;41.18200000;25.00;80.00;1\n", f);
    fclose(f);

    app_state_init(&state);
    state.stations = calloc(2, sizeof(Station));          /* as option 1 would leave them */
    TEST_ASSERT_NOT_NULL(state.stations);
    strcpy(state.stations[0].id, "S001");
    state.stations[0].max_capacity = 10;
    strcpy(state.stations[1].id, "S002");
    state.stations[1].max_capacity = 8;
    state.station_count = 2;

    FILE *in = typed("2\ntest_menu_robots_tmp.csv\n0\n");
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);

    TEST_ASSERT_EQUAL_INT(0, run_menu(in, out, &state));

    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "2 robots"), text);
    TEST_ASSERT_EQUAL_INT(2, state.robot_count);
    TEST_ASSERT_EQUAL_STRING("R0005", state.robots[1].id);
    app_state_free(&state);                               /* frees the robots and the stations */
    TEST_ASSERT_NULL(state.robots);
    remove(file);
    fclose(in);
    fclose(out);
}

#if FEATURE_EVENT_TABLE
/* USAC01 - option 9 loads and lists the event table; app_state_free empties it */
void test_menu_option_9_lists_the_events(void)
{
    char text[4096];
    AppState state;
    FILE *in = typed("9\n0\n");
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);
    app_state_init(&state);
    free_event_table();

    TEST_ASSERT_EQUAL_INT(0, run_menu(in, out, &state));

    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL(strstr(text, "Event table (10 of 50):"));
    TEST_ASSERT_NOT_NULL(strstr(text, "5 - Out-of-service elevator"));
    TEST_ASSERT_EQUAL_INT(10, event_count);

    app_state_free(&state);
    TEST_ASSERT_EQUAL_INT(0, event_count);
    fclose(in);
    fclose(out);
}
#endif

/* ---------- options 1, 3, 4, 5 and 6 (#493) ---------- */

#define TMP_STATIONS "test_menu_stations_tmp.csv"
#define TMP_ROBOTS "test_menu_robots_tmp.csv"
#define TMP_ORDERS "test_menu_orders_tmp.csv"
#define TMP_ROUTES "test_menu_routes_tmp.csv"
#define TMP_LOG "test_menu_trip_tmp.log"

/* What the user types to run options 1 to 4 with the temporary files */
#define LOAD_STATIONS "1\n" TMP_STATIONS "\n"
#define LOAD_UP_TO_ORDERS LOAD_STATIONS "2\n" TMP_ROBOTS "\n3\n" TMP_ORDERS "\n"
#define LOAD_UP_TO_ROUTES LOAD_UP_TO_ORDERS "4\n" TMP_ROUTES "\n"

/* Writes a small text file */
static void write_file(const char *path, const char *text)
{
    FILE *f = fopen(path, "wb");
    TEST_ASSERT_NOT_NULL(f);
    fputs(text, f);
    fclose(f);
}

/* Writes one station, one refrigerated robot, one order and its route */
static void write_scenario(void)
{
    write_file(TMP_STATIONS,
               "station_id;name;level;longitude;latitude;max_capacity\n"
               "S001;Station One;0;-8.65600000;41.18000000;10\n");
    write_file(TMP_ROBOTS,
               "robot_id;battery;status;station_id;level;longitude;latitude;max_weight_kg;max_volume_l;cooling\n"
               "R0002;87.00;READY;S001;0;-8.65600000;41.18000000;25.00;80.00;1\n");
    write_file(TMP_ORDERS,
               "order_id;sub_order_id;start_time;delivery_time;robot_id;customer_name;customer_email\n"
               "O0012;31;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana Silva;ana.silva@mail.com\n");
    write_file(TMP_ROUTES,
               "order_id;sub_order_id;stop_order;location_type;location_name;level;longitude;latitude;expected_time\n"
               "O0012;31;1;shop;Continente;0;-8.65512340;41.18101230;2026-12-05 13:52\n"
               "O0012;31;2;delivery;FNAC;0;-8.65484340;41.18130500;2026-12-05 14:20\n");
}

/* Removes every temporary file */
static void remove_scenario(void)
{
    remove(TMP_STATIONS);
    remove(TMP_ROBOTS);
    remove(TMP_ORDERS);
    remove(TMP_ROUTES);
    remove(TMP_LOG);
}

/* Runs the menu with `keys`; `text` gets what was printed */
static void run_keys(AppState *state, const char *keys, char *text, size_t size)
{
    FILE *in = typed(keys);
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);
    TEST_ASSERT_EQUAL_INT(0, run_menu(in, out, state));
    read_all(out, text, size);
    fclose(in);
    fclose(out);
}

/* USAC03 - option 1 has no prerequisite: a file that does not exist loads nothing */
void test_menu_option_1_rejects_a_missing_file(void)
{
    char text[4096];
    AppState state;
    app_state_init(&state);

    run_keys(&state, "1\ntest_menu_no_such_file.csv\n0\n", text, sizeof(text));

    TEST_ASSERT_NOT_NULL(strstr(text, "The file was rejected"));
    TEST_ASSERT_EQUAL_INT(0, state.station_count);
    app_state_free(&state);
}

/* USAC03 - option 1 loads the stations into the state */
void test_menu_option_1_loads_the_stations(void)
{
    char text[8192];
    AppState state;
    app_state_init(&state);
    write_scenario();

    run_keys(&state, LOAD_STATIONS "0\n", text, sizeof(text));

    TEST_ASSERT_EQUAL_INT(1, state.station_count);
    app_state_free(&state);
    remove_scenario();
}

/* USAC05 - option 3 without robots asks for them first */
void test_menu_option_3_without_robots_asks_for_them_first(void)
{
    char text[4096];
    AppState state;
    app_state_init(&state);

    run_keys(&state, "3\n0\n", text, sizeof(text));

    TEST_ASSERT_NOT_NULL(strstr(text, "Load the robots first (option 2)."));
    TEST_ASSERT_EQUAL_INT(0, state.order_count);
    app_state_free(&state);
}

/* USAC05 - option 3 loads the orders into the state */
void test_menu_option_3_loads_the_orders(void)
{
    char text[8192];
    AppState state;
    app_state_init(&state);
    write_scenario();

    run_keys(&state, LOAD_UP_TO_ORDERS "0\n", text, sizeof(text));

    TEST_ASSERT_EQUAL_INT_MESSAGE(1, state.order_count, text);
    app_state_free(&state);
    TEST_ASSERT_NULL(state.orders);
    remove_scenario();
}

#if FEATURE_ROUTES
/* USAC06 - option 4 without orders asks for them first */
void test_menu_option_4_without_orders_asks_for_them_first(void)
{
    char text[4096];
    AppState state;
    app_state_init(&state);

    run_keys(&state, "4\n0\n", text, sizeof(text));

    TEST_ASSERT_NOT_NULL(strstr(text, "Load the orders first (option 3)."));
    TEST_ASSERT_EQUAL_INT(0, state.route_count);
    app_state_free(&state);
}

/* USAC06 - option 4 loads the routes into the state */
void test_menu_option_4_loads_the_routes(void)
{
    char text[16384];
    AppState state;
    app_state_init(&state);
    write_scenario();

    run_keys(&state, LOAD_UP_TO_ROUTES "0\n", text, sizeof(text));

    TEST_ASSERT_EQUAL_INT_MESSAGE(1, state.route_count, text);
    TEST_ASSERT_EQUAL_INT(4, state.routes[0].n_steps);
    app_state_free(&state);
    TEST_ASSERT_NULL(state.routes);
    remove_scenario();
}
#endif

#if FEATURE_STEP_TABLES
/* USAC07 - option 5 without routes asks for them first and creates no tables */
void test_menu_option_5_without_routes_asks_for_them_first(void)
{
    char text[4096];
    AppState state;
    app_state_init(&state);

    run_keys(&state, "5\n0\n", text, sizeof(text));

    TEST_ASSERT_NOT_NULL(strstr(text, "Load the routes first (option 4)."));
    TEST_ASSERT_NULL(state.step_tables);
    app_state_free(&state);
}

/* USAC07/USAC02 - option 5 creates the tables and assigns one to every step */
void test_menu_option_5_assigns_the_step_tables(void)
{
    char text[16384];
    AppState state;
    app_state_init(&state);
    write_scenario();

    run_keys(&state, LOAD_UP_TO_ROUTES "5\n5\n0\n", text, sizeof(text)); /* twice: same tables */

    TEST_ASSERT_EQUAL_INT(STEP_TABLES_COUNT, state.step_table_count);
    TEST_ASSERT_EQUAL_INT(1, state.route_count);
    for (int s = 0; s < state.routes[0].n_steps; s++) {
        TEST_ASSERT_NOT_EQUAL(0, state.routes[0].steps[s].table_id);
    }
    app_state_free(&state);
    remove_scenario();
}
#endif

#if FEATURE_TRIP_SIMULATION
/* USAC08 - option 6 without routes asks for them first */
void test_menu_option_6_without_routes_asks_for_them_first(void)
{
    char text[4096];
    AppState state;
    app_state_init(&state);

    run_keys(&state, "6\n0\n", text, sizeof(text));

    TEST_ASSERT_NOT_NULL(strstr(text, "Load the routes first (option 4)."));
    app_state_free(&state);
}

/* USAC08 - option 6 before option 5 asks for the step event tables */
void test_menu_option_6_without_tables_asks_for_option_5(void)
{
    char text[16384];
    AppState state;
    app_state_init(&state);
    write_scenario();

    run_keys(&state, LOAD_UP_TO_ROUTES "6\n0\n", text, sizeof(text));

    TEST_ASSERT_NOT_NULL(strstr(text, "Assign the step event tables first (option 5)."));
    app_state_free(&state);
    remove_scenario();
}

/* USAC08 - option 6 simulates a loaded route, writes the log and keeps the data */
void test_menu_option_6_simulates_a_trip(void)
{
    char text[32768];
    AppState state;
    app_state_init(&state);
    write_scenario();

    run_keys(&state, LOAD_UP_TO_ROUTES "5\n6\n2\n1\n" TMP_LOG "\n0\n", text, sizeof(text));

    TEST_ASSERT_NOT_NULL(strstr(text, "order O0012, sub-order 31"));
    TEST_ASSERT_NOT_NULL(strstr(text, "Log written to " TMP_LOG));
    TEST_ASSERT_EQUAL_INT(1, state.order_count);
    TEST_ASSERT_EQUAL_INT(1, state.route_count);
    app_state_free(&state);
    remove_scenario();
}
#endif

#if FEATURE_BATCH_SIMULATION
/* USAC10 - option 8 without routes asks for them first, and the menu comes back */
void test_menu_option_8_without_routes_asks_for_them_first(void)
{
    char text[4096];
    AppState state;
    app_state_init(&state);

    run_keys(&state, "8\n0\n", text, sizeof(text));

    const char *asked = strstr(text, "Load the routes first (option 4).");
    TEST_ASSERT_NOT_NULL(asked);
    TEST_ASSERT_NOT_NULL(strstr(asked, "0) Exit"));   /* menu again */
    app_state_free(&state);
}

/* USAC10 - option 8 before option 5 asks for the step event tables */
void test_menu_option_8_without_tables_asks_for_option_5(void)
{
    char text[16384];
    AppState state;
    app_state_init(&state);
    write_scenario();

    run_keys(&state, LOAD_UP_TO_ROUTES "8\n0\n", text, sizeof(text));

    TEST_ASSERT_NOT_NULL(strstr(text, "Assign the step event tables first (option 5)."));
    app_state_free(&state);
    remove_scenario();
}

/* USAC10 - option 8 refuses a wrong set, runs the batch on the loaded routes and shows the statistics */
void test_menu_option_8_runs_the_batch_with_statistics(void)
{
    char text[32768];
    AppState state;
    app_state_init(&state);
    write_scenario();

    run_keys(&state, LOAD_UP_TO_ROUTES "5\n8\n31,31\nall\n0\n", text, sizeof(text));

    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "Invalid set: An order cannot be chosen twice."), text);
    TEST_ASSERT_NOT_NULL(strstr(text, "Trip 1/1: order 31, robot R0002"));
    const char *stats = strstr(text, "=== Batch simulation statistics ===");
    TEST_ASSERT_NOT_NULL(stats);
    TEST_ASSERT_NOT_NULL(strstr(stats, "Trips simulated: 1"));
    TEST_ASSERT_NOT_NULL(strstr(stats, "0) Exit"));   /* menu again */
    TEST_ASSERT_EQUAL_INT(1, state.route_count);      /* the routes stay loaded */
    app_state_free(&state);
    remove_scenario();
}
#endif
