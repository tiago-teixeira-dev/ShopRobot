#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "asm.h"
#include "unity.h"
#include "../src/step_events.h"
#include "../src/trip_sim.h"

/* USAC08 - unit tests of the simulation of an order delivery trip - João Teixeira
 * The random values come from a fixed list (get_rnd_value can only be tested by its range, forum
 * d=7631), so every test is repeatable. */

#define TEST_LOG_FILE "test_trip_log_tmp.csv"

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

static const unsigned char ALWAYS_0[] = { 0 };

/* ---------- step event tables: every entry Nothing, except the ones a test sets ---------- */

static StepEventTable tables[STEP_TABLES_COUNT];
static StepEventTable *by_type[STEP_TABLES_COUNT];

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
}

/* Replaces one entry with insert_step_event (the same packing as USAC02) */
static void set_entry(StepTableType type, int index, short event, short penalty)
{
    int at = index;
    TEST_ASSERT_EQUAL_INT(1, insert_step_event(tables[type].events, STEP_EVENTS_SIZE, &at, event, penalty));
}

static void free_tables(void)
{
    for (int i = 0; i < STEP_TABLES_COUNT; i++) {
        free(tables[i].events);
        tables[i].events = NULL;
    }
}

/* ---------- a trip: move 10 min, shop 20 min, move 10 min, delivery 5 min = 45 min expected ---------- */

static void make_order(TripOrder *order, int refrigerated, int start_percent)
{
    TEST_ASSERT_EQUAL_INT(1, trip_order_init(order, 12, "R0002", refrigerated, start_percent));
    TEST_ASSERT_EQUAL_INT(1, trip_order_add_step(order, STEP_MOVE, "S001", "Shop A", 0, 600));
    TEST_ASSERT_EQUAL_INT(1, trip_order_add_step(order, STEP_SHOP, "Shop A", "Shop A", 0, 1200));
    TEST_ASSERT_EQUAL_INT(1, trip_order_add_step(order, STEP_MOVE, "Shop A", "Spot 3", 0, 600));
    TEST_ASSERT_EQUAL_INT(1, trip_order_add_step(order, STEP_DELIVERY, "Spot 3", "Spot 3", 0, 300));
}

static SimConfig config(void)
{
    SimConfig cfg;
    sim_default_config(&cfg);
    return cfg;
}

/* Runs the trip of a regular robot and checks that it ran */
static void run(TripOrder *order, TripLog *log)
{
    SimConfig cfg = config();
    char error[128] = "";
    TEST_ASSERT_EQUAL_INT_MESSAGE(1, simulate_trip(order, by_type, &cfg, fixed_rnd, NULL, log,
                                                   error, sizeof(error)), error);
}

static void read_all(FILE *f, char *out, size_t size)
{
    rewind(f);
    size_t n = fread(out, 1, size - 1, f);
    out[n] = '\0';
}

/* ---------- AC2 - every step has its table ---------- */

/* Given an order with a step whose type has no table, when it starts, then it does not start and
 * the step is named */
void test_trip_order_without_table_does_not_start_and_names_the_step(void)
{
    TripOrder order;
    TripLog log;
    SimConfig cfg = config();
    char error[128] = "";

    make_tables();
    make_order(&order, 0, 100);
    by_type[STEP_TABLE_STOPPING] = NULL;
    use_rnd(ALWAYS_0, 1);

    TEST_ASSERT_EQUAL_INT(0, simulate_trip(&order, by_type, &cfg, fixed_rnd, NULL, &log, error, sizeof(error)));
    TEST_ASSERT_EQUAL_INT(0, log.count);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(error, "step 4"), error);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(error, "DELIVERY"), error);
    TEST_ASSERT_EQUAL_INT(0, rnd_next);         /* no event was drawn */

    trip_log_free(&log);
    trip_order_free(&order);
    free_tables();
}

/* Given an order without steps, when it starts, then it does not start */
void test_trip_order_without_steps_does_not_start(void)
{
    TripOrder order;
    TripLog log;
    SimConfig cfg = config();
    char error[128] = "";

    make_tables();
    TEST_ASSERT_EQUAL_INT(1, trip_order_init(&order, 1, "R0001", 0, 100));
    use_rnd(ALWAYS_0, 1);

    TEST_ASSERT_EQUAL_INT(0, simulate_trip(&order, by_type, &cfg, fixed_rnd, NULL, &log, error, sizeof(error)));
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(error, "no steps"), error);

    trip_log_free(&log);
    trip_order_free(&order);
    free_tables();
}

/* Forum d=8221: one table is assigned to each step type before the simulation; each step uses the
 * table of its type */
void test_trip_each_step_uses_the_table_assigned_to_its_type(void)
{
    TripOrder order;
    TripLog log;

    make_tables();
    set_entry(STEP_TABLE_PAUSING, 3, EVENT_ORDER_NOT_READY, 10);
    set_entry(STEP_TABLE_STOPPING, 3, EVENT_CUSTOMER_ABSENT, 5);
    make_order(&order, 0, 100);
    static const unsigned char ALWAYS_3[] = { 3 };
    use_rnd(ALWAYS_3, 1);

    run(&order, &log);
    TEST_ASSERT_EQUAL_INT(4, log.count);
    TEST_ASSERT_EQUAL_INT(EVENT_NOTHING, log.lines[0].event);
    TEST_ASSERT_EQUAL_INT(EVENT_ORDER_NOT_READY, log.lines[1].event);
    TEST_ASSERT_EQUAL_INT(EVENT_NOTHING, log.lines[2].event);
    TEST_ASSERT_EQUAL_INT(EVENT_CUSTOMER_ABSENT, log.lines[3].event);

    trip_log_free(&log);
    trip_order_free(&order);
    free_tables();
}

/* ---------- AC3 - random event at each step ---------- */

/* Given a running simulation, when a step starts, then the random value picks the entry of its table */
void test_trip_random_value_picks_the_entry_of_the_step_table(void)
{
    TripOrder order;
    TripLog log;
    static const unsigned char VALUES[] = { 0, 15, 0, 0 };

    make_tables();
    set_entry(STEP_TABLE_PAUSING, 15, EVENT_DELAY, 5);
    make_order(&order, 0, 100);
    use_rnd(VALUES, 4);

    run(&order, &log);
    TEST_ASSERT_EQUAL_INT(4, rnd_next);         /* one random value per step */
    TEST_ASSERT_EQUAL_INT(EVENT_DELAY, log.lines[1].event);
    TEST_ASSERT_EQUAL_INT(5, log.lines[1].penalty);
    TEST_ASSERT_EQUAL_INT(EVENT_NOTHING, log.lines[0].event);

    trip_log_free(&log);
    trip_order_free(&order);
    free_tables();
}

/* Forum d=8221: a positive penalty is a delay in minutes, added to the real time */
void test_trip_positive_penalty_adds_minutes_to_the_real_time(void)
{
    TripOrder order;
    TripLog log;

    make_tables();
    set_entry(STEP_TABLE_PAUSING, 0, EVENT_DELAY, 10);
    make_order(&order, 0, 100);
    use_rnd(ALWAYS_0, 1);

    run(&order, &log);
    TEST_ASSERT_EQUAL_INT(TRIP_SUCCESS, log.status);
    TEST_ASSERT_EQUAL_INT(2700, log.expected_seconds);
    TEST_ASSERT_EQUAL_INT(3300, log.real_seconds);
    TEST_ASSERT_EQUAL_INT(1800, log.lines[1].seconds);

    trip_log_free(&log);
    trip_order_free(&order);
    free_tables();
}

/* ... and the delay also uses battery, at the rate of the step (stopped at a shop) */
void test_trip_positive_penalty_uses_battery_at_the_rate_of_the_step(void)
{
    TripOrder order;
    TripLog log;

    make_tables();
    set_entry(STEP_TABLE_PAUSING, 0, EVENT_DELAY, 10);
    make_order(&order, 0, 100);
    use_rnd(ALWAYS_0, 1);

    run(&order, &log);
    TEST_ASSERT_EQUAL_INT(BATTERY_FULL - battery_cost(1200, 1500 + 600, 100), log.final_charge);

    trip_log_free(&log);
    trip_order_free(&order);
    free_tables();
}

/* ---------- AC4, AC5, AC6 - the action ---------- */

/* Given an event that immobilises, then Call António, even with a full battery (A5) */
void test_action_immobilised_calls_antonio_even_with_battery(void)
{
    TEST_ASSERT_EQUAL_INT(ACTION_CALL_ANTONIO, choose_action(PENALTY_IMMOBILISED, BATTERY_FULL, 0));
    TEST_ASSERT_EQUAL_INT(ACTION_CALL_ANTONIO, choose_action(PENALTY_IMMOBILISED, 0, BATTERY_FULL));
}

/* Given less battery than needed to finish and go back, then Return to the station */
void test_action_battery_below_needed_returns_to_station(void)
{
    TEST_ASSERT_EQUAL_INT(ACTION_RETURN_TO_STATION, choose_action(5, 999, 1000));
    TEST_ASSERT_EQUAL_INT(ACTION_RETURN_TO_STATION, choose_action(0, 0, 1));
}

/* Given exactly the battery needed (or more), then Continue */
void test_action_battery_equal_to_needed_continues(void)
{
    TEST_ASSERT_EQUAL_INT(ACTION_CONTINUE, choose_action(5, 1000, 1000));
    TEST_ASSERT_EQUAL_INT(ACTION_CONTINUE, choose_action(0, 2000, 1000));
}

/* AC4 - given an immobilising event at the first step, then António is called, the trip is aborted
 * and logged, and no other step runs */
void test_trip_stops_at_the_first_abort_and_logs_it(void)
{
    TripOrder order;
    TripLog log;

    make_tables();
    set_entry(STEP_TABLE_MOVING, 0, EVENT_CRASH, PENALTY_IMMOBILISED);
    make_order(&order, 0, 100);
    use_rnd(ALWAYS_0, 1);

    run(&order, &log);
    TEST_ASSERT_EQUAL_INT(TRIP_ABORTED, log.status);
    TEST_ASSERT_EQUAL_INT(ABORT_IMMOBILISED, log.abort_reason);
    TEST_ASSERT_EQUAL_INT(1, log.abort_step);
    TEST_ASSERT_EQUAL_INT(1, log.count);
    TEST_ASSERT_EQUAL_INT(ACTION_CALL_ANTONIO, log.lines[0].action);
    TEST_ASSERT_EQUAL_INT(EVENT_CRASH, log.lines[0].event);
    TEST_ASSERT_EQUAL_INT(0, log.real_seconds);
    TEST_ASSERT_EQUAL_INT(BATTERY_FULL, log.final_charge);
    TEST_ASSERT_EQUAL_INT(1, rnd_next);

    trip_log_free(&log);
    trip_order_free(&order);
    free_tables();
}

/* AC5 - given an event whose extra use leaves less battery than needed to finish and go back,
 * then the robot returns and the trip is aborted.
 * The whole trip needs 1200 s moving and 1500 s stopped = 2 100 000 units (7.3%); 8% is enough,
 * but a delay of 10 minutes while moving uses 600 000 units more. */
void test_trip_low_battery_after_an_event_returns_to_the_station(void)
{
    TripOrder order;
    TripLog log;

    make_tables();
    set_entry(STEP_TABLE_MOVING, 0, EVENT_DELAY, 10);
    make_order(&order, 0, 8);
    use_rnd(ALWAYS_0, 1);

    run(&order, &log);
    TEST_ASSERT_EQUAL_INT(TRIP_ABORTED, log.status);
    TEST_ASSERT_EQUAL_INT(ABORT_LOW_BATTERY, log.abort_reason);
    TEST_ASSERT_EQUAL_INT(1, log.count);
    TEST_ASSERT_EQUAL_INT(ACTION_RETURN_TO_STATION, log.lines[0].action);
    TEST_ASSERT_EQUAL_INT(600, log.real_seconds);          /* the 10 minutes of the delay */
    TEST_ASSERT_EQUAL_INT(8 * (BATTERY_FULL / 100) - 600000, log.final_charge);

    trip_log_free(&log);
    trip_order_free(&order);
    free_tables();
}

/* AC6 - given events after which the robot can still finish, then the trip continues to the end */
void test_trip_without_problems_continues_to_the_end(void)
{
    TripOrder order;
    TripLog log;

    make_tables();
    set_entry(STEP_TABLE_STOPPING, 0, EVENT_CUSTOMER_ABSENT, 5);
    make_order(&order, 0, 100);
    use_rnd(ALWAYS_0, 1);

    run(&order, &log);
    TEST_ASSERT_EQUAL_INT(TRIP_SUCCESS, log.status);
    TEST_ASSERT_EQUAL_INT(ABORT_NONE, log.abort_reason);
    TEST_ASSERT_EQUAL_INT(4, log.count);
    for (int i = 0; i < log.count; i++) {
        TEST_ASSERT_EQUAL_INT(ACTION_CONTINUE, log.lines[i].action);
        TEST_ASSERT_EQUAL_INT(i + 1, log.lines[i].step);
    }

    trip_log_free(&log);
    trip_order_free(&order);
    free_tables();
}

/* ---------- AC7 - battery use ---------- */

/* Given a regular robot, then every step uses factor 100 and the sensors are not read */
void test_trip_regular_robot_has_factor_100(void)
{
    TripOrder order;
    TripLog log;
    SimConfig cfg = config();

    TEST_ASSERT_EQUAL_INT(100, read_step_factor(0, NULL, &cfg, NULL, NULL));

    make_tables();
    make_order(&order, 0, 100);
    use_rnd(ALWAYS_0, 1);
    run(&order, &log);                          /* sensors = NULL: a reading would fail the trip */
    TEST_ASSERT_EQUAL_INT(TRIP_SUCCESS, log.status);
    TEST_ASSERT_EQUAL_INT(BATTERY_FULL - battery_cost(1200, 1500, 100), log.final_charge);
    /* battery after step 1: 28 800 000 - 600 000 = 28 200 000 units = 97.9% */
    TEST_ASSERT_EQUAL_INT(979, log.lines[0].battery_tenths);

    trip_log_free(&log);
    trip_order_free(&order);
    free_tables();
}

/* Given a refrigerated robot with the medians in range, then the trip uses 110% */
void test_trip_refrigerated_robot_uses_110_percent(void)
{
    TripOrder order;
    TripLog log;
    SimConfig cfg = config();
    SensorSource sensors;
    SimulatedSensors sim;
    static const char *IN_RANGE[] = { "{\"hum\":60, \"temp\":4}" };
    char error[128] = "";

    simulated_sensors_init(&sensors, &sim, IN_RANGE, 1);
    make_tables();
    make_order(&order, 1, 100);
    use_rnd(ALWAYS_0, 1);

    TEST_ASSERT_EQUAL_INT(1, simulate_trip(&order, by_type, &cfg, fixed_rnd, &sensors, &log, error, sizeof(error)));
    TEST_ASSERT_EQUAL_INT(TRIP_SUCCESS, log.status);
    TEST_ASSERT_EQUAL_INT(BATTERY_FULL - battery_cost(1200, 1500, 110), log.final_charge);
    TEST_ASSERT_EQUAL_INT(4 * 5, sim.next);    /* five readings at the start of each step */

    trip_log_free(&log);
    trip_order_free(&order);
    free_tables();
}

/* Given a refrigerated robot with both medians out of range at every step, then the trip uses 120% */
void test_trip_refrigerated_out_of_range_uses_120_percent(void)
{
    TripOrder order;
    TripLog log;
    SimConfig cfg = config();
    SensorSource sensors;
    SimulatedSensors sim;
    static const char *OUT_OF_RANGE[] = { "{\"hum\":90, \"temp\":10}" };
    char error[128] = "";

    simulated_sensors_init(&sensors, &sim, OUT_OF_RANGE, 1);
    make_tables();
    make_order(&order, 1, 100);
    use_rnd(ALWAYS_0, 1);

    TEST_ASSERT_EQUAL_INT(1, simulate_trip(&order, by_type, &cfg, fixed_rnd, &sensors, &log, error, sizeof(error)));
    TEST_ASSERT_EQUAL_INT(TRIP_SUCCESS, log.status);
    TEST_ASSERT_EQUAL_INT(BATTERY_FULL - battery_cost(1200, 1500, 120), log.final_charge);

    trip_log_free(&log);
    trip_order_free(&order);
    free_tables();
}

/* Given a refrigerated robot and an immobilising event, then the sensors are still read at the start
 * of that step (AC8) and António is called (AC4) */
void test_trip_refrigerated_reads_the_sensors_also_when_immobilised(void)
{
    TripOrder order;
    TripLog log;
    SimConfig cfg = config();
    SensorSource sensors;
    SimulatedSensors sim;
    static const char *IN_RANGE[] = { "{\"hum\":60, \"temp\":4}" };
    char error[128] = "";

    simulated_sensors_init(&sensors, &sim, IN_RANGE, 1);
    make_tables();
    set_entry(STEP_TABLE_MOVING, 0, EVENT_CRASH, PENALTY_IMMOBILISED);
    make_order(&order, 1, 100);
    use_rnd(ALWAYS_0, 1);

    TEST_ASSERT_EQUAL_INT(1, simulate_trip(&order, by_type, &cfg, fixed_rnd, &sensors, &log, error, sizeof(error)));
    TEST_ASSERT_EQUAL_INT(ABORT_IMMOBILISED, log.abort_reason);
    TEST_ASSERT_EQUAL_INT(5, sim.next);

    trip_log_free(&log);
    trip_order_free(&order);
    free_tables();
}

/* ---------- AC8 - sensors of a refrigerated robot ---------- */

/* Given five readings in range, then the medians are used and the factor is 110 */
void test_sensors_five_readings_median_in_range_gives_110(void)
{
    SimConfig cfg = config();
    SensorSource sensors;
    SimulatedSensors sim;
    static const char *LINES[] = {
        "{\"hum\":60, \"temp\":3}", "{\"hum\":95, \"temp\":30}", "{\"hum\":55, \"temp\":4}",
        "{\"temp\":5, \"hum\":65}", "{\"hum\":10, \"temp\":-10}"
    };
    int temp = -100;
    int hum = -100;

    simulated_sensors_init(&sensors, &sim, LINES, 5);
    TEST_ASSERT_EQUAL_INT(110, read_step_factor(1, &sensors, &cfg, &temp, &hum));
    TEST_ASSERT_EQUAL_INT(4, temp);             /* -10 3 4 5 30 */
    TEST_ASSERT_EQUAL_INT(60, hum);             /* 10 55 60 65 95 */
    TEST_ASSERT_EQUAL_INT(5, sim.next);
}

/* Given both medians out of range, then the factor is 120 */
void test_sensors_both_medians_out_of_range_gives_120(void)
{
    SimConfig cfg = config();
    SensorSource sensors;
    SimulatedSensors sim;
    static const char *LINES[] = {
        "{\"hum\":80, \"temp\":8}", "{\"hum\":75, \"temp\":9}", "{\"hum\":40, \"temp\":1}",
        "{\"hum\":90, \"temp\":10}", "{\"hum\":85, \"temp\":9}"
    };
    int temp = 0;
    int hum = 0;

    simulated_sensors_init(&sensors, &sim, LINES, 5);
    TEST_ASSERT_EQUAL_INT(120, read_step_factor(1, &sensors, &cfg, &temp, &hum));
    TEST_ASSERT_EQUAL_INT(9, temp);
    TEST_ASSERT_EQUAL_INT(80, hum);
}

/* Forum d=8401: "and" is a conjunction; only one median out of range gives 110 */
void test_sensors_only_one_median_out_of_range_gives_110(void)
{
    SimConfig cfg = config();
    SensorSource sensors;
    SimulatedSensors sim;
    static const char *TEMP_OUT[] = { "{\"hum\":60, \"temp\":9}" };
    static const char *HUM_OUT[] = { "{\"hum\":80, \"temp\":4}" };
    static const char *LIMITS[] = { "{\"hum\":50, \"temp\":6}", "{\"hum\":70, \"temp\":2}" };

    simulated_sensors_init(&sensors, &sim, TEMP_OUT, 1);
    TEST_ASSERT_EQUAL_INT(110, read_step_factor(1, &sensors, &cfg, NULL, NULL));
    simulated_sensors_init(&sensors, &sim, HUM_OUT, 1);
    TEST_ASSERT_EQUAL_INT(110, read_step_factor(1, &sensors, &cfg, NULL, NULL));
    simulated_sensors_init(&sensors, &sim, LIMITS, 2);     /* the limits are inside the range */
    TEST_ASSERT_EQUAL_INT(110, read_step_factor(1, &sensors, &cfg, NULL, NULL));
}

/* Given a reading that fails ({"error":1} of the Pico), then it is read again */
void test_sensors_bad_reading_is_retried(void)
{
    SimConfig cfg = config();
    SensorSource sensors;
    SimulatedSensors sim;
    static const char *LINES[] = {
        "{\"error\":1}", "{\"hum\":60, \"temp\":4}", "{\"hum\":60, \"temp\":4}",
        "{\"hum\":60, \"temp\":4}", "{\"hum\":60, \"temp\":4}", "{\"hum\":60, \"temp\":4}"
    };

    simulated_sensors_init(&sensors, &sim, LINES, 6);
    TEST_ASSERT_EQUAL_INT(110, read_step_factor(1, &sensors, &cfg, NULL, NULL));
    TEST_ASSERT_EQUAL_INT(6, sim.next);
}

/* Given a reading that fails every retry, then the factor is 0 and the trip is aborted */
void test_sensors_bad_reading_is_retried_then_aborts(void)
{
    SimConfig cfg = config();
    SensorSource sensors;
    SimulatedSensors sim;
    static const char *BROKEN[] = { "{\"error\":1}" };
    TripOrder order;
    TripLog log;
    char error[128] = "";

    simulated_sensors_init(&sensors, &sim, BROKEN, 1);
    TEST_ASSERT_EQUAL_INT(0, read_step_factor(1, &sensors, &cfg, NULL, NULL));
    TEST_ASSERT_EQUAL_INT(cfg.sensor_retries, sim.next);
    TEST_ASSERT_EQUAL_INT(0, read_step_factor(1, NULL, &cfg, NULL, NULL));     /* no source */

    make_tables();
    make_order(&order, 1, 100);
    use_rnd(ALWAYS_0, 1);
    simulated_sensors_init(&sensors, &sim, BROKEN, 1);
    TEST_ASSERT_EQUAL_INT(1, simulate_trip(&order, by_type, &cfg, fixed_rnd, &sensors, &log, error, sizeof(error)));
    TEST_ASSERT_EQUAL_INT(TRIP_ABORTED, log.status);
    TEST_ASSERT_EQUAL_INT(ABORT_SENSOR_FAILURE, log.abort_reason);
    TEST_ASSERT_EQUAL_INT(1, log.count);
    TEST_ASSERT_EQUAL_INT(ACTION_RETURN_TO_STATION, log.lines[0].action);

    trip_log_free(&log);
    trip_order_free(&order);
    free_tables();
}

/* ---------- AC9 - log and result ---------- */

/* Given a finished trip, then the log has the header, one line per step (format of USAC09) and RESULT */
void test_log_has_one_line_per_step_with_the_usac09_format(void)
{
    TripOrder order;
    TripLog log;
    char text[2048];
    FILE *f = tmpfile();

    TEST_ASSERT_NOT_NULL(f);
    make_tables();
    set_entry(STEP_TABLE_PAUSING, 0, EVENT_DELAY, 10);
    make_order(&order, 0, 100);
    use_rnd(ALWAYS_0, 1);
    run(&order, &log);

    TEST_ASSERT_EQUAL_INT(1, write_trip_log(f, &log));
    read_all(f, text, sizeof(text));
    TEST_ASSERT_EQUAL_INT(0, strncmp(text, "step;type;from;to;level;minutes;battery;event;penalty;action\n", 61));
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "\n1;MOVE;S001;Shop A;0;10.0;97.9;0;0;3\n"), text);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "\n2;SHOP;Shop A;Shop A;0;30.0;"), text);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, ";2;10;3\n"), text);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "\nRESULT;SUCCESS;55.0;45.0;10.0\n"), text);

    int lines = 0;
    for (char *c = text; *c != '\0'; c++) {
        lines += *c == '\n';
    }
    TEST_ASSERT_EQUAL_INT(1 + 4 + 1, lines);

    fclose(f);
    trip_log_free(&log);
    trip_order_free(&order);
    free_tables();
}

/* Given a finished trip, then I see success, the real time, the expected time and the difference */
void test_result_shows_success_real_expected_and_difference(void)
{
    TripOrder order;
    TripLog log;
    char text[1024];
    FILE *f = tmpfile();

    TEST_ASSERT_NOT_NULL(f);
    make_tables();
    set_entry(STEP_TABLE_PAUSING, 0, EVENT_DELAY, 10);
    make_order(&order, 0, 100);
    use_rnd(ALWAYS_0, 1);
    run(&order, &log);

    print_trip_result(f, &order, &log);
    read_all(f, text, sizeof(text));
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "Trip of order 12 with robot R0002: SUCCESS"), text);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "Real time 55.0 min"), text);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "expected 45.0 min"), text);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "difference +10.0 min"), text);

    fclose(f);
    trip_log_free(&log);
    trip_order_free(&order);
    free_tables();
}

/* Given an aborted trip, then the result says ABORTED and why, with a negative difference */
void test_result_of_an_aborted_trip_says_why(void)
{
    TripOrder order;
    TripLog log;
    char text[2048];
    FILE *f = tmpfile();

    TEST_ASSERT_NOT_NULL(f);
    make_tables();
    set_entry(STEP_TABLE_PAUSING, 0, EVENT_HARDWARE_FAILURE, PENALTY_IMMOBILISED);
    make_order(&order, 0, 100);
    use_rnd(ALWAYS_0, 1);
    run(&order, &log);

    print_trip_result(f, &order, &log);
    TEST_ASSERT_EQUAL_INT(1, write_trip_log(f, &log));
    read_all(f, text, sizeof(text));
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "ABORTED"), text);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "Call António"), text);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "difference -35.0 min"), text);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "\nRESULT;ABORTED;10.0;45.0;-35.0\n"), text);

    fclose(f);
    trip_log_free(&log);
    trip_order_free(&order);
    free_tables();
}

/* ---------- USAC10 and §7.4.2.1 ---------- */

/* Given the same random sequence, then the same trip (USAC10 repeats simulations) */
void test_trip_same_random_sequence_gives_same_trip(void)
{
    TripOrder order;
    TripLog first;
    TripLog second;
    static const unsigned char VALUES[] = { 9, 12, 3, 14 };

    make_tables();
    set_entry(STEP_TABLE_MOVING, 9, EVENT_DELAY, 5);
    set_entry(STEP_TABLE_PAUSING, 12, EVENT_ORDER_NOT_READY, 10);
    make_order(&order, 0, 100);

    use_rnd(VALUES, 4);
    run(&order, &first);
    use_rnd(VALUES, 4);
    run(&order, &second);

    TEST_ASSERT_EQUAL_INT(first.count, second.count);
    TEST_ASSERT_EQUAL_INT(first.real_seconds, second.real_seconds);
    TEST_ASSERT_EQUAL_INT(first.final_charge, second.final_charge);
    for (int i = 0; i < first.count; i++) {
        TEST_ASSERT_EQUAL_INT(first.lines[i].event, second.lines[i].event);
        TEST_ASSERT_EQUAL_INT(first.lines[i].penalty, second.lines[i].penalty);
        TEST_ASSERT_EQUAL_INT(first.lines[i].battery_tenths, second.lines[i].battery_tenths);
    }

    trip_log_free(&first);
    trip_log_free(&second);
    trip_order_free(&order);
    free_tables();
}

/* Given a route with many steps, then the steps and the log grow in dynamic memory */
void test_trip_with_many_steps_grows_the_log_without_leaks(void)
{
    TripOrder order;
    TripLog log;

    make_tables();
    TEST_ASSERT_EQUAL_INT(1, trip_order_init(&order, 7, "R0007", 0, 100));
    for (int i = 0; i < 100; i++) {
        TEST_ASSERT_EQUAL_INT(1, trip_order_add_step(&order, STEP_MOVE, "A", "B", 0, 10));
    }
    TEST_ASSERT_EQUAL_INT(100, order.n_steps);
    use_rnd(ALWAYS_0, 1);

    run(&order, &log);
    TEST_ASSERT_EQUAL_INT(100, log.count);
    TEST_ASSERT_TRUE(log.capacity >= 100);

    trip_log_free(&log);
    TEST_ASSERT_NULL(log.lines);
    TEST_ASSERT_EQUAL_INT(0, log.count);
    trip_order_free(&order);
    TEST_ASSERT_NULL(order.steps);
    trip_log_free(NULL);
    trip_order_free(NULL);
    free_tables();
}

/* ---------- AC1 - choose the order (console) ---------- */

/* Given two orders, when wrong input is typed, then it is refused and asked again */
void test_trip_console_asks_the_order_and_refuses_wrong_input(void)
{
    TripOrder orders[2];
    char text[2048];
    FILE *in = tmpfile();
    FILE *out = tmpfile();

    TEST_ASSERT_NOT_NULL(in);
    TEST_ASSERT_NOT_NULL(out);
    TEST_ASSERT_EQUAL_INT(1, trip_order_init(&orders[0], 12, "R0002", 0, 100));
    TEST_ASSERT_EQUAL_INT(1, trip_order_init(&orders[1], 15, "R0005", 1, 90));
    fputs("abc\n0\n3\n 2 \n", in);
    rewind(in);

    TEST_ASSERT_EQUAL_INT(1, choose_order_from_console(in, out, orders, 2));
    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "R0005"), text);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "Invalid"), text);

    fclose(in);
    fclose(out);
    trip_order_free(&orders[0]);
    trip_order_free(&orders[1]);
}

/* Given the end of the input, then -1 */
void test_trip_console_end_of_input_returns_minus_1(void)
{
    TripOrder order;
    FILE *in = tmpfile();
    FILE *out = tmpfile();

    TEST_ASSERT_NOT_NULL(in);
    TEST_ASSERT_NOT_NULL(out);
    TEST_ASSERT_EQUAL_INT(1, trip_order_init(&order, 12, "R0002", 0, 100));
    TEST_ASSERT_EQUAL_INT(-1, choose_order_from_console(in, out, &order, 1));

    fclose(in);
    fclose(out);
    trip_order_free(&order);
}

/* The menu option: chooses the order, refuses an empty log path, simulates and writes the log */
void test_trip_console_simulates_and_writes_the_log_file(void)
{
    TripOrder order;
    SimConfig cfg = config();
    char text[2048];
    static char *events[TABLE_SIZE] = { "Nothing", "Crash", "Delay" };
    FILE *in = tmpfile();
    FILE *out = tmpfile();

    TEST_ASSERT_NOT_NULL(in);
    TEST_ASSERT_NOT_NULL(out);
    make_tables();
    set_entry(STEP_TABLE_PAUSING, 0, EVENT_DELAY, 10);
    make_order(&order, 0, 100);
    use_rnd(ALWAYS_0, 1);
    fputs("1\n\n" TEST_LOG_FILE "\n", in);
    rewind(in);

    TEST_ASSERT_EQUAL_INT(1, simulate_trip_from_console(in, out, &order, 1, by_type, &cfg, fixed_rnd,
                                                        NULL, events, 3));
    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "Invalid path"), text);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "Delay"), text);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "SUCCESS"), text);

    FILE *f = fopen(TEST_LOG_FILE, "r");
    TEST_ASSERT_NOT_NULL(f);
    read_all(f, text, sizeof(text));
    fclose(f);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "RESULT;SUCCESS;55.0;45.0;10.0"), text);

    remove(TEST_LOG_FILE);
    fclose(in);
    fclose(out);
    trip_order_free(&order);
    free_tables();
}
