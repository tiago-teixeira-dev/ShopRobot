#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "asm.h"
#include "unity.h"
#include "../src/step_events.h"
#include "../src/trip_sim.h"
#include "../src/batch_sim.h"

/* USAC10 - unit tests of the batch simulation - João Teixeira
 * The random values come from a fixed list, so every batch is repeatable. */

/* ---------- fixed random source ---------- */

static const unsigned char *rnd_values;
static int rnd_count;
static int rnd_next;

static unsigned char fixed_rnd(void)
{
    unsigned char value = rnd_values[rnd_next % rnd_count];
    rnd_next++;
    return value;
}

static void use_rnd(const unsigned char *values, int count)
{
    rnd_values = values;
    rnd_count = count;
    rnd_next = 0;
}

/* trip 1: Nothing x4 (completed, +0 min); trip 2: Delay 5 min then Nothing x3 (completed, +5 min);
 * trip 3: Crash (Call António at step 1); trip 4: Nothing, but 1% battery (Return to the station) */
static const unsigned char MIXED[] = { 0, 0, 0, 0, 2, 0, 0, 0, 1, 0 };

/* ---------- step event tables: every entry Nothing; moving table: 1 Crash, 2 Delay 5 min ---------- */

static StepEventTable tables[STEP_TABLES_COUNT];
static StepEventTable *by_type[STEP_TABLES_COUNT];

static void set_entry(StepTableType type, int index, short event, short penalty)
{
    int at = index;
    TEST_ASSERT_EQUAL_INT(1, insert_step_event(tables[type].events, STEP_EVENTS_SIZE, &at, event, penalty));
}

static void make_tables(void)
{
    for (int i = 0; i < STEP_TABLES_COUNT; i++) {
        tables[i].id = i + 1;
        tables[i].type = (StepTableType) i;
        tables[i].description = "test table";
        tables[i].count = 0;
        tables[i].events = malloc(STEP_EVENTS_SIZE * sizeof(int));
        TEST_ASSERT_NOT_NULL(tables[i].events);
        TEST_ASSERT_EQUAL_INT(1, add_step_events(&tables[i], EVENT_NOTHING, 0, STEP_EVENTS_SIZE));
        by_type[i] = &tables[i];
    }
    set_entry(step_table_type(STEP_MOVE), 1, EVENT_CRASH, PENALTY_IMMOBILISED);
    set_entry(step_table_type(STEP_MOVE), 2, EVENT_DELAY, 5);
}

static void free_tables(void)
{
    for (int i = 0; i < STEP_TABLES_COUNT; i++) {
        free(tables[i].events);
        tables[i].events = NULL;
    }
}

/* ---------- orders 1 to 4: move 10 min, shop 20, move 10, delivery 5 = 45 min expected ---------- */

#define N_ORDERS 4

static TripOrder orders[N_ORDERS];

static void make_order(TripOrder *order, int order_id, int start_percent)
{
    TEST_ASSERT_EQUAL_INT(1, trip_order_init(order, order_id, "R0002", 0, start_percent));
    TEST_ASSERT_EQUAL_INT(1, trip_order_add_step(order, STEP_MOVE, "S001", "Shop A", 0, 600));
    TEST_ASSERT_EQUAL_INT(1, trip_order_add_step(order, STEP_SHOP, "Shop A", "Shop A", 0, 1200));
    TEST_ASSERT_EQUAL_INT(1, trip_order_add_step(order, STEP_MOVE, "Shop A", "Spot 3", 0, 600));
    TEST_ASSERT_EQUAL_INT(1, trip_order_add_step(order, STEP_DELIVERY, "Spot 3", "Spot 3", 0, 300));
}

static void make_fixture(void)
{
    make_tables();
    make_order(&orders[0], 1, 100);
    make_order(&orders[1], 2, 100);
    make_order(&orders[2], 3, 100);
    make_order(&orders[3], 4, 1);
    use_rnd(MIXED, sizeof(MIXED));
}

static void free_fixture(void)
{
    for (int i = 0; i < N_ORDERS; i++) {
        trip_order_free(&orders[i]);
    }
    free_tables();
}

static SimConfig config(void)
{
    SimConfig cfg;
    sim_default_config(&cfg);
    return cfg;
}

static void read_all(FILE *f, char *out, size_t size)
{
    fflush(f);
    rewind(f);
    size_t n = fread(out, 1, size - 1, f);
    out[n] = '\0';
}

static FILE *input(const char *text)
{
    FILE *f = tmpfile();
    TEST_ASSERT_NOT_NULL(f);
    fputs(text, f);
    rewind(f);
    return f;
}

static int count_text(const char *text, const char *word)
{
    int n = 0;
    for (const char *p = strstr(text, word); p != NULL; p = strstr(p + 1, word)) {
        n++;
    }
    return n;
}

/* Runs the whole fixture (orders 1 to 4) and returns the statistics */
static BatchStats run_all(FILE *progress)
{
    static const int ALL[] = { 0, 1, 2, 3 };
    SimConfig cfg = config();
    BatchStats stats;
    TEST_ASSERT_EQUAL_INT(1, run_batch(orders, ALL, N_ORDERS, by_type, &cfg, fixed_rnd, NULL, &stats, progress));
    return stats;
}

/* ---------- AC1 - set of orders ---------- */

/* Given "all" or a list of order numbers, when the selection is parsed, then the chosen orders are
 * kept in the order typed */
void test_batch_givenAllOrIdList_whenSelectionParsed_thenChosenOrdersAreKept(void)
{
    int *selected = NULL;
    int count = 0;
    char error[128] = "";

    make_fixture();

    TEST_ASSERT_EQUAL_INT_MESSAGE(1, parse_order_selection("all", orders, N_ORDERS, &selected, &count,
                                                           error, sizeof(error)), error);
    TEST_ASSERT_EQUAL_INT(4, count);
    for (int i = 0; i < 4; i++) {
        TEST_ASSERT_EQUAL_INT(i, selected[i]);
    }
    free(selected);

    TEST_ASSERT_EQUAL_INT_MESSAGE(1, parse_order_selection(" 3, 1 ", orders, N_ORDERS, &selected, &count,
                                                           error, sizeof(error)), error);
    TEST_ASSERT_EQUAL_INT(2, count);
    TEST_ASSERT_EQUAL_INT(2, selected[0]);
    TEST_ASSERT_EQUAL_INT(0, selected[1]);
    free(selected);

    free_fixture();
}

/* Given an empty text, an unknown, repeated or non-numeric number, when the selection is parsed,
 * then it is refused with a reason */
void test_batch_givenUnknownRepeatedOrTextId_whenSelectionParsed_thenItIsRefused(void)
{
    static const char *WRONG[] = { "", "   ", "5", "1,1", "abc", "1,", "1,,2", "-1", "2x" };
    int *selected = NULL;
    int count = 0;
    char error[128];

    make_fixture();
    for (size_t i = 0; i < sizeof(WRONG) / sizeof(WRONG[0]); i++) {
        error[0] = '\0';
        TEST_ASSERT_EQUAL_INT_MESSAGE(0, parse_order_selection(WRONG[i], orders, N_ORDERS, &selected,
                                                               &count, error, sizeof(error)), WRONG[i]);
        TEST_ASSERT_NULL(selected);
        TEST_ASSERT_EQUAL_INT(0, count);
        TEST_ASSERT_TRUE_MESSAGE(error[0] != '\0', WRONG[i]);
    }
    free_fixture();
}

/* Given wrong sets typed before a valid one, when the batch runs from the console, then each wrong
 * set is refused and asked again and the valid one runs */
void test_batch_givenWrongSelectionThenValid_whenRunFromConsole_thenItAsksAgainAndRuns(void)
{
    char text[4096];
    SimConfig cfg = config();
    FILE *in = input("abc\n9\n1,1\n1,2\n");
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);

    make_fixture();
    TEST_ASSERT_EQUAL_INT(1, batch_simulation_from_console(in, out, orders, N_ORDERS, by_type, &cfg,
                                                           fixed_rnd, NULL));
    read_all(out, text, sizeof(text));
    TEST_ASSERT_EQUAL_INT_MESSAGE(3, count_text(text, "Invalid set"), text);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "Trips simulated: 2"), text);

    fclose(in);
    fclose(out);
    free_fixture();
}

/* ---------- AC2 - trips one after the other ---------- */

/* Given three orders, when the batch runs, then each trip is simulated in turn with the USAC08 rules */
void test_batch_givenThreeOrders_whenBatchRuns_thenEachTripIsSimulatedInTurn(void)
{
    static const int FIRST_THREE[] = { 0, 1, 2 };
    char text[2048];
    SimConfig cfg = config();
    BatchStats stats;
    FILE *progress = tmpfile();
    TEST_ASSERT_NOT_NULL(progress);

    make_fixture();
    TEST_ASSERT_EQUAL_INT(1, run_batch(orders, FIRST_THREE, 3, by_type, &cfg, fixed_rnd, NULL, &stats, progress));
    TEST_ASSERT_EQUAL_INT(3, stats.trips);
    TEST_ASSERT_EQUAL_INT(9, rnd_next);         /* 4 + 4 steps, then the crash at step 1 */
    read_all(progress, text, sizeof(text));
    char *first = strstr(text, "Trip 1/3: order 1");
    char *second = strstr(text, "Trip 2/3: order 2");
    char *third = strstr(text, "Trip 3/3: order 3");
    TEST_ASSERT_NOT_NULL_MESSAGE(first, text);
    TEST_ASSERT_NOT_NULL_MESSAGE(second, text);
    TEST_ASSERT_NOT_NULL_MESSAGE(third, text);
    TEST_ASSERT_TRUE(first < second && second < third);

    fclose(progress);
    free_fixture();
}

/* Given a set typed in the console, when the batch runs, then nothing else is read until the end */
void test_batch_givenConsoleRun_whenBatchRuns_thenNothingIsAskedBetweenTrips(void)
{
    char text[4096];
    char rest[32];
    SimConfig cfg = config();
    FILE *in = input("all\nEXTRA\n");
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);

    make_fixture();
    TEST_ASSERT_EQUAL_INT(1, batch_simulation_from_console(in, out, orders, N_ORDERS, by_type, &cfg,
                                                           fixed_rnd, NULL));
    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "Trip 4/4"), text);
    TEST_ASSERT_NOT_NULL(fgets(rest, sizeof(rest), in));   /* the next line was not read */
    TEST_ASSERT_EQUAL_STRING("EXTRA\n", rest);

    fclose(in);
    fclose(out);
    free_fixture();
}

/* ---------- AC3 - trips and success rate ---------- */

/* Given two completed and two aborted trips, when the batch ends, then the number of trips and the
 * success rate are shown */
void test_batch_givenTwoCompletedTwoAborted_whenBatchEnds_thenTripsAndSuccessRateAreShown(void)
{
    char text[2048];
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);

    make_fixture();
    BatchStats stats = run_all(NULL);
    TEST_ASSERT_EQUAL_INT(4, stats.trips);
    TEST_ASSERT_EQUAL_INT(2, stats.completed);
    TEST_ASSERT_EQUAL_INT(2, stats.aborted);
    print_batch_stats(out, &stats);
    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "Trips simulated: 4"), text);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "Completed: 2 (50.0%)"), text);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "Aborted: 2 (50.0%)"), text);

    fclose(out);
    free_fixture();
}

/* ---------- AC4 - duration differences ---------- */

/* Given completed trips with +0 and +5 minutes, when the batch ends, then the average (2.5) and the
 * maximum (5.0) difference are shown; aborted trips do not count */
void test_batch_givenCompletedTripsWithPenalties_whenBatchEnds_thenAverageAndMaxDifferenceAreShown(void)
{
    char text[2048];
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);

    make_fixture();
    BatchStats stats = run_all(NULL);
    TEST_ASSERT_EQUAL_INT(300, (int) stats.diff_sum);
    TEST_ASSERT_EQUAL_INT(300, stats.diff_max);
    print_batch_stats(out, &stats);
    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "average 2.5 min, maximum 5.0 min"), text);

    fclose(out);
    free_fixture();
}

/* Given no completed trip, when the batch ends, then the differences say there is no completed trip */
void test_batch_givenNoCompletedTrip_whenBatchEnds_thenDifferencesSayNoCompletedTrips(void)
{
    static const int ONLY_LOW_BATTERY[] = { 3 };
    char text[2048];
    SimConfig cfg = config();
    BatchStats stats;
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);

    make_fixture();
    TEST_ASSERT_EQUAL_INT(1, run_batch(orders, ONLY_LOW_BATTERY, 1, by_type, &cfg, fixed_rnd, NULL, &stats, NULL));
    print_batch_stats(out, &stats);
    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "no completed trip"), text);

    fclose(out);
    free_fixture();
}

/* ---------- AC5 - aborted trips by action ---------- */

/* Given one trip aborted by Call António and one by Return to the station, when the batch ends,
 * then the number and the percentage of the aborted trips by action are shown */
void test_batch_givenImmobilisedAndLowBatteryAborts_whenBatchEnds_thenCountAndPercentByActionAreShown(void)
{
    char text[2048];
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(out);

    make_fixture();
    BatchStats stats = run_all(NULL);
    TEST_ASSERT_EQUAL_INT(1, stats.call_antonio);
    TEST_ASSERT_EQUAL_INT(1, stats.return_station);
    print_batch_stats(out, &stats);
    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "Call António: 1 (50.0% of the aborted trips)"), text);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "Return to Robot Base Station: 1 (50.0% of the aborted trips)"), text);

    fclose(out);
    free_fixture();
}

/* ---------- edge cases ---------- */

/* Given an order that cannot start (no steps), when the batch runs, then it is reported and not
 * counted as a trip, and the other orders still run */
void test_batch_givenOrderWithoutSteps_whenBatchRuns_thenItIsReportedAndNotCounted(void)
{
    static const int BOTH[] = { 0, 1 };
    char text[2048];
    SimConfig cfg = config();
    BatchStats stats;
    FILE *progress = tmpfile();
    TEST_ASSERT_NOT_NULL(progress);

    make_fixture();
    trip_order_free(&orders[1]);
    TEST_ASSERT_EQUAL_INT(1, trip_order_init(&orders[1], 2, "R0002", 0, 100));   /* no steps */
    TEST_ASSERT_EQUAL_INT(1, run_batch(orders, BOTH, 2, by_type, &cfg, fixed_rnd, NULL, &stats, progress));
    TEST_ASSERT_EQUAL_INT(1, stats.trips);
    TEST_ASSERT_EQUAL_INT(1, stats.not_started);
    read_all(progress, text, sizeof(text));
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "Trip 2/2: order 2 cannot start"), text);

    fclose(progress);
    free_fixture();
}

/* Given NULL arguments, when the functions are called, then they return 0 and do not crash */
void test_batch_givenNullArguments_whenCalled_thenReturns0(void)
{
    static const int ONE[] = { 0 };
    int *selected = NULL;
    int count = 0;
    SimConfig cfg = config();
    BatchStats stats;

    make_fixture();
    TEST_ASSERT_EQUAL_INT(0, parse_order_selection(NULL, orders, N_ORDERS, &selected, &count, NULL, 0));
    TEST_ASSERT_EQUAL_INT(0, parse_order_selection("all", NULL, 0, &selected, &count, NULL, 0));
    TEST_ASSERT_EQUAL_INT(0, run_batch(NULL, ONE, 1, by_type, &cfg, fixed_rnd, NULL, &stats, NULL));
    TEST_ASSERT_EQUAL_INT(0, run_batch(orders, ONE, 1, by_type, &cfg, fixed_rnd, NULL, NULL, NULL));
    TEST_ASSERT_EQUAL_INT(0, batch_simulation_from_console(NULL, stdout, orders, N_ORDERS, by_type, &cfg,
                                                           fixed_rnd, NULL));
    batch_stats_add(NULL, NULL);
    print_batch_stats(NULL, &stats);
    print_batch_stats(stdout, NULL);
    free_fixture();
}
