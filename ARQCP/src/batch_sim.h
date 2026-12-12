#ifndef BATCH_SIM_H
#define BATCH_SIM_H

#include <stdio.h>
#include "step_events.h"
#include "trip_sim.h"

/* USAC10 - Run a batch simulation of a set of trips with statistics - João Teixeira
 *
 * Each order of the chosen set is simulated in turn with simulate_trip (USAC08), without reading
 * the keyboard between trips. At the end the statistics of the whole batch are shown. */

typedef struct {
    int trips;                  /* trips that ran (completed + aborted) */
    int not_started;            /* orders that could not start (no steps, step without table) */
    int completed;
    int aborted;
    int call_antonio;           /* aborted with Call António (ABORT_IMMOBILISED) */
    int return_station;         /* aborted with Return to the station (low battery, sensor failure) */
    long long diff_sum;         /* sum of real - expected seconds of the completed trips */
    int diff_max;               /* maximum real - expected seconds of a completed trip */
} BatchStats;

/* Empty statistics */
void batch_stats_init(BatchStats *stats);

/* Adds the result of one trip that ran (log->status SUCCESS or ABORTED) */
void batch_stats_add(BatchStats *stats, const TripLog *log);

/* Reads the set of orders: "all" or order numbers separated by commas ("12, 15").
 * Unknown, repeated or non-numeric numbers and an empty text are refused.
 * On success returns 1 and *selected is a new dynamic array of indexes of `orders` (free it),
 * with *count entries. On error returns 0, *selected is NULL and `error` has the reason. */
int parse_order_selection(const char *text, const TripOrder *orders, int n,
                          int **selected, int *count, char *error, int error_size);

/* Simulates the selected orders one after the other and fills `stats` (it starts empty).
 * `progress` gets one line per trip (may be NULL). Returns 1 if the arguments are valid. */
int run_batch(const TripOrder *orders, const int *selected, int count,
              StepEventTable *tables_by_type[STEP_TABLES_COUNT], const SimConfig *cfg,
              RandomSource rnd, SensorSource *sensors, BatchStats *stats, FILE *progress);

/* Writes the statistics: trips, success rate, average and maximum difference (completed trips),
 * and the aborted trips by action with their percentage of the aborted trips */
void print_batch_stats(FILE *out, const BatchStats *stats);

/* Menu option: lists the orders, asks the set until it is valid (§5.2.3), runs the batch without
 * asking anything else and shows the statistics. With FEATURE_BATCH_SIMULATION 0 it only says that
 * the feature is not available. Returns 1 if the batch ran. */
int batch_simulation_from_console(FILE *in, FILE *out, const TripOrder *orders, int n,
                                  StepEventTable *tables_by_type[STEP_TABLES_COUNT],
                                  const SimConfig *cfg, RandomSource rnd, SensorSource *sensors);

#endif
