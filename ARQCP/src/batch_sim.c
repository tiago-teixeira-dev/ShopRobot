#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "config.h"
#include "batch_sim.h"

/* USAC10 - Run a batch simulation of a set of trips with statistics - João Teixeira
 * Empty functions: the unit tests are written first (#459). */

void batch_stats_init(BatchStats *stats)
{
    (void) stats;
}

void batch_stats_add(BatchStats *stats, const TripLog *log)
{
    (void) stats;
    (void) log;
}

int parse_order_selection(const char *text, const TripOrder *orders, int n,
                          int **selected, int *count, char *error, int error_size)
{
    (void) text;
    (void) orders;
    (void) n;
    (void) error;
    (void) error_size;
    if (selected != NULL) {
        *selected = NULL;
    }
    if (count != NULL) {
        *count = 0;
    }
    return 0;
}

int run_batch(const TripOrder *orders, const int *selected, int count,
              StepEventTable *tables_by_type[STEP_TABLES_COUNT], const SimConfig *cfg,
              RandomSource rnd, SensorSource *sensors, BatchStats *stats, FILE *progress)
{
    (void) orders;
    (void) selected;
    (void) count;
    (void) tables_by_type;
    (void) cfg;
    (void) rnd;
    (void) sensors;
    (void) stats;
    (void) progress;
    return 0;
}

void print_batch_stats(FILE *out, const BatchStats *stats)
{
    (void) out;
    (void) stats;
}

int batch_simulation_from_console(FILE *in, FILE *out, const TripOrder *orders, int n,
                                  StepEventTable *tables_by_type[STEP_TABLES_COUNT],
                                  const SimConfig *cfg, RandomSource rnd, SensorSource *sensors)
{
    (void) in;
    (void) out;
    (void) orders;
    (void) n;
    (void) tables_by_type;
    (void) cfg;
    (void) rnd;
    (void) sensors;
    return 0;
}
