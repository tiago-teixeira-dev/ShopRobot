#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "asm.h"
#include "config.h"
#include "csv_line.h"
#include "batch_sim.h"

/* USAC10 - Run a batch simulation of a set of trips with statistics - João Teixeira */

#define BATCH_LINE_SIZE 256

static void set_error(char *error, int size, const char *text)
{
    if (error != NULL && size > 0) {
        snprintf(error, size, "%s", text);
    }
}

/* ---------- statistics ---------- */

void batch_stats_init(BatchStats *stats)
{
    if (stats != NULL) {
        memset(stats, 0, sizeof(*stats));
    }
}

void batch_stats_add(BatchStats *stats, const TripLog *log)
{
    if (stats == NULL || log == NULL) {
        return;
    }
    stats->trips++;
    if (log->status == TRIP_SUCCESS) {
        /* AC4: only completed trips; an aborted one stops early, so its real time is not comparable */
        int diff = log->real_seconds - log->expected_seconds;
        stats->completed++;
        stats->diff_sum += diff;
        if (stats->completed == 1 || diff > stats->diff_max) {
            stats->diff_max = diff;
        }
    } else {
        stats->aborted++;
        if (log->abort_reason == ABORT_IMMOBILISED) {
            stats->call_antonio++;
        } else {
            stats->return_station++;    /* low battery or sensor failure: the robot returns */
        }
    }
}

/* part / total in %, 0 if total is 0 */
static double percent(int part, int total)
{
    return total > 0 ? 100.0 * part / total : 0.0;
}

void print_batch_stats(FILE *out, const BatchStats *stats)
{
    if (out == NULL || stats == NULL) {
        return;
    }
    fputs("\n=== Batch simulation statistics ===\n", out);
    fprintf(out, "Trips simulated: %d", stats->trips);
    if (stats->not_started > 0) {
        fprintf(out, " (%d orders could not start)", stats->not_started);
    }
    fputc('\n', out);
    fprintf(out, "Completed: %d (%.1f%%)\n", stats->completed, percent(stats->completed, stats->trips));
    fprintf(out, "Aborted: %d (%.1f%%)\n", stats->aborted, percent(stats->aborted, stats->trips));
    if (stats->completed > 0) {
        fprintf(out, "Real - expected duration of the completed trips: average %.1f min, maximum %.1f min\n",
                stats->diff_sum / 60.0 / stats->completed, stats->diff_max / 60.0);
    } else {
        fputs("Real - expected duration: no completed trip\n", out);
    }
    fputs("Aborted trips by action:\n", out);
    fprintf(out, "  Call António: %d (%.1f%% of the aborted trips)\n", stats->call_antonio,
            percent(stats->call_antonio, stats->aborted));
    fprintf(out, "  Return to Robot Base Station: %d (%.1f%% of the aborted trips)\n",
            stats->return_station, percent(stats->return_station, stats->aborted));
}

/* ---------- AC1 - set of orders ---------- */

/* Index of the order with this number, -1 if there is none */
static int find_order(const TripOrder *orders, int n, long order_id)
{
    for (int i = 0; i < n; i++) {
        if (orders[i].order_id == order_id) {
            return i;
        }
    }
    return -1;
}

int parse_order_selection(const char *text, const TripOrder *orders, int n,
                          int **selected, int *count, char *error, int error_size)
{
    char line[BATCH_LINE_SIZE];

    if (selected == NULL || count == NULL) {
        set_error(error, error_size, "Invalid arguments.");
        return 0;
    }
    *selected = NULL;
    *count = 0;
    if (text == NULL || orders == NULL || n <= 0) {
        set_error(error, error_size, "There are no orders to simulate.");
        return 0;
    }
    if (strlen(text) >= sizeof(line)) {
        set_error(error, error_size, "The text is too long.");
        return 0;
    }
    snprintf(line, sizeof(line), "%s", text);
    trim_string(line);                          /* Sprint 2 assembly */
    if (line[0] == '\0') {
        set_error(error, error_size, "Type all or at least one order number.");
        return 0;
    }

    int *chosen = malloc((size_t) n * sizeof(int));     /* §7.4.2.1: at most n orders */
    if (chosen == NULL) {
        set_error(error, error_size, "Not enough memory.");
        return 0;
    }
    int k = 0;

    if (strcmp(line, "all") == 0 || strcmp(line, "ALL") == 0) {
        for (int i = 0; i < n; i++) {
            chosen[k++] = i;
        }
    } else {
        char *start = line;
        for (;;) {
            char *comma = strchr(start, ',');
            if (comma != NULL) {
                *comma = '\0';
            }
            trim_string(start);
            char *end = NULL;
            long id = strtol(start, &end, 10);
            int index = (start[0] != '\0' && *end == '\0' && id > 0) ? find_order(orders, n, id) : -1;
            if (index < 0) {
                if (error != NULL && error_size > 0) {
                    snprintf(error, error_size, "\"%s\" is not the number of an order of the list.", start);
                }
                free(chosen);
                return 0;
            }
            for (int i = 0; i < k; i++) {
                if (chosen[i] == index) {
                    set_error(error, error_size, "An order cannot be chosen twice.");
                    free(chosen);
                    return 0;
                }
            }
            chosen[k++] = index;
            if (comma == NULL) {
                break;
            }
            start = comma + 1;
        }
    }

    *selected = chosen;
    *count = k;
    return 1;
}

/* ---------- AC2 - trips one after the other ---------- */

int run_batch(const TripOrder *orders, const int *selected, int count,
              StepEventTable *tables_by_type[STEP_TABLES_COUNT], const SimConfig *cfg,
              RandomSource rnd, SensorSource *sensors, BatchStats *stats, FILE *progress)
{
    char error[160];

    if (stats == NULL) {
        return 0;
    }
    batch_stats_init(stats);
    if (orders == NULL || selected == NULL || count < 0 || cfg == NULL || rnd == NULL) {
        return 0;
    }

    for (int i = 0; i < count; i++) {
        const TripOrder *order = &orders[selected[i]];
        TripLog log;

        /* the USAC08 simulation: no keyboard, no printing */
        if (!simulate_trip(order, tables_by_type, cfg, rnd, sensors, &log, error, sizeof(error))) {
            stats->not_started++;
            if (progress != NULL) {
                fprintf(progress, "Trip %d/%d: order %d cannot start: %s\n", i + 1, count,
                        order->order_id, error);
            }
        } else {
            batch_stats_add(stats, &log);
            if (progress != NULL) {
                fprintf(progress, "Trip %d/%d: order %d, robot %s: %s, real %.1f min, expected %.1f min\n",
                        i + 1, count, order->order_id, order->robot_id,
                        log.status == TRIP_SUCCESS ? "completed"
                        : log.abort_reason == ABORT_IMMOBILISED ? "aborted (Call António)"
                        : "aborted (Return to Robot Base Station)",
                        log.real_seconds / 60.0, log.expected_seconds / 60.0);
            }
        }
        trip_log_free(&log);                    /* §7.4.2.1: each log is freed before the next trip */
    }
    return 1;
}

/* ---------- console (§5.2.3) ---------- */

/* Reads one line without the line break; a line longer than the buffer is returned empty.
 * 0 if the input ends. */
static int read_line(FILE *in, char *line, int size)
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
    return 1;
}

int batch_simulation_from_console(FILE *in, FILE *out, const TripOrder *orders, int n,
                                  StepEventTable *tables_by_type[STEP_TABLES_COUNT],
                                  const SimConfig *cfg, RandomSource rnd, SensorSource *sensors)
{
    char line[BATCH_LINE_SIZE];
    char error[160];
    int *selected = NULL;
    int count = 0;
    BatchStats stats;

    if (in == NULL || out == NULL) {
        return 0;
    }
    if (!FEATURE_BATCH_SIMULATION) {
        fputs("This feature is not available yet.\n", out);
        return 0;
    }
    if (orders == NULL || n <= 0) {
        fputs("There are no orders to simulate.\n", out);
        return 0;
    }

    fputs("Orders:\n", out);
    for (int i = 0; i < n; i++) {
        fprintf(out, "  order %d, robot %s (%s), battery %d%%, %d steps\n", orders[i].order_id,
                orders[i].robot_id, orders[i].refrigerated ? "refrigerated" : "regular",
                orders[i].start_charge / (BATTERY_FULL / 100), orders[i].n_steps);
    }
    for (;;) {                                  /* AC1: the set is asked until it is valid */
        fputs("Orders to simulate (all, or order numbers separated by commas): ", out);
        if (!read_line(in, line, sizeof(line))) {
            return 0;
        }
        if (parse_order_selection(line, orders, n, &selected, &count, error, sizeof(error))) {
            break;
        }
        fprintf(out, "Invalid set: %s\n", error);
    }

    /* AC2: from here on nothing is read until the statistics are shown */
    fprintf(out, "Simulating %d trips, one after the other...\n", count);
    int ok = run_batch(orders, selected, count, tables_by_type, cfg, rnd, sensors, &stats, out);
    if (ok) {
        print_batch_stats(out, &stats);
    }
    free(selected);
    return ok;
}
