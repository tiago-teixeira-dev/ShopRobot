#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "asm.h"
#include "unity.h"
#include "../src/config.h"

/* USAC07 - tests of the assignment of the step event tables - Gonçalo Leite
 * Written before the code (#439); they run when FEATURE_STEP_TABLES is 1. */

#if FEATURE_STEP_TABLES

#include "../src/step_assign.h"

#define TEST_FILE "test_step_assign_tmp.csv"

/* The routes of the USLP18 sample (doc/USLP18/samples/export-route.csv): 10 + 4 + 6 = 20 steps */
#define SAMPLE ROUTES_HEADER "\n" \
    "O0012;31;1;shop;Continente;0;-8.65512340;41.18101230;2026-12-05 13:52\n" \
    "O0012;31;2;elevator;elevator -2;0;-8.65470000;41.18120000;2026-12-05 14:09\n" \
    "O0012;31;3;elevator;elevator -2;1;-8.65470000;41.18120000;2026-12-05 14:14\n" \
    "O0012;31;4;shop;Pingo Doce;1;-8.65390000;41.18150000;2026-12-05 14:22\n" \
    "O0012;31;5;elevator;elevator -2;1;-8.65470000;41.18120000;2026-12-05 14:40\n" \
    "O0012;31;6;elevator;elevator -2;0;-8.65470000;41.18120000;2026-12-05 14:45\n" \
    "O0012;31;7;delivery;FNAC;0;-8.65484340;41.18130500;2026-12-05 15:00\n" \
    "O0012;32;1;shop;Worten;0;-8.65430000;41.18090000;2026-12-05 14:30\n" \
    "O0012;32;2;delivery;FNAC;0;-8.65484340;41.18130500;2026-12-05 15:00\n" \
    "O0015;33;1;shop;Zara;1;-8.65350000;41.18170000;2026-12-05 16:40\n" \
    "O0015;33;2;elevator;elevator -1;1;-8.65410000;41.18160000;2026-12-05 17:05\n" \
    "O0015;33;3;elevator;elevator -1;0;-8.65410000;41.18160000;2026-12-05 17:10\n" \
    "O0015;33;4;delivery;Starbucks;0;-8.65520000;41.18140000;2026-12-05 17:30\n"
#define SAMPLE_STEPS 20

static const Robot ROBOTS[3] = {
    {.id = "R0002", .station_id = "S001", .status = "READY"},
    {.id = "R0003", .station_id = "S001", .status = "BUSY"},
    {.id = "R0005", .station_id = "S002", .status = "READY"}
};

static const SubOrder ORDERS[3] = {
    {.order_id = "O0012", .sub_order_id = 31, .start_time = "2026-12-05 13:41", .robot_id = "R0002"},
    {.order_id = "O0012", .sub_order_id = 32, .start_time = "2026-12-05 14:05", .robot_id = "R0005"},
    {.order_id = "O0015", .sub_order_id = 33, .start_time = "2026-12-05 16:20", .robot_id = "R0003"}
};

/* Loads the routes of the sample with USAC06 */
static Route *sample_routes(int *count)
{
    Route *routes = NULL;
    char error[200] = "";
    FILE *f = fopen(TEST_FILE, "wb");
    TEST_ASSERT_NOT_NULL(f);
    fputs(SAMPLE, f);
    fclose(f);
    TEST_ASSERT_EQUAL_INT_MESSAGE(1, load_routes(TEST_FILE, ORDERS, 3, ROBOTS, 3, &routes, count,
                                                 error, sizeof(error)), error);
    remove(TEST_FILE);
    return routes;
}

/* Copies the tables of USAC02 except the one of `left_out`; returns how many were copied */
static int tables_without(StepEventTable *all, int n_all, StepTableType left_out, StepEventTable *out)
{
    int n = 0;
    for (int i = 0; i < n_all; i++) {
        if (all[i].type != left_out) {
            out[n++] = all[i];                   /* the copy shares the entries; only `all` is freed */
        }
    }
    return n;
}

/* Reads the whole stream */
static void read_all(FILE *f, char *out, size_t size)
{
    rewind(f);
    size_t n = fread(out, 1, size - 1, f);
    out[n] = '\0';
}

/* Each type of route step uses the table of the same type (§5.2.6.3) */
void test_step_assign_each_step_type_uses_the_table_of_its_type(void)
{
    TEST_ASSERT_EQUAL_INT(STEP_TABLE_MOVING, route_step_table_type(ROUTE_STEP_MOVE));
    TEST_ASSERT_EQUAL_INT(STEP_TABLE_PAUSING, route_step_table_type(ROUTE_STEP_SHOP));
    TEST_ASSERT_EQUAL_INT(STEP_TABLE_STOPPING, route_step_table_type(ROUTE_STEP_DELIVERY));
    TEST_ASSERT_EQUAL_INT(STEP_TABLE_CHANGING, route_step_table_type(ROUTE_STEP_ELEVATOR));
}

/* AC1 - with the four tables of USAC02, every step of every route gets the table of its own type */
void test_step_assign_every_step_gets_the_table_of_its_type(void)
{
    int n_routes = 0;
    int n_tables = 0;
    Route *routes = sample_routes(&n_routes);
    StepEventTable *tables = create_step_event_tables(&n_tables);
    TEST_ASSERT_NOT_NULL(tables);

    TEST_ASSERT_EQUAL_INT(0, assign_step_tables(routes, n_routes, tables, n_tables, NULL));

    int steps = 0;
    for (int r = 0; r < n_routes; r++) {
        for (int s = 0; s < routes[r].n_steps; s++) {
            const RouteStep *step = &routes[r].steps[s];
            StepEventTable *table = step_table_of(step, tables, n_tables);
            TEST_ASSERT_NOT_NULL(table);
            TEST_ASSERT_EQUAL_INT(table->id, step->table_id);
            TEST_ASSERT_EQUAL_INT(route_step_table_type(step->type), table->type);
            steps++;
        }
    }
    TEST_ASSERT_EQUAL_INT(SAMPLE_STEPS, steps);

    /* the first route: Move, Shop, Move, Elevator, ... -> tables 1, 2, 1, 4, ..., Delivery -> 3 */
    TEST_ASSERT_EQUAL_INT(1, routes[0].steps[0].table_id);
    TEST_ASSERT_EQUAL_INT(2, routes[0].steps[1].table_id);
    TEST_ASSERT_EQUAL_INT(4, routes[0].steps[3].table_id);
    TEST_ASSERT_EQUAL_INT(3, routes[0].steps[9].table_id);

    free_step_event_tables(tables, n_tables);
    free_routes(routes, n_routes);
}

/* AC1 - a step whose type has no table is reported, keeps no table, and the other steps get theirs */
void test_step_assign_step_without_a_table_of_its_type_is_reported(void)
{
    char text[2048];
    int n_routes = 0;
    int n_all = 0;
    StepEventTable three[STEP_TABLES_COUNT];
    Route *routes = sample_routes(&n_routes);
    StepEventTable *all = create_step_event_tables(&n_all);
    int n_three = tables_without(all, n_all, STEP_TABLE_CHANGING, three);
    FILE *report = tmpfile();
    TEST_ASSERT_NOT_NULL(report);

    /* the elevator steps: 2 in sub-order 31 and 1 in sub-order 33 */
    TEST_ASSERT_EQUAL_INT(3, assign_step_tables(routes, n_routes, three, n_three, report));
    TEST_ASSERT_EQUAL_INT(0, routes[0].steps[3].table_id);
    TEST_ASSERT_NULL(step_table_of(&routes[0].steps[3], three, n_three));
    TEST_ASSERT_EQUAL_INT(1, routes[0].steps[2].table_id);

    read_all(report, text, sizeof(text));
    fclose(report);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text,
        "Order O0012, sub-order 31, step 4 (Elevator): no step event table for changing level\n"), text);
    TEST_ASSERT_NOT_NULL(strstr(text, "Order O0012, sub-order 31, step 8 (Elevator)"));
    TEST_ASSERT_NOT_NULL(strstr(text, "Order O0015, sub-order 33, step 4 (Elevator)"));
    TEST_ASSERT_NULL(strstr(text, "(Move)"));

    free_step_event_tables(all, n_all);
    free_routes(routes, n_routes);
}

/* AC1 - without any table every step is reported */
void test_step_assign_without_tables_every_step_is_reported(void)
{
    int n_routes = 0;
    Route *routes = sample_routes(&n_routes);

    TEST_ASSERT_EQUAL_INT(SAMPLE_STEPS, assign_step_tables(routes, n_routes, NULL, 0, NULL));
    TEST_ASSERT_EQUAL_INT(0, routes[2].steps[5].table_id);
    free_routes(routes, n_routes);
}

/* Assigning again replaces the tables of the first time (a missing table leaves 0, not the old id) */
void test_step_assign_again_replaces_the_tables(void)
{
    int n_routes = 0;
    int n_all = 0;
    StepEventTable three[STEP_TABLES_COUNT];
    Route *routes = sample_routes(&n_routes);
    StepEventTable *all = create_step_event_tables(&n_all);
    int n_three = tables_without(all, n_all, STEP_TABLE_MOVING, three);

    TEST_ASSERT_EQUAL_INT(0, assign_step_tables(routes, n_routes, all, n_all, NULL));
    TEST_ASSERT_EQUAL_INT(1, routes[1].steps[0].table_id);
    TEST_ASSERT_EQUAL_INT(10, assign_step_tables(routes, n_routes, three, n_three, NULL));   /* 5 + 2 + 3 moves */
    TEST_ASSERT_EQUAL_INT(0, routes[1].steps[0].table_id);
    TEST_ASSERT_EQUAL_INT(2, routes[1].steps[1].table_id);

    free_step_event_tables(all, n_all);
    free_routes(routes, n_routes);
}

/* A step built by USAC06 starts without a table */
void test_step_assign_loaded_steps_start_without_a_table(void)
{
    int n_routes = 0;
    Route *routes = sample_routes(&n_routes);

    TEST_ASSERT_EQUAL_INT(0, routes[0].steps[0].table_id);
    TEST_ASSERT_NULL(step_table_of(&routes[0].steps[0], NULL, 0));
    free_routes(routes, n_routes);
}

/* Bad arguments: -1; no routes: nothing to assign */
void test_step_assign_null_arguments(void)
{
    int n_tables = 0;
    StepEventTable *tables = create_step_event_tables(&n_tables);

    TEST_ASSERT_EQUAL_INT(-1, assign_step_tables(NULL, 3, tables, n_tables, NULL));
    TEST_ASSERT_EQUAL_INT(-1, assign_step_tables(NULL, -1, tables, n_tables, NULL));
    TEST_ASSERT_EQUAL_INT(0, assign_step_tables(NULL, 0, tables, n_tables, NULL));
    TEST_ASSERT_NULL(step_table_of(NULL, tables, n_tables));
    print_route_step_tables(NULL, NULL, 0, tables, n_tables);
    free_step_event_tables(tables, n_tables);
}

/* The steps are listed with their table */
void test_step_assign_print_lists_every_step_with_its_table(void)
{
    char text[8192];
    int n_routes = 0;
    int n_tables = 0;
    Route *routes = sample_routes(&n_routes);
    StepEventTable *tables = create_step_event_tables(&n_tables);
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);

    assign_step_tables(routes, n_routes, tables, n_tables, NULL);
    print_route_step_tables(out, routes, n_routes, tables, n_tables);
    read_all(out, text, sizeof(text));
    fclose(out);

    TEST_ASSERT_NOT_NULL(strstr(text, "Order O0012, sub-order 31, robot R0002 (10 steps)\n"));
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "   1. Move S001 -> Continente: table 1 (Moving to a place)\n"), text);
    TEST_ASSERT_NOT_NULL(strstr(text, "   2. Shop Continente: table 2 (Pausing at a shop to collect order items)\n"));
    TEST_ASSERT_NOT_NULL(strstr(text, "   4. Elevator elevator -2: table 4 (Changing level by elevator)\n"));
    TEST_ASSERT_NOT_NULL(strstr(text, "  10. Delivery FNAC: table 3 (Stopping at the delivery spot to deliver order items)\n"));

    free_step_event_tables(tables, n_tables);
    free_routes(routes, n_routes);
}

/* Console option: every step with its table -> 1 and the summary */
void test_step_assign_console_assigns_every_step(void)
{
    char text[8192];
    int n_routes = 0;
    int n_tables = 0;
    Route *routes = sample_routes(&n_routes);
    StepEventTable *tables = create_step_event_tables(&n_tables);
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);

    TEST_ASSERT_EQUAL_INT(1, assign_step_tables_from_console(out, routes, n_routes, tables, n_tables));
    read_all(out, text, sizeof(text));
    fclose(out);

    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "Every step has its step event table: 3 routes, 20 steps.\n"), text);
    TEST_ASSERT_NOT_NULL(strstr(text, "  10. Delivery FNAC: table 3"));

    free_step_event_tables(tables, n_tables);
    free_routes(routes, n_routes);
}

/* Console option: steps without a table are reported -> 0; no routes loaded -> 0 */
void test_step_assign_console_reports_steps_without_a_table(void)
{
    char text[8192];
    int n_routes = 0;
    int n_all = 0;
    StepEventTable three[STEP_TABLES_COUNT];
    Route *routes = sample_routes(&n_routes);
    StepEventTable *all = create_step_event_tables(&n_all);
    int n_three = tables_without(all, n_all, STEP_TABLE_STOPPING, three);
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);

    TEST_ASSERT_EQUAL_INT(0, assign_step_tables_from_console(out, routes, n_routes, three, n_three));
    TEST_ASSERT_EQUAL_INT(0, assign_step_tables_from_console(out, NULL, 0, all, n_all));
    TEST_ASSERT_EQUAL_INT(0, assign_step_tables_from_console(NULL, routes, n_routes, all, n_all));
    read_all(out, text, sizeof(text));
    fclose(out);

    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text,
        "Order O0012, sub-order 32, step 4 (Delivery): no step event table for stopping at the delivery spot\n"), text);
    TEST_ASSERT_NOT_NULL(strstr(text, "3 steps have no step event table.\n"));
    TEST_ASSERT_NOT_NULL(strstr(text, "Load the routes first (USAC06).\n"));

    free_step_event_tables(all, n_all);
    free_routes(routes, n_routes);
}

#endif
