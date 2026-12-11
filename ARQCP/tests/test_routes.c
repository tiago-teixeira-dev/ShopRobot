#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "asm.h"
#include "unity.h"
#include "../src/config.h"

/* USAC06 - tests of the routes import - Gonçalo Leite
 * Written before the code (#433); they run when FEATURE_ROUTES is 1. */

#if FEATURE_ROUTES

#include "../src/routes.h"

#define TEST_FILE "test_routes_tmp.csv"
#define HEADER ROUTES_HEADER "\n"

/* Rows of the USLP18 sample (doc/USLP18/samples/export-route.csv) */
#define R31 \
    "O0012;31;1;shop;Continente;0;-8.65512340;41.18101230;2026-12-05 13:52\n" \
    "O0012;31;2;elevator;elevator -2;0;-8.65470000;41.18120000;2026-12-05 14:09\n" \
    "O0012;31;3;elevator;elevator -2;1;-8.65470000;41.18120000;2026-12-05 14:14\n" \
    "O0012;31;4;shop;Pingo Doce;1;-8.65390000;41.18150000;2026-12-05 14:22\n" \
    "O0012;31;5;elevator;elevator -2;1;-8.65470000;41.18120000;2026-12-05 14:40\n" \
    "O0012;31;6;elevator;elevator -2;0;-8.65470000;41.18120000;2026-12-05 14:45\n" \
    "O0012;31;7;delivery;FNAC;0;-8.65484340;41.18130500;2026-12-05 15:00\n"
#define R32 \
    "O0012;32;1;shop;Worten;0;-8.65430000;41.18090000;2026-12-05 14:30\n" \
    "O0012;32;2;delivery;FNAC;0;-8.65484340;41.18130500;2026-12-05 15:00\n"
#define R33 \
    "O0015;33;1;shop;Zara;1;-8.65350000;41.18170000;2026-12-05 16:40\n" \
    "O0015;33;2;elevator;elevator -1;1;-8.65410000;41.18160000;2026-12-05 17:05\n" \
    "O0015;33;3;elevator;elevator -1;0;-8.65410000;41.18160000;2026-12-05 17:10\n" \
    "O0015;33;4;delivery;Starbucks;0;-8.65520000;41.18140000;2026-12-05 17:30\n"
#define SAMPLE HEADER R31 R32 R33

/* Fleet loaded by USAC04 */
static const Robot ROBOTS[3] = {
    {.id = "R0002", .station_id = "S001", .status = "READY"},
    {.id = "R0003", .station_id = "S001", .status = "BUSY"},
    {.id = "R0005", .station_id = "S002", .status = "READY"}
};

/* Sub-orders loaded by USAC05 (doc/USLP18/samples/export-orders-robot.csv) */
static const SubOrder ORDERS[3] = {
    {.order_id = "O0012", .sub_order_id = 31, .start_time = "2026-12-05 13:41",
     .delivery_time = "2026-12-05 15:00", .robot_id = "R0002"},
    {.order_id = "O0012", .sub_order_id = 32, .start_time = "2026-12-05 14:05",
     .delivery_time = "2026-12-05 15:00", .robot_id = "R0005"},
    {.order_id = "O0015", .sub_order_id = 33, .start_time = "2026-12-05 16:20",
     .delivery_time = "2026-12-05 17:30", .robot_id = "R0003"}
};

/* Writes the test file */
static void write_file(const char *path, const char *content)
{
    FILE *f = fopen(path, "wb");
    TEST_ASSERT_NOT_NULL(f);
    fputs(content, f);
    fclose(f);
}

/* Loads `content` with the given orders and robots; returns what load_routes returned */
static int load_with(const char *content, const SubOrder *orders, int n_orders,
                     const Robot *robots, int n_robots, Route **routes, int *count,
                     char *error, int size)
{
    write_file(TEST_FILE, content);
    int result = load_routes(TEST_FILE, orders, n_orders, robots, n_robots, routes, count, error, size);
    remove(TEST_FILE);
    return result;
}

/* Checks that the file is rejected with the message and that nothing is kept */
static void assert_rejected(const char *content, const char *message_part)
{
    Route *routes = NULL;
    int count = -1;
    char error[200] = "";

    TEST_ASSERT_EQUAL_INT(0, load_with(content, ORDERS, 3, ROBOTS, 3, &routes, &count,
                                       error, sizeof(error)));
    TEST_ASSERT_NULL(routes);
    TEST_ASSERT_EQUAL_INT(0, count);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(error, message_part), error);
}

/* Checks that the file is loaded with `expected` routes */
static Route *assert_loaded(const char *content, int expected)
{
    Route *routes = NULL;
    int count = 0;
    char error[200] = "";

    TEST_ASSERT_EQUAL_INT_MESSAGE(1, load_with(content, ORDERS, 3, ROBOTS, 3, &routes, &count,
                                               error, sizeof(error)), error);
    TEST_ASSERT_EQUAL_INT(expected, count);
    return routes;
}

/* Checks one step */
static void assert_step(const RouteStep *s, RouteStepType type, const char *from, const char *to,
                        double level, int minutes)
{
    TEST_ASSERT_EQUAL_INT(type, s->type);
    TEST_ASSERT_EQUAL_STRING(from, s->from);
    TEST_ASSERT_EQUAL_STRING(to, s->to);
    TEST_ASSERT_TRUE_MESSAGE(s->level == level, "level of the step");   /* 0, 1, -1: exact values */
    TEST_ASSERT_EQUAL_INT(minutes, s->minutes);
}

/* Reads the whole stream */
static void read_all(FILE *f, char *out, size_t size)
{
    rewind(f);
    size_t n = fread(out, 1, size - 1, f);
    out[n] = '\0';
}

/* AC1 - every route of the sample is loaded, with its sub-order, robot and station */
void test_routes_sample_file_loads_every_route(void)
{
    Route *routes = assert_loaded(SAMPLE, 3);

    TEST_ASSERT_EQUAL_STRING("O0012", routes[0].order_id);
    TEST_ASSERT_EQUAL_INT(31, routes[0].sub_order_id);
    TEST_ASSERT_EQUAL_STRING("R0002", routes[0].robot_id);
    TEST_ASSERT_EQUAL_STRING("S001", routes[0].station_id);
    TEST_ASSERT_EQUAL_INT(32, routes[1].sub_order_id);
    TEST_ASSERT_EQUAL_STRING("R0005", routes[1].robot_id);
    TEST_ASSERT_EQUAL_STRING("S002", routes[1].station_id);
    TEST_ASSERT_EQUAL_STRING("O0015", routes[2].order_id);
    TEST_ASSERT_EQUAL_INT(33, routes[2].sub_order_id);
    free_routes(routes, 3);
}

/* AC5 - the route of the statement example: shop, elevator, shop, elevator, delivery spot.
 * A move takes the time between leaving the last place and the expected time of the next one. */
void test_routes_steps_of_a_route_with_two_shops_and_two_level_changes(void)
{
    Route *routes = assert_loaded(SAMPLE, 3);
    const Route *r = &routes[0];

    TEST_ASSERT_EQUAL_INT(10, r->n_steps);
    assert_step(&r->steps[0], ROUTE_STEP_MOVE, "S001", "Continente", 0, 11);          /* 13:41 -> 13:52 */
    assert_step(&r->steps[1], ROUTE_STEP_SHOP, "Continente", "Continente", 0, 10);
    assert_step(&r->steps[2], ROUTE_STEP_MOVE, "Continente", "elevator -2", 0, 7);    /* 14:02 -> 14:09 */
    assert_step(&r->steps[3], ROUTE_STEP_ELEVATOR, "elevator -2", "elevator -2", 1, 5);
    assert_step(&r->steps[4], ROUTE_STEP_MOVE, "elevator -2", "Pingo Doce", 1, 8);    /* 14:14 -> 14:22 */
    assert_step(&r->steps[5], ROUTE_STEP_SHOP, "Pingo Doce", "Pingo Doce", 1, 10);
    assert_step(&r->steps[6], ROUTE_STEP_MOVE, "Pingo Doce", "elevator -2", 1, 8);    /* 14:32 -> 14:40 */
    assert_step(&r->steps[7], ROUTE_STEP_ELEVATOR, "elevator -2", "elevator -2", 0, 5);
    assert_step(&r->steps[8], ROUTE_STEP_MOVE, "elevator -2", "FNAC", 0, 15);         /* 14:45 -> 15:00 */
    assert_step(&r->steps[9], ROUTE_STEP_DELIVERY, "FNAC", "FNAC", 0, 10);
    free_routes(routes, 3);
}

/* AC5 - a route with one shop: move, shop, move, delivery */
void test_routes_steps_of_a_route_with_one_shop(void)
{
    Route *routes = assert_loaded(SAMPLE, 3);
    const Route *r = &routes[1];

    TEST_ASSERT_EQUAL_INT(4, r->n_steps);
    assert_step(&r->steps[0], ROUTE_STEP_MOVE, "S002", "Worten", 0, 25);              /* 14:05 -> 14:30 */
    assert_step(&r->steps[1], ROUTE_STEP_SHOP, "Worten", "Worten", 0, 10);
    assert_step(&r->steps[2], ROUTE_STEP_MOVE, "Worten", "FNAC", 0, 20);              /* 14:40 -> 15:00 */
    assert_step(&r->steps[3], ROUTE_STEP_DELIVERY, "FNAC", "FNAC", 0, 10);
    free_routes(routes, 3);
}

/* AC5 - every route starts at the station of the robot, every move is followed by its stop
 * (shop 10 min, elevator 5 min, delivery spot 10 min) and the last step is the delivery */
void test_routes_every_move_is_followed_by_its_stop(void)
{
    Route *routes = assert_loaded(SAMPLE, 3);

    for (int i = 0; i < 3; i++) {
        const Route *r = &routes[i];
        TEST_ASSERT_TRUE(r->n_steps >= 2);
        TEST_ASSERT_EQUAL_INT(0, r->n_steps % 2);
        TEST_ASSERT_EQUAL_STRING(r->station_id, r->steps[0].from);
        for (int k = 0; k < r->n_steps; k += 2) {
            const RouteStep *move = &r->steps[k];
            const RouteStep *stop = &r->steps[k + 1];
            TEST_ASSERT_EQUAL_INT(ROUTE_STEP_MOVE, move->type);
            TEST_ASSERT_EQUAL_STRING(move->to, stop->from);
            switch (stop->type) {
            case ROUTE_STEP_SHOP:     TEST_ASSERT_EQUAL_INT(SHOP_MINUTES, stop->minutes); break;
            case ROUTE_STEP_ELEVATOR: TEST_ASSERT_EQUAL_INT(ELEVATOR_MINUTES, stop->minutes); break;
            case ROUTE_STEP_DELIVERY: TEST_ASSERT_EQUAL_INT(DELIVERY_MINUTES, stop->minutes); break;
            default:                  TEST_FAIL_MESSAGE("a move is followed by another move");
            }
        }
        TEST_ASSERT_EQUAL_INT(ROUTE_STEP_DELIVERY, r->steps[r->n_steps - 1].type);
    }
    free_routes(routes, 3);
}

/* AC1 - lines ending with \r\n and a last line without line break are accepted */
void test_routes_crlf_and_last_line_without_line_break_are_accepted(void)
{
    Route *routes = assert_loaded(
        ROUTES_HEADER "\r\n"
        "O0012;32;1;shop;Worten;0;-8.65430000;41.18090000;2026-12-05 14:30\r\n"
        "O0012;32;2;delivery;FNAC;0;-8.65484340;41.18130500;2026-12-05 15:00", 1);

    TEST_ASSERT_EQUAL_INT(4, routes[0].n_steps);
    free_routes(routes, 1);
}

/* AC1 - the text of the fields is cleaned with trim_string */
void test_routes_spaces_around_fields_are_cleaned_with_trim_string(void)
{
    Route *routes = assert_loaded(HEADER
        " O0012 ; 32 ;1; shop ;  Worten   Gaia  ;0;-8.65430000;41.18090000; 2026-12-05 14:30 \n"
        "O0012;32;2;delivery;FNAC;0;-8.65484340;41.18130500;2026-12-05 15:00\n", 1);

    TEST_ASSERT_EQUAL_STRING("Worten Gaia", routes[0].steps[0].to);
    TEST_ASSERT_EQUAL_INT(ROUTE_STEP_SHOP, routes[0].steps[1].type);
    free_routes(routes, 1);
}

/* AC2 - wrong header, missing, empty or header-only file */
void test_routes_wrong_header_or_empty_file_is_rejected(void)
{
    Route *routes = NULL;
    int count = -1;
    char error[200] = "";

    assert_rejected("order;sub;stop\n" R32, "line 1: wrong header");
    assert_rejected("", "the file is empty");
    assert_rejected(HEADER, "the file has no routes");

    TEST_ASSERT_EQUAL_INT(0, load_routes("no_such_routes_file.csv", ORDERS, 3, ROBOTS, 3,
                                         &routes, &count, error, sizeof(error)));
    TEST_ASSERT_NULL(routes);
    TEST_ASSERT_EQUAL_INT(0, count);
    TEST_ASSERT_NOT_NULL(strstr(error, "cannot open the file"));
}

/* AC2 - wrong number of fields or an empty field */
void test_routes_wrong_number_of_fields_or_empty_field_is_rejected(void)
{
    assert_rejected(HEADER "O0012;32;1;shop;Worten;0;-8.65430000;41.18090000\n",
                    "line 2: wrong number of fields (9 expected)");
    assert_rejected(HEADER "O0012;32;1;shop;Worten;0;-8.65430000;41.18090000;2026-12-05 14:30;x\n",
                    "line 2: wrong number of fields (9 expected)");
    assert_rejected(HEADER "O0012;32;1;shop;;0;-8.65430000;41.18090000;2026-12-05 14:30\n",
                    "line 2: empty location_name");
    assert_rejected(HEADER "O0012;32;1;shop;Worten;0;;41.18090000;2026-12-05 14:30\n",
                    "line 2: empty longitude");
}

/* AC2 - values that are not valid */
void test_routes_invalid_values_are_rejected(void)
{
    assert_rejected(HEADER "O0012;32;1;cinema;Worten;0;-8.65430000;41.18090000;2026-12-05 14:30\n",
                    "line 2: location_type must be shop, elevator or delivery");
    assert_rejected(HEADER "O0012;32;x;shop;Worten;0;-8.65430000;41.18090000;2026-12-05 14:30\n",
                    "line 2: stop_order must be a whole number greater than 0");
    assert_rejected(HEADER "O0012;abc;1;shop;Worten;0;-8.65430000;41.18090000;2026-12-05 14:30\n",
                    "line 2: sub_order_id must be a whole number greater than 0");
    assert_rejected(HEADER "O0012;32;1;shop;Worten;one;-8.65430000;41.18090000;2026-12-05 14:30\n",
                    "line 2: level must be a number");
    assert_rejected(HEADER "O0012;32;1;shop;Worten;0;-200;41.18090000;2026-12-05 14:30\n",
                    "line 2: longitude must be a number from -180 to 180");
    assert_rejected(HEADER "O0012;32;1;shop;Worten;0;-8.65430000;95;2026-12-05 14:30\n",
                    "line 2: latitude must be a number from -90 to 90");
    assert_rejected(HEADER "O0012;32;1;shop;Worten;0;-8.65430000;41.18090000;2026-13-05 14:30\n",
                    "line 2: expected_time must be a real date and time YYYY-MM-DD HH:MM");
    assert_rejected(HEADER "O0012;32;1;shop;Worten;0;-8.65430000;41.18090000;05/12/2026 14:30\n",
                    "line 2: expected_time must be a real date and time YYYY-MM-DD HH:MM");
}

/* AC2 - the stops of a route are 1, 2, 3, ... in a row; a route cannot appear twice */
void test_routes_stop_order_out_of_sequence_is_rejected(void)
{
    assert_rejected(HEADER
        "O0012;32;1;shop;Worten;0;-8.65430000;41.18090000;2026-12-05 14:30\n"
        "O0012;32;3;delivery;FNAC;0;-8.65484340;41.18130500;2026-12-05 15:00\n",
        "line 3: stop 3 of sub-order 32 of order O0012 (2 expected)");
    assert_rejected(HEADER
        "O0012;32;2;shop;Worten;0;-8.65430000;41.18090000;2026-12-05 14:30\n",
        "line 2: stop 2 of sub-order 32 of order O0012 (1 expected)");
    assert_rejected(HEADER R32 R33 R32, "line 8: repeated route of sub-order 32 of order O0012");
}

/* AC2 - a level change is two elevator lines of the same elevator on two different levels */
void test_routes_elevator_lines_not_in_pairs_are_rejected(void)
{
    assert_rejected(HEADER
        "O0015;33;1;elevator;elevator -1;1;-8.65410000;41.18160000;2026-12-05 17:05\n"
        "O0015;33;2;delivery;Starbucks;0;-8.65520000;41.18140000;2026-12-05 17:30\n",
        "line 3: an elevator line must be followed by the line of the same elevator on the new level");
    assert_rejected(HEADER
        "O0015;33;1;elevator;elevator -1;1;-8.65410000;41.18160000;2026-12-05 17:05\n"
        "O0015;33;2;elevator;elevator -1;1;-8.65410000;41.18160000;2026-12-05 17:10\n"
        "O0015;33;3;delivery;Starbucks;1;-8.65520000;41.18140000;2026-12-05 17:30\n",
        "line 3: an elevator line must be followed by the line of the same elevator on the new level");
}

/* AC2 - the expected time of a stop cannot be before the time the robot left the last place */
void test_routes_time_going_back_is_rejected(void)
{
    assert_rejected(HEADER
        "O0012;32;1;shop;Worten;0;-8.65430000;41.18090000;2026-12-05 14:30\n"
        "O0012;32;2;delivery;FNAC;0;-8.65484340;41.18130500;2026-12-05 14:35\n",
        "line 3: expected_time is before the robot can arrive (14:40)");
    assert_rejected(HEADER
        "O0012;32;1;shop;Worten;0;-8.65430000;41.18090000;2026-12-05 13:00\n"
        "O0012;32;2;delivery;FNAC;0;-8.65484340;41.18130500;2026-12-05 15:00\n",
        "line 2: expected_time is before the robot can arrive (14:05)");
}

/* AC3 - the order and the sub-order of every line must be loaded (USAC05) */
void test_routes_unknown_order_or_sub_order_is_rejected(void)
{
    assert_rejected(HEADER "O9999;32;1;delivery;FNAC;0;-8.65484340;41.18130500;2026-12-05 15:00\n",
                    "line 2: sub-order 32 of order O9999 is not loaded");
    assert_rejected(HEADER "O0012;99;1;delivery;FNAC;0;-8.65484340;41.18130500;2026-12-05 15:00\n",
                    "line 2: sub-order 99 of order O0012 is not loaded");
    assert_rejected(HEADER "O0015;31;1;delivery;FNAC;0;-8.65484340;41.18130500;2026-12-05 15:00\n",
                    "line 2: sub-order 31 of order O0015 is not loaded");
}

/* AC3 - the robot of the sub-order must be in the fleet (USAC04) */
void test_routes_robot_not_loaded_is_rejected(void)
{
    static const Robot ONLY_R0002[1] = { {.id = "R0002", .station_id = "S001", .status = "READY"} };
    Route *routes = NULL;
    int count = -1;
    char error[200] = "";

    TEST_ASSERT_EQUAL_INT(0, load_with(HEADER R31 R32, ORDERS, 3, ONLY_R0002, 1, &routes, &count,
                                       error, sizeof(error)));
    TEST_ASSERT_NULL(routes);
    TEST_ASSERT_EQUAL_INT(0, count);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(error, "line 9: robot R0005 of sub-order 32 is not loaded"), error);
}

/* AC3 - without orders or robots loaded nothing can be imported */
void test_routes_no_orders_or_robots_loaded_is_rejected(void)
{
    Route *routes = NULL;
    int count = -1;
    char error[200] = "";

    TEST_ASSERT_EQUAL_INT(0, load_with(SAMPLE, NULL, 0, ROBOTS, 3, &routes, &count, error, sizeof(error)));
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(error, "load the orders first (USAC05)"), error);
    TEST_ASSERT_EQUAL_INT(0, load_with(SAMPLE, ORDERS, 3, NULL, 0, &routes, &count, error, sizeof(error)));
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(error, "load the robots first (USAC04)"), error);
    TEST_ASSERT_NULL(routes);
    TEST_ASSERT_EQUAL_INT(0, count);
}

/* AC4 - the last stop of every route is the delivery spot, and only the last one */
void test_routes_route_not_ending_at_the_delivery_spot_is_rejected(void)
{
    assert_rejected(HEADER
        "O0012;32;1;shop;Worten;0;-8.65430000;41.18090000;2026-12-05 14:30\n",
        "route of sub-order 32 of order O0012 does not end at the delivery spot");
    assert_rejected(HEADER
        "O0012;32;1;shop;Worten;0;-8.65430000;41.18090000;2026-12-05 14:30\n" R33,
        "route of sub-order 32 of order O0012 does not end at the delivery spot");
    assert_rejected(HEADER
        "O0012;32;1;delivery;FNAC;0;-8.65484340;41.18130500;2026-12-05 14:30\n"
        "O0012;32;2;shop;Worten;0;-8.65430000;41.18090000;2026-12-05 14:50\n",
        "line 3: the delivery spot must be the last stop of the route");
}

/* Valid lines before a wrong line are not kept, and null arguments are refused */
void test_routes_null_arguments_and_free_accept_null(void)
{
    Route *routes = NULL;
    int count = -1;
    char error[200] = "";

    assert_rejected(SAMPLE "O0015;33;5;shop;Zara;1;-8.65350000;41.18170000;2026-12-05 18:00\n",
                    "line 15");
    TEST_ASSERT_EQUAL_INT(0, load_routes(NULL, ORDERS, 3, ROBOTS, 3, &routes, &count, error, sizeof(error)));
    TEST_ASSERT_EQUAL_INT(0, load_routes(TEST_FILE, ORDERS, 3, ROBOTS, 3, NULL, &count, error, sizeof(error)));
    TEST_ASSERT_EQUAL_INT(0, load_routes(TEST_FILE, ORDERS, 3, ROBOTS, 3, &routes, NULL, error, sizeof(error)));
    free_routes(NULL, 0);
    free_routes(NULL, 3);
}

/* The routes are listed with every step */
void test_routes_print_lists_every_route_and_step(void)
{
    char text[4096];
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);
    Route *routes = assert_loaded(SAMPLE, 3);

    print_routes(out, routes, 3);
    read_all(out, text, sizeof(text));
    fclose(out);

    TEST_ASSERT_NOT_NULL(strstr(text, "Order O0012, sub-order 31, robot R0002 (10 steps)"));
    TEST_ASSERT_NOT_NULL(strstr(text, "Move S001 -> Continente"));
    TEST_ASSERT_NOT_NULL(strstr(text, "Elevator elevator -2 to level 1"));
    TEST_ASSERT_NOT_NULL(strstr(text, "Delivery FNAC"));
    TEST_ASSERT_NOT_NULL(strstr(text, "Order O0015, sub-order 33, robot R0003 (6 steps)"));
    TEST_ASSERT_EQUAL_STRING("Shop", route_step_name(ROUTE_STEP_SHOP));
    free_routes(routes, 3);
}

/* What the user types, in a temporary file */
static FILE *typed(const char *keys)
{
    FILE *in = tmpfile();
    TEST_ASSERT_NOT_NULL(in);
    fputs(keys, in);
    rewind(in);
    return in;
}

/* Runs the console option with the typed text; the output is added to `out` */
static int run_console(const char *keys, FILE *out, Route **routes, int *count)
{
    FILE *in = typed(keys);
    int result = import_routes_from_console(in, out, ORDERS, 3, ROBOTS, 3, routes, count);
    fclose(in);
    return result;
}

/* Console: imports the typed path and lists the routes; a new file replaces the routes */
void test_routes_console_imports_and_replaces_the_routes(void)
{
    char text[8192];
    Route *routes = NULL;
    int count = 0;
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);

    write_file(TEST_FILE, SAMPLE);
    TEST_ASSERT_EQUAL_INT(1, run_console(TEST_FILE "\n", out, &routes, &count));
    TEST_ASSERT_EQUAL_INT(3, count);

    write_file(TEST_FILE, HEADER R32);           /* a new file replaces the routes */
    TEST_ASSERT_EQUAL_INT(1, run_console(TEST_FILE "\n", out, &routes, &count));
    TEST_ASSERT_EQUAL_INT(1, count);
    TEST_ASSERT_EQUAL_INT(32, routes[0].sub_order_id);

    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL(strstr(text, "Routes loaded: 3"));
    TEST_ASSERT_NOT_NULL(strstr(text, "Order O0012, sub-order 31, robot R0002 (10 steps)"));
    TEST_ASSERT_NOT_NULL(strstr(text, "Routes loaded: 1"));

    remove(TEST_FILE);
    free_routes(routes, count);
    fclose(out);
}

/* Console: Enter (or only spaces) uses the default file export-route.csv */
void test_routes_console_empty_path_uses_the_default_file(void)
{
    Route *routes = NULL;
    int count = 0;
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);

    FILE *existing = fopen(ROUTES_DEFAULT_PATH, "rb");
    if (existing != NULL) {                      /* never touch a real file of the user */
        fclose(existing);
        fclose(out);
        TEST_IGNORE_MESSAGE("export-route.csv already exists in this folder");
    }
    write_file(ROUTES_DEFAULT_PATH, HEADER R32);
    TEST_ASSERT_EQUAL_INT(1, run_console("   \n", out, &routes, &count));
    TEST_ASSERT_EQUAL_INT(1, count);

    remove(ROUTES_DEFAULT_PATH);
    free_routes(routes, count);
    fclose(out);
}

/* Console: a rejected file keeps the routes loaded before; the end of the input returns 0 */
void test_routes_console_rejected_file_keeps_the_routes(void)
{
    char text[4096];
    Route *routes = NULL;
    int count = 0;
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);

    write_file(TEST_FILE, HEADER R32);
    TEST_ASSERT_EQUAL_INT(1, run_console(TEST_FILE "\n", out, &routes, &count));

    write_file(TEST_FILE, HEADER "O9999;1;1;delivery;FNAC;0;-8.6;41.1;2026-12-05 15:00\n");
    TEST_ASSERT_EQUAL_INT(0, run_console(TEST_FILE "\n", out, &routes, &count));
    TEST_ASSERT_EQUAL_INT(1, count);
    TEST_ASSERT_EQUAL_INT(32, routes[0].sub_order_id);

    TEST_ASSERT_EQUAL_INT(0, run_console("", out, &routes, &count));   /* end of the input */
    TEST_ASSERT_EQUAL_INT(1, count);

    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL(strstr(text, "The file was rejected: line 2: sub-order 1 of order O9999 is not loaded"));

    remove(TEST_FILE);
    free_routes(routes, count);
    fclose(out);
}

#endif
