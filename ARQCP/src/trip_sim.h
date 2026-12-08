#ifndef TRIP_SIM_H
#define TRIP_SIM_H

#include <stdio.h>
#include "step_events.h"

/* USAC08 - Simulate an order delivery trip - João Teixeira
 *
 * Battery in integer units (no floating point in the assembly function):
 *   100% = 8 hours of work (forum d=8178: "in 8 hours the battery would be totally empty")
 *        = 28 800 s * 1000 units per second = 28 800 000 units.
 *   Moving: 1000 units per second at 100%; stopped: 600 (40% less, §7.4.2.1).
 *   update_battery computes (moving * 10 + stopped * 6) * factor_percent. */

#define BATTERY_FULL 28800000       /* units of a battery at 100% */
#define BATTERY_UNITS_PER_TENTH 28800   /* units of 0.1% */

#define TRIP_TEXT_SIZE 32           /* names of places: 31 characters and the end of the text */

/* Actions after the event of a step (contract with USAC09: 1, 2, 3) */
#define ACTION_CALL_ANTONIO 1
#define ACTION_RETURN_TO_STATION 2
#define ACTION_CONTINUE 3

/* Result of a trip */
#define TRIP_SUCCESS 1
#define TRIP_ABORTED 0

/* Why a trip was aborted */
#define ABORT_NONE 0
#define ABORT_IMMOBILISED 1         /* Call António */
#define ABORT_LOW_BATTERY 2         /* Return to the robot base station */
#define ABORT_SENSOR_FAILURE 3      /* a sensor reading failed every retry: the robot returns */

/* Struct read and written by the assembly function update_battery (offsets 0, 4, 8, 12) */
typedef struct {
    int charge;                     /* battery units; never below 0 */
    int moving_seconds;             /* seconds moving in this update */
    int stopped_seconds;            /* seconds stopped in this update */
    int factor_percent;             /* 100 regular, 110 refrigerated, 120 refrigerated out of range */
} BatteryUse;

/* Kind of a step of the route; each kind uses the step event table of one type (USAC02) */
typedef enum {
    STEP_MOVE = 0,                  /* moving to a place          -> STEP_TABLE_MOVING */
    STEP_SHOP,                      /* collecting items at a shop -> STEP_TABLE_PAUSING */
    STEP_DELIVERY,                  /* delivering at the spot     -> STEP_TABLE_STOPPING */
    STEP_ELEVATOR                   /* changing level             -> STEP_TABLE_CHANGING */
} StepKind;

typedef struct {
    StepKind kind;
    char from[TRIP_TEXT_SIZE];
    char to[TRIP_TEXT_SIZE];
    int level;
    int planned_seconds;            /* expected duration of the step, without events */
} TripStep;

/* One order and the route of its robot (a robot serves one order per trip, forum d=6653) */
typedef struct {
    int order_id;
    char robot_id[TRIP_TEXT_SIZE];
    int refrigerated;               /* 1 refrigerated robot, 0 regular */
    int start_charge;               /* battery units at the start */
    TripStep *steps;                /* dynamic array (§7.4.2.1) */
    int n_steps;
    int capacity;
} TripOrder;

/* Parameters that the forum may still change (D10 of the readme) */
typedef struct {
    int factor_regular;             /* 100 */
    int factor_refrigerated;        /* 110 */
    int factor_out_of_range;        /* 120: both medians out of range (forum d=8401) */
    int temp_min, temp_max;         /* 2 and 6 °C */
    int hum_min, hum_max;           /* 50 and 70 % */
    int sensor_readings;            /* 5 readings per step */
    int sensor_retries;             /* tries of one reading before the trip is aborted */
    int return_margin_percent;      /* battery kept on the way back (forum d=8395 not answered: 0) */
} SimConfig;

/* Source of random values from 0 to 15: get_rnd_value in the application, a fixed list in tests */
typedef unsigned char (*RandomSource)(void);

/* Source of sensor lines {"hum":xx, "temp":xx}: 1 and the line in `line`, or 0 if nothing was read */
typedef int (*SensorReadFn)(void *ctx, char *line, int size);

typedef struct {
    SensorReadFn read;
    void *ctx;
} SensorSource;

/* Simulated source: returns the lines of a list, one per call, starting again after the last */
typedef struct {
    const char **lines;
    int count;
    int next;
} SimulatedSensors;

/* One line of the log (format of USAC09) */
typedef struct {
    int step;                       /* 1, 2, ... */
    StepKind kind;
    char from[TRIP_TEXT_SIZE];
    char to[TRIP_TEXT_SIZE];
    int level;
    int seconds;                    /* real seconds of the step: planned + positive penalty */
    int battery_tenths;             /* battery after the step, in tenths of % */
    int event;                      /* index in the global event table (USAC01) */
    int penalty;                    /* penalty of the step event, minutes */
    int action;                     /* ACTION_* */
} TripLogLine;

/* Log of one trip, kept in memory for USAC09 and USAC10 */
typedef struct {
    TripLogLine *lines;             /* dynamic array that grows (§7.4.2.1) */
    int count;
    int capacity;
    int status;                     /* TRIP_SUCCESS or TRIP_ABORTED */
    int abort_reason;               /* ABORT_* */
    int abort_step;                 /* step where the trip was aborted, 0 if it was not */
    int real_seconds;
    int expected_seconds;
    int final_charge;
} TripLog;

/* Assembly (RV32IM): subtracts (moving * 10 + stopped * 6) * factor from use->charge, never below 0.
 * Returns 1 if the charge is still above 0, 0 if it is 0, if `use` is NULL or a value is negative
 * (then nothing changes). */
int update_battery(BatteryUse *use);

/* Default parameters of the statement and the forum */
void sim_default_config(SimConfig *cfg);

/* Units that a step uses: the same formula as update_battery, without changing any charge */
long long battery_cost(long long moving_seconds, long long stopped_seconds, int factor_percent);

/* Step event table type of a step kind */
StepTableType step_table_type(StepKind kind);

/* "MOVE", "SHOP", "DELIVERY" or "ELEVATOR" */
const char *step_kind_name(StepKind kind);

/* Action after an event: Call António if immobilised (even with battery, A5), Return to the station
 * if the charge is less than the units needed, otherwise Continue (equal is enough) */
int choose_action(int penalty, long long charge, long long units_needed);

/* Order: starts empty; 1 on success, 0 on bad arguments */
int trip_order_init(TripOrder *order, int order_id, const char *robot_id, int refrigerated,
                    int start_percent);

/* Adds a step at the end, growing the array; 1 on success, 0 on bad arguments or no memory */
int trip_order_add_step(TripOrder *order, StepKind kind, const char *from, const char *to,
                        int level, int planned_seconds);

/* Frees the steps; accepts NULL */
void trip_order_free(TripOrder *order);

/* Simulated sensors over a list of lines */
void simulated_sensors_init(SensorSource *source, SimulatedSensors *sim, const char **lines, int count);

/* Factor of a step: regular robot -> factor_regular, without reading the sensors.
 * Refrigerated robot -> sensor_readings readings (each retried up to sensor_retries times),
 * extract_data on each, median of the temperatures and of the humidities; factor_out_of_range if
 * BOTH medians are out of their range, otherwise factor_refrigerated.
 * The medians are written to *temp_median and *hum_median (may be NULL). Returns 0 if a reading
 * failed every retry or the memory ran out. */
int read_step_factor(int refrigerated, SensorSource *sensors, const SimConfig *cfg,
                     int *temp_median, int *hum_median);

/* Checks that every step has the step event table of its type. Returns 1 if so; otherwise 0 and
 * `error` names the first step without table (AC2). `error` may be NULL. */
int check_step_tables(const TripOrder *order, StepEventTable *tables_by_type[STEP_TABLES_COUNT],
                      char *error, int error_size);

/* Simulates the trip without reading the keyboard or printing (USAC10 calls it many times).
 * Returns 1 if the trip ran (log->status says SUCCESS or ABORTED), 0 if it did not start
 * (no steps, a step without table, bad arguments or no memory): then `error` has the reason.
 * The log must be freed with trip_log_free in both cases. */
int simulate_trip(const TripOrder *order, StepEventTable *tables_by_type[STEP_TABLES_COUNT],
                  const SimConfig *cfg, RandomSource rnd, SensorSource *sensors,
                  TripLog *log, char *error, int error_size);

/* ---------- log and result (trip_log.c) ---------- */

/* Frees the lines of the log; accepts NULL */
void trip_log_free(TripLog *log);

/* Writes the log: header, one line per step and the line RESULT;<SUCCESS|ABORTED>;real;expected;diff
 * (minutes and battery with one decimal). Returns 1 on success. */
int write_trip_log(FILE *out, const TripLog *log);

/* Writes the result block: success or abort, real time, expected time, difference, battery */
void print_trip_result(FILE *out, const TripOrder *order, const TripLog *log);

/* Writes one line per step with the name of the event (get_event on the global table of USAC01) */
void print_trip_steps(FILE *out, const TripLog *log, char *event_table[], int n_events);

/* Lists the orders and asks the number until it is valid (AC1, §5.2.3).
 * Returns the index in `orders`, or -1 if the input ends. */
int choose_order_from_console(FILE *in, FILE *out, const TripOrder *orders, int n);

/* Menu option: chooses the order, asks the log path (empty is refused), simulates, shows the steps
 * and the result and writes the log. With FEATURE_TRIP_SIMULATION 0 it only says that the feature
 * is not available. Returns 1 if a trip was simulated. */
int simulate_trip_from_console(FILE *in, FILE *out, const TripOrder *orders, int n,
                               StepEventTable *tables_by_type[STEP_TABLES_COUNT], const SimConfig *cfg,
                               RandomSource rnd, SensorSource *sensors,
                               char *event_table[], int n_events);

#endif
