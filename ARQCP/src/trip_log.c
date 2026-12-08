#include <stdio.h>
#include <stdlib.h>
#include "asm.h"
#include "trip_sim.h"

/* USAC08 - Log of the trip and result shown to the user (format of USAC09) - João Teixeira */

/* Seconds as minutes with one decimal ("55.0", "-35.0"); with_sign adds "+" to a positive value */
static void format_minutes(char *out, size_t size, long long seconds, int with_sign)
{
    long long tenths = (seconds < 0 ? -seconds : seconds) / 6;
    const char *sign = seconds < 0 ? "-" : (with_sign ? "+" : "");
    snprintf(out, size, "%s%lld.%lld", sign, tenths / 10, tenths % 10);
}

static int battery_tenths(int charge)
{
    return charge / BATTERY_UNITS_PER_TENTH;
}

static const char *action_name(int action)
{
    switch (action) {
    case ACTION_CALL_ANTONIO:
        return "Call António";
    case ACTION_RETURN_TO_STATION:
        return "Return to the robot base station";
    default:
        return "Continue";
    }
}

void trip_log_free(TripLog *log)
{
    if (log == NULL) {
        return;
    }
    free(log->lines);
    log->lines = NULL;
    log->count = 0;
    log->capacity = 0;
}

int write_trip_log(FILE *out, const TripLog *log)
{
    char minutes[32];
    char real[32];
    char expected[32];
    char diff[32];

    if (out == NULL || log == NULL) {
        return 0;
    }
    fputs("step;type;from;to;level;minutes;battery;event;penalty;action\n", out);
    for (int i = 0; i < log->count; i++) {
        const TripLogLine *l = &log->lines[i];
        format_minutes(minutes, sizeof(minutes), l->seconds, 0);
        fprintf(out, "%d;%s;%s;%s;%d;%s;%d.%d;%d;%d;%d\n", l->step, step_kind_name(l->kind), l->from,
                l->to, l->level, minutes, l->battery_tenths / 10, l->battery_tenths % 10, l->event,
                l->penalty, l->action);
    }
    format_minutes(real, sizeof(real), log->real_seconds, 0);
    format_minutes(expected, sizeof(expected), log->expected_seconds, 0);
    format_minutes(diff, sizeof(diff), (long long) log->real_seconds - log->expected_seconds, 0);
    fprintf(out, "RESULT;%s;%s;%s;%s\n", log->status == TRIP_SUCCESS ? "SUCCESS" : "ABORTED", real,
            expected, diff);
    return ferror(out) == 0;
}

static const char *abort_text(int reason)
{
    switch (reason) {
    case ABORT_IMMOBILISED:
        return "Call António: the robot is immobilised";
    case ABORT_LOW_BATTERY:
        return "Return to the robot base station: not enough battery to finish and go back";
    case ABORT_SENSOR_FAILURE:
        return "Return to the robot base station: the sensors could not be read";
    default:
        return "";
    }
}

void print_trip_result(FILE *out, const TripOrder *order, const TripLog *log)
{
    char real[32];
    char expected[32];
    char diff[32];
    int battery;

    if (out == NULL || order == NULL || log == NULL) {
        return;
    }
    if (log->status == TRIP_SUCCESS) {
        fprintf(out, "Trip of order %d with robot %s: SUCCESS\n", order->order_id, order->robot_id);
    } else {
        fprintf(out, "Trip of order %d with robot %s: ABORTED at step %d (%s)\n", order->order_id,
                order->robot_id, log->abort_step, abort_text(log->abort_reason));
    }
    format_minutes(real, sizeof(real), log->real_seconds, 0);
    format_minutes(expected, sizeof(expected), log->expected_seconds, 0);
    format_minutes(diff, sizeof(diff), (long long) log->real_seconds - log->expected_seconds, 1);
    battery = battery_tenths(log->final_charge);
    fprintf(out, "Real time %s min | expected %s min | difference %s min | battery %d.%d%%\n", real,
            expected, diff, battery / 10, battery % 10);
}

void print_trip_steps(FILE *out, const TripLog *log, char *event_table[], int n_events)
{
    char minutes[32];

    if (out == NULL || log == NULL) {
        return;
    }
    for (int i = 0; i < log->count; i++) {
        const TripLogLine *l = &log->lines[i];
        char *name = event_table != NULL ? get_event(event_table, n_events, l->event) : NULL;
        format_minutes(minutes, sizeof(minutes), l->seconds, 0);
        fprintf(out, "Step %d %-8s %s -> %s (level %d): ", l->step, step_kind_name(l->kind), l->from,
                l->to, l->level);
        if (name != NULL) {
            fprintf(out, "%s", name);
        } else {
            fprintf(out, "event %d", l->event);
        }
        fprintf(out, ", penalty %d | %s | %s min | battery %d.%d%%\n", l->penalty,
                action_name(l->action), minutes, l->battery_tenths / 10, l->battery_tenths % 10);
    }
}
