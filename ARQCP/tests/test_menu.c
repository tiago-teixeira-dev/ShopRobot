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

/* An option not linked yet says so and the menu comes back */
void test_menu_option_not_linked_yet_comes_back_to_the_menu(void)
{
    char text[4096];
    AppState state;
    FILE *in = typed("3\n0\n");
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);
    app_state_init(&state);

    TEST_ASSERT_EQUAL_INT(0, run_menu(in, out, &state));

    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL(strstr(text, "This option is not linked yet."));
    TEST_ASSERT_NOT_NULL(strstr(strstr(text, "not linked yet."), "0) Exit"));   /* menu again */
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
