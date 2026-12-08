#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "asm.h"
#include "config.h"
#include "csv_line.h"
#include "step_events.h"
#include "trip_sim.h"

/* USAC08 - Simulate an order delivery trip - João Teixeira */

#define CONSOLE_LINE_SIZE 256
#define SENSOR_LINE_SIZE 128
#define MAX_UPDATE_SECONDS (24 * 3600)  /* one update of the battery: a day empties it anyway */

/* ---------- small helpers ---------- */

static void set_error(char *error, int size, const char *text)
{
    if (error != NULL && size > 0) {
        snprintf(error, size, "%s", text);
    }
}

static int is_moving(StepKind kind)
{
    return kind == STEP_MOVE;
}

static int clamp_seconds(long long seconds)
{
    if (seconds < 0) {
        return 0;
    }
    return seconds > MAX_UPDATE_SECONDS ? MAX_UPDATE_SECONDS : (int) seconds;
}

/* Battery update of `seconds` at the rate of the step, with the assembly function (struct) */
static int use_battery(int charge, StepKind kind, long long seconds, int factor)
{
    int s = clamp_seconds(seconds);
    BatteryUse use = { charge, is_moving(kind) ? s : 0, is_moving(kind) ? 0 : s, factor };
    update_battery(&use);
    return use.charge;
}

/* ---------- configuration, battery and action ---------- */

void sim_default_config(SimConfig *cfg)
{
    if (cfg == NULL) {
        return;
    }
    cfg->factor_regular = 100;
    cfg->factor_refrigerated = 110;
    cfg->factor_out_of_range = 120;
    cfg->temp_min = 2;
    cfg->temp_max = 6;
    cfg->hum_min = 50;
    cfg->hum_max = 70;
    cfg->sensor_readings = 5;
    cfg->sensor_retries = 3;
    cfg->return_margin_percent = 0;
}

long long battery_cost(long long moving_seconds, long long stopped_seconds, int factor_percent)
{
    return (moving_seconds * 10 + stopped_seconds * 6) * factor_percent;
}

StepTableType step_table_type(StepKind kind)
{
    switch (kind) {
    case STEP_SHOP:
        return STEP_TABLE_PAUSING;
    case STEP_DELIVERY:
        return STEP_TABLE_STOPPING;
    case STEP_ELEVATOR:
        return STEP_TABLE_CHANGING;
    default:
        return STEP_TABLE_MOVING;
    }
}

const char *step_kind_name(StepKind kind)
{
    switch (kind) {
    case STEP_MOVE:
        return "MOVE";
    case STEP_SHOP:
        return "SHOP";
    case STEP_DELIVERY:
        return "DELIVERY";
    case STEP_ELEVATOR:
        return "ELEVATOR";
    default:
        return "UNKNOWN";
    }
}

int choose_action(int penalty, long long charge, long long units_needed)
{
    if (penalty < 0) {
        return ACTION_CALL_ANTONIO;         /* a robot that cannot move cannot return (A5) */
    }
    if (charge < units_needed) {
        return ACTION_RETURN_TO_STATION;
    }
    return ACTION_CONTINUE;
}

/* ---------- order ---------- */

int trip_order_init(TripOrder *order, int order_id, const char *robot_id, int refrigerated,
                    int start_percent)
{
    if (order == NULL || robot_id == NULL || start_percent < 0 || start_percent > 100) {
        return 0;
    }
    order->order_id = order_id;
    snprintf(order->robot_id, sizeof(order->robot_id), "%s", robot_id);
    order->refrigerated = refrigerated != 0;
    order->start_charge = start_percent * (BATTERY_FULL / 100);
    order->steps = NULL;
    order->n_steps = 0;
    order->capacity = 0;
    return 1;
}

int trip_order_add_step(TripOrder *order, StepKind kind, const char *from, const char *to,
                        int level, int planned_seconds)
{
    if (order == NULL || from == NULL || to == NULL || (int) kind < 0 || (int) kind > (int) STEP_ELEVATOR
        || planned_seconds < 0 || planned_seconds > MAX_UPDATE_SECONDS) {
        return 0;
    }
    if (order->n_steps == order->capacity) {
        int capacity = order->capacity == 0 ? 4 : order->capacity * 2;
        TripStep *grown = realloc(order->steps, capacity * sizeof(TripStep));
        if (grown == NULL) {
            return 0;                       /* the steps already there are kept */
        }
        order->steps = grown;
        order->capacity = capacity;
    }
    TripStep *step = &order->steps[order->n_steps];
    step->kind = kind;
    snprintf(step->from, sizeof(step->from), "%s", from);
    snprintf(step->to, sizeof(step->to), "%s", to);
    step->level = level;
    step->planned_seconds = planned_seconds;
    order->n_steps++;
    return 1;
}

void trip_order_free(TripOrder *order)
{
    if (order == NULL) {
        return;
    }
    free(order->steps);
    order->steps = NULL;
    order->n_steps = 0;
    order->capacity = 0;
}

/* ---------- sensors ---------- */

static int simulated_read(void *ctx, char *line, int size)
{
    SimulatedSensors *sim = ctx;
    if (sim == NULL || sim->lines == NULL || sim->count <= 0 || line == NULL || size <= 0) {
        return 0;
    }
    snprintf(line, size, "%s", sim->lines[sim->next % sim->count]);
    sim->next++;
    return 1;
}

void simulated_sensors_init(SensorSource *source, SimulatedSensors *sim, const char **lines, int count)
{
    if (source == NULL || sim == NULL) {
        return;
    }
    sim->lines = lines;
    sim->count = count;
    sim->next = 0;
    source->read = simulated_read;
    source->ctx = sim;
}

/* One reading with extract_data; a failed reading is tried again up to sensor_retries times */
static int read_one(SensorSource *sensors, const SimConfig *cfg, int *temp, int *hum)
{
    char line[SENSOR_LINE_SIZE];
    int tries = cfg->sensor_retries > 0 ? cfg->sensor_retries : 1;

    for (int i = 0; i < tries; i++) {
        if (sensors->read(sensors->ctx, line, sizeof(line)) && extract_data(line, temp, hum)) {
            return 1;
        }
    }
    return 0;
}

int read_step_factor(int refrigerated, SensorSource *sensors, const SimConfig *cfg,
                     int *temp_median, int *hum_median)
{
    if (cfg == NULL) {
        return 0;
    }
    if (!refrigerated) {
        return cfg->factor_regular;         /* a regular robot does not read the sensors */
    }
    int n = cfg->sensor_readings;
    if (sensors == NULL || sensors->read == NULL || n <= 0) {
        return 0;
    }

    int *temps = malloc(n * sizeof(int));   /* §7.4.2.1: arrays in dynamic memory */
    int *hums = malloc(n * sizeof(int));
    int factor = 0;
    int tm = 0;
    int hm = 0;

    if (temps != NULL && hums != NULL) {
        int ok = 1;
        for (int i = 0; ok && i < n; i++) {
            ok = read_one(sensors, cfg, &temps[i], &hums[i]);
        }
        if (ok && median(temps, n, &tm) && median(hums, n, &hm)) {
            int temp_out = tm < cfg->temp_min || tm > cfg->temp_max;
            int hum_out = hm < cfg->hum_min || hm > cfg->hum_max;
            /* forum d=8401: a conjunction, BOTH medians out of range */
            factor = temp_out && hum_out ? cfg->factor_out_of_range : cfg->factor_refrigerated;
            if (temp_median != NULL) {
                *temp_median = tm;
            }
            if (hum_median != NULL) {
                *hum_median = hm;
            }
        }
    }
    free(temps);
    free(hums);
    return factor;
}

/* ---------- tables and log ---------- */

int check_step_tables(const TripOrder *order, StepEventTable *tables_by_type[STEP_TABLES_COUNT],
                      char *error, int error_size)
{
    char text[160];

    if (order == NULL || tables_by_type == NULL) {
        set_error(error, error_size, "There is no order or no step event tables.");
        return 0;
    }
    if (order->n_steps <= 0 || order->steps == NULL) {
        set_error(error, error_size, "The order has no steps.");
        return 0;
    }
    for (int i = 0; i < order->n_steps; i++) {
        const TripStep *step = &order->steps[i];
        StepEventTable *table = tables_by_type[step_table_type(step->kind)];
        if (table == NULL || table->events == NULL) {
            snprintf(text, sizeof(text), "step %d (%s, %s) has no step event table.", i + 1,
                     step_kind_name(step->kind), step->from);
            set_error(error, error_size, text);
            return 0;
        }
        if (table->count < STEP_EVENTS_SIZE) {
            snprintf(text, sizeof(text), "the step event table of step %d (%s) has %d of %d entries.",
                     i + 1, step_kind_name(step->kind), table->count, STEP_EVENTS_SIZE);
            set_error(error, error_size, text);
            return 0;
        }
    }
    return 1;
}

static int log_add(TripLog *log, const TripLogLine *line)
{
    if (log->count == log->capacity) {
        int capacity = log->capacity == 0 ? 8 : log->capacity * 2;
        TripLogLine *grown = realloc(log->lines, capacity * sizeof(TripLogLine));
        if (grown == NULL) {
            return 0;
        }
        log->lines = grown;
        log->capacity = capacity;
    }
    log->lines[log->count++] = *line;
    return 1;
}

/* ---------- simulation ---------- */

int simulate_trip(const TripOrder *order, StepEventTable *tables_by_type[STEP_TABLES_COUNT],
                  const SimConfig *cfg, RandomSource rnd, SensorSource *sensors,
                  TripLog *log, char *error, int error_size)
{
    if (log == NULL) {
        set_error(error, error_size, "There is no log.");
        return 0;
    }
    memset(log, 0, sizeof(*log));
    log->status = TRIP_ABORTED;
    if (order == NULL || cfg == NULL || rnd == NULL) {
        set_error(error, error_size, "Invalid arguments of the simulation.");
        return 0;
    }
    if (!check_step_tables(order, tables_by_type, error, error_size)) {
        return 0;                           /* AC2: the trip does not start */
    }
    set_error(error, error_size, "");

    int charge = order->start_charge;
    long long moved_seconds = 0;            /* moving time done: the way back to the station */
    long long real = 0;
    long long margin = (long long) cfg->return_margin_percent * (BATTERY_FULL / 100);

    for (int i = 0; i < order->n_steps; i++) {
        log->expected_seconds += order->steps[i].planned_seconds;
    }
    log->status = TRIP_SUCCESS;

    for (int i = 0; i < order->n_steps; i++) {
        const TripStep *step = &order->steps[i];
        StepEventTable *table = tables_by_type[step_table_type(step->kind)];
        short event = 0;
        short penalty = 0;
        TripLogLine line;

        /* AC3: a random value 0 to 15 picks the entry of the table of the step */
        unsigned char value = rnd() & 0x0F;
        get_step_event(table->events, STEP_EVENTS_SIZE, value, &event, &penalty);

        line.step = i + 1;
        line.kind = step->kind;
        snprintf(line.from, sizeof(line.from), "%s", step->from);
        snprintf(line.to, sizeof(line.to), "%s", step->to);
        line.level = step->level;
        line.event = event;
        line.penalty = penalty;
        line.seconds = 0;

        /* AC8: a refrigerated robot reads the sensors at the start of EVERY step, also one that
         * ends with Call António (a regular robot does not read them) */
        int factor = read_step_factor(order->refrigerated, sensors, cfg, NULL, NULL);
        int action;
        int reason = ABORT_NONE;
        if (penalty < 0) {
            action = ACTION_CALL_ANTONIO;   /* AC4: first, even if the sensors failed (A5) */
            reason = ABORT_IMMOBILISED;
        } else {
            if (factor == 0) {
                action = ACTION_RETURN_TO_STATION;
                reason = ABORT_SENSOR_FAILURE;
            } else {
                /* forum d=8221: the penalty is a delay in minutes, so it also uses battery */
                long long delay = (long long) penalty * 60;
                charge = use_battery(charge, step->kind, delay, factor);

                /* needed: this step, the steps after it and the way back (Q2 of the readme) */
                long long moving = moved_seconds;
                long long stopped = 0;
                for (int j = i; j < order->n_steps; j++) {
                    if (is_moving(order->steps[j].kind)) {
                        moving += order->steps[j].planned_seconds;
                    } else {
                        stopped += order->steps[j].planned_seconds;
                    }
                }
                long long needed = battery_cost(moving, stopped, factor) + margin;

                action = choose_action(penalty, charge, needed);
                if (action == ACTION_RETURN_TO_STATION) {
                    reason = ABORT_LOW_BATTERY;     /* AC5 */
                    line.seconds = (int) delay;
                } else {
                    charge = use_battery(charge, step->kind, step->planned_seconds, factor);
                    if (is_moving(step->kind)) {
                        moved_seconds += step->planned_seconds;
                    }
                    line.seconds = step->planned_seconds + (int) delay;     /* AC6 */
                }
            }
        }

        real += line.seconds;
        line.action = action;
        line.battery_tenths = charge / BATTERY_UNITS_PER_TENTH;
        if (!log_add(log, &line)) {
            set_error(error, error_size, "Not enough memory for the log.");
            return 0;
        }
        if (reason != ABORT_NONE) {
            log->status = TRIP_ABORTED;
            log->abort_reason = reason;
            log->abort_step = i + 1;
            break;
        }
    }

    log->real_seconds = (int) real;
    log->final_charge = charge;
    return 1;
}

/* ---------- console (§5.2.3: wrong input is refused and asked again) ---------- */

/* Reads one line without the line break, cleaned with trim_string. 0 if the input ends.
 * A line longer than the buffer is discarded and returned empty (so it is refused). */
static int read_console_line(FILE *in, char *line, int size)
{
    if (fgets(line, size, in) == NULL) {
        return 0;
    }
    if (strchr(line, '\n') == NULL && !feof(in)) {
        int c;
        while ((c = fgetc(in)) != EOF && c != '\n') {
            /* the rest of the line is discarded */
        }
        line[0] = '\0';
        return 1;
    }
    csv_strip_eol(line);
    trim_string(line);                      /* Sprint 2: no spaces at the ends */
    return 1;
}

int choose_order_from_console(FILE *in, FILE *out, const TripOrder *orders, int n)
{
    char line[CONSOLE_LINE_SIZE];

    if (in == NULL || out == NULL || orders == NULL || n <= 0) {
        return -1;
    }
    fputs("Orders:\n", out);
    for (int i = 0; i < n; i++) {
        fprintf(out, "%2d) order %d, robot %s (%s), battery %d%%, %d steps\n", i + 1,
                orders[i].order_id, orders[i].robot_id,
                orders[i].refrigerated ? "refrigerated" : "regular",
                orders[i].start_charge / (BATTERY_FULL / 100), orders[i].n_steps);
    }
    for (;;) {
        fprintf(out, "Order to simulate (1 to %d): ", n);
        if (!read_console_line(in, line, sizeof(line))) {
            return -1;
        }
        char *end = NULL;
        long choice = strtol(line, &end, 10);
        if (line[0] != '\0' && end != NULL && *end == '\0' && choice >= 1 && choice <= n) {
            return (int) choice - 1;
        }
        fprintf(out, "Invalid order: type a number from 1 to %d.\n", n);
    }
}

/* Asks the path of the log file until it is not empty; 0 if the input ends */
static int read_log_path(FILE *in, FILE *out, char *path, int size)
{
    for (;;) {
        fputs("Path of the log file: ", out);
        if (!read_console_line(in, path, size)) {
            return 0;
        }
        if (path[0] != '\0') {
            return 1;
        }
        fputs("Invalid path: it cannot be empty.\n", out);
    }
}

int simulate_trip_from_console(FILE *in, FILE *out, const TripOrder *orders, int n,
                               StepEventTable *tables_by_type[STEP_TABLES_COUNT], const SimConfig *cfg,
                               RandomSource rnd, SensorSource *sensors,
                               char *event_table[], int n_events)
{
    char path[CONSOLE_LINE_SIZE];
    char error[160];
    TripLog log;

    if (in == NULL || out == NULL) {
        return 0;
    }
    if (!FEATURE_TRIP_SIMULATION) {
        fputs("This feature is not available yet.\n", out);
        return 0;
    }
    int index = choose_order_from_console(in, out, orders, n);
    if (index < 0 || !read_log_path(in, out, path, sizeof(path))) {
        return 0;
    }
    if (!simulate_trip(&orders[index], tables_by_type, cfg, rnd, sensors, &log, error, sizeof(error))) {
        fprintf(out, "The trip cannot start: %s\n", error);
        trip_log_free(&log);
        return 0;
    }

    print_trip_steps(out, &log, event_table, n_events);
    print_trip_result(out, &orders[index], &log);

    FILE *f = fopen(path, "w");
    if (f == NULL) {
        fprintf(out, "The log could not be written to %s.\n", path);
    } else {
        int ok = write_trip_log(f, &log);
        ok = fclose(f) == 0 && ok;
        fprintf(out, ok ? "Log written to %s.\n" : "The log could not be written to %s.\n", path);
    }
    trip_log_free(&log);
    return 1;
}
