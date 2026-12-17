#include <ctype.h>
#include <errno.h>
#include <limits.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include "asm.h"
#include "config.h"
#include "csv_line.h"
#include "pico_sensors.h"
#include "trip_sim.h"
#include "trip_replay.h"

/* USAC09 - Replay a completed delivery trip in the console, with the robot's lights - Tiago Teixeira */

#define REPLAY_LINE_SIZE 256
#define REPLAY_FIELDS 10
#define REPLAY_HEADER "step;type;from;to;level;minutes;battery;event;penalty;action"
#define REPLAY_FIRST_CAPACITY 8
#define BATTERY_FULL_TENTHS 1000        /* 100.0% */
#define NO_PICO (-1)
#define MAX_DIGITS 7                    /* 9 999 999 tenths of a minute x 6 s still fits in an int */

/* Writes `text` in `error` if there is room for it */
static void set_error(char *error, int size, const char *text)
{
    if (error != NULL && size > 0) {
        snprintf(error, size, "%s", text);
    }
}

/* Whole number of the text, only an optional "-" and digits (no spaces, no "+");
 * 0 if the text is empty, has anything else or does not fit in an int */
static int parse_int(const char *s, int *value)
{
    char *end;
    long long v;

    if (s == NULL || s[0] == '\0' || s[0] == '+' || isspace((unsigned char) s[0])) {
        return 0;
    }
    errno = 0;
    v = strtoll(s, &end, 10);
    if (*end != '\0' || errno == ERANGE || v < INT_MIN || v > INT_MAX) {
        return 0;
    }
    *value = (int) v;
    return 1;
}

/* The first `len` characters are 1 to MAX_DIGITS digits; their value goes to `value` */
static int parse_digits(const char *s, size_t len, int *value)
{
    int v = 0;

    if (len == 0 || len > MAX_DIGITS) {
        return 0;
    }
    for (size_t i = 0; i < len; i++) {
        if (s[i] < '0' || s[i] > '9') {
            return 0;
        }
        v = v * 10 + (s[i] - '0');
    }
    *value = v;
    return 1;
}

/* "86.8" -> 868 and "10" -> 100 (tenths); only digits and at most one decimal: no sign, no spaces,
 * and a number of at most MAX_DIGITS digits, so the products by 10 and by 6 never overflow */
static int parse_tenths(const char *s, int *tenths)
{
    const char *dot;
    int whole;
    size_t len;

    if (s == NULL) {
        return 0;
    }
    dot = strchr(s, '.');
    len = dot == NULL ? strlen(s) : (size_t) (dot - s);
    if (!parse_digits(s, len, &whole)) {
        return 0;
    }
    if (dot == NULL) {
        *tenths = whole * 10;
        return 1;
    }
    if (dot[1] < '0' || dot[1] > '9' || dot[2] != '\0') {
        return 0;
    }
    *tenths = whole * 10 + (dot[1] - '0');
    return 1;
}

/* Copies a place name; 0 if it is empty or does not fit */
static int copy_text(char *dest, const char *src)
{
    size_t len = strlen(src);
    if (len == 0 || len >= TRIP_TEXT_SIZE) {
        return 0;
    }
    memcpy(dest, src, len + 1);
    return 1;
}

/* "MOVE", "SHOP", "DELIVERY" or "ELEVATOR" (the names of USAC08) */
static int kind_from_name(const char *name, StepKind *kind)
{
    const StepKind kinds[] = { STEP_MOVE, STEP_SHOP, STEP_DELIVERY, STEP_ELEVATOR };

    for (int i = 0; i < 4; i++) {
        if (strcmp(name, step_kind_name(kinds[i])) == 0) {
            *kind = kinds[i];
            return 1;
        }
    }
    return 0;
}

/* One step line: step;type;from;to;level;minutes;battery;event;penalty;action */
static int parse_step(char *f[], TripLogLine *l)
{
    int tenths;

    memset(l, 0, sizeof(*l));
    if (!parse_int(f[0], &l->step) || l->step <= 0) {
        return 0;
    }
    if (!kind_from_name(f[1], &l->kind)) {
        return 0;
    }
    if (!copy_text(l->from, f[2]) || !copy_text(l->to, f[3])) {
        return 0;
    }
    if (!parse_int(f[4], &l->level)) {
        return 0;
    }
    if (!parse_tenths(f[5], &tenths)) {
        return 0;
    }
    l->seconds = tenths * 6;                     /* 0.1 min = 6 s */
    if (!parse_tenths(f[6], &l->battery_tenths) || l->battery_tenths > BATTERY_FULL_TENTHS) {
        return 0;
    }
    if (!parse_int(f[7], &l->event) || l->event < 0) {
        return 0;
    }
    if (!parse_int(f[8], &l->penalty)) {
        return 0;
    }
    if (!parse_int(f[9], &l->action) || l->action < ACTION_CALL_ANTONIO
        || l->action > ACTION_CONTINUE) {
        return 0;
    }
    return 1;
}

/* RESULT;SUCCESS|ABORTED;real;expected;difference */
static int parse_result(char *f[], int n, TripLog *log)
{
    int real;
    int expected;

    if (n != 5) {
        return 0;
    }
    if (strcmp(f[1], "SUCCESS") == 0) {
        log->status = TRIP_SUCCESS;
    } else if (strcmp(f[1], "ABORTED") == 0) {
        log->status = TRIP_ABORTED;
    } else {
        return 0;
    }
    if (!parse_tenths(f[2], &real) || !parse_tenths(f[3], &expected)) {
        return 0;
    }
    log->real_seconds = real * 6;
    log->expected_seconds = expected * 6;
    return 1;
}

/* Adds a line at the end of the log, growing the array with realloc (§7.4.2.1) */
static int add_line(TripLog *log, const TripLogLine *l)
{
    if (log->count == log->capacity) {
        int capacity = log->capacity == 0 ? REPLAY_FIRST_CAPACITY : log->capacity * 2;
        TripLogLine *bigger = realloc(log->lines, (size_t) capacity * sizeof(*bigger));
        if (bigger == NULL) {
            return 0;
        }
        log->lines = bigger;
        log->capacity = capacity;
    }
    log->lines[log->count] = *l;
    log->count++;
    return 1;
}

int load_trip_log(const char *path, TripLog *log, char *error, int error_size)
{
    char line[REPLAY_LINE_SIZE];
    char *f[REPLAY_FIELDS];
    char text[64];
    TripLogLine step;
    FILE *file;
    int number = 0;
    int ok = 1;
    int has_result = 0;

    if (log == NULL) {
        set_error(error, error_size, "File not found.");
        return 0;
    }
    memset(log, 0, sizeof(*log));
    if (path == NULL || (file = fopen(path, "r")) == NULL) {
        set_error(error, error_size, "File not found.");
        return 0;
    }
    while (ok && fgets(line, sizeof(line), file) != NULL) {
        number++;
        csv_strip_eol(line);
        if (number == 1) {
            ok = strcmp(line, REPLAY_HEADER) == 0;
            continue;
        }
        if (line[0] == '\0') {
            continue;                            /* empty lines are ignored */
        }
        if (has_result) {
            ok = 0;                              /* nothing after the RESULT line */
            continue;
        }
        int n = csv_split(line, ';', f, REPLAY_FIELDS);
        if (n > 0 && strcmp(f[0], "RESULT") == 0) {
            ok = parse_result(f, n, log);
            has_result = 1;
        } else {
            ok = n == REPLAY_FIELDS && parse_step(f, &step) && add_line(log, &step);
        }
    }
    fclose(file);

    if (ok && log->count > 0 && !has_result) {
        ok = 0;                                  /* USAC08 always ends with RESULT */
        number++;
    }
    if (!ok) {
        trip_log_free(log);
        snprintf(text, sizeof(text), "Invalid line %d in the log.", number);
        set_error(error, error_size, text);
        return 0;
    }
    if (log->count == 0) {
        trip_log_free(log);
        set_error(error, error_size, "The trip has no steps.");
        return 0;
    }
    return 1;
}

int is_moving_step(const TripLogLine *line)
{
    return line != NULL && line->kind == STEP_MOVE;
}

void format_step(const TripLogLine *line, char *out, int size)
{
    int tenths;

    if (out == NULL || size <= 0) {
        return;
    }
    out[0] = '\0';
    if (line == NULL) {
        return;
    }
    tenths = line->seconds / 6;                  /* minutes with one decimal */
    if (is_moving_step(line)) {
        snprintf(out, size, "%3d -> %-9s %s -> %s  %d.%d min  %d.%d%%", line->step,
                 step_kind_name(line->kind), line->from, line->to, tenths / 10, tenths % 10,
                 line->battery_tenths / 10, line->battery_tenths % 10);
    } else if (line->kind == STEP_ELEVATOR) {
        snprintf(out, size, "%3d [] %-9s at %s (level %d)  %d.%d min  %d.%d%%", line->step,
                 step_kind_name(line->kind), line->to, line->level, tenths / 10, tenths % 10,
                 line->battery_tenths / 10, line->battery_tenths % 10);
    } else {
        snprintf(out, size, "%3d [] %-9s at %s  %d.%d min  %d.%d%%", line->step,
                 step_kind_name(line->kind), line->to, tenths / 10, tenths % 10,
                 line->battery_tenths / 10, line->battery_tenths % 10);
    }
}

/* Text of the actions of §5.2 (the same texts as USAC08) */
static const char *action_text(int action)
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

void format_event(const TripLogLine *line, char *event_table[], int n_events, char *out, int size)
{
    char unknown[32];
    const char *name = NULL;

    if (out == NULL || size <= 0) {
        return;
    }
    out[0] = '\0';
    if (line == NULL) {
        return;
    }
    if (event_table != NULL) {
        name = get_event(event_table, n_events, line->event);   /* Sprint 2 assembly */
    }
    if (name == NULL) {
        snprintf(unknown, sizeof(unknown), "Unknown event %d", line->event);
        name = unknown;
    }
    snprintf(out, size, "     ! %s, penalty %d, action: %s", name, line->penalty,
             action_text(line->action));
}

Light light_for_step(const TripLogLine *line)
{
    if (line != NULL && line->action == ACTION_CALL_ANTONIO) {
        return LIGHT_RB;                         /* emitting an alert */
    }
    return LIGHT_YB;                             /* moving or stopped during a trip */
}

Light light_at_end(const TripLog *log)
{
    const TripLogLine *last;

    if (log == NULL || log->lines == NULL || log->count == 0) {
        return LIGHT_GS;
    }
    last = &log->lines[log->count - 1];
    if (last->action == ACTION_CALL_ANTONIO) {
        return LIGHT_RS;                         /* immobilised: out of service */
    }
    if (last->battery_tenths < BATTERY_FULL_TENTHS) {
        return LIGHT_GB;                         /* back at the station, charging */
    }
    return LIGHT_GS;                             /* back at the station, ready */
}

unsigned char light_command(Light light)
{
    char op[] = "sli";
    return (unsigned char) format_command(op, (int) light);     /* Sprint 2 assembly */
}

const char *light_name(Light light)
{
    switch (light) {
    case LIGHT_RB:
        return "RB - emitting an alert";
    case LIGHT_RS:
        return "RS - out of service";
    case LIGHT_GB:
        return "GB - charging at the base station";
    case LIGHT_GS:
        return "GS - ready";
    case LIGHT_YB:
        return "YB - moving or stopped during a trip";
    default:
        return "unknown light";
    }
}

/* #479: sends the sli byte to the Pico (if there is one) and shows it in the console */
static void show_light(FILE *out, Light light, int pico_fd)
{
    unsigned char byte = light_command(light);

    if (pico_fd != NO_PICO && write(pico_fd, &byte, 1) != 1) {
        fprintf(out, "Pico: the light command could not be sent.\n");
    }
    fprintf(out, "[LIGHT] sli 0x%02x (%s)\n", byte, light_name(light));
}

int replay_trip(FILE *in, FILE *out, const TripLog *log, char *event_table[], int n_events)
{
    return replay_trip_with_pico(in, out, log, event_table, n_events, NO_PICO);
}

int replay_trip_with_pico(FILE *in, FILE *out, const TripLog *log, char *event_table[],
                          int n_events, int pico_fd)
{
    char text[REPLAY_LINE_SIZE];
    char key[32];
    Light current = LIGHT_GS;                    /* ready at the station before the trip */
    Light light;
    int shown = 0;

    if (in == NULL || out == NULL || log == NULL || log->lines == NULL) {
        return 0;
    }
    fprintf(out, "Replay of the trip (%d steps). Enter = next, q = stop.\n", log->count);
    for (int i = 0; i < log->count; i++) {
        const TripLogLine *line = &log->lines[i];

        light = light_for_step(line);            /* D4: a command only when the light changes */
        if (light != current) {
            show_light(out, light, pico_fd);
            current = light;
        }
        format_step(line, text, sizeof(text));
        fprintf(out, "%s\n", text);
        if (line->event != EVENT_NOTHING) {
            format_event(line, event_table, n_events, text, sizeof(text));
            fprintf(out, "%s\n", text);
        }
        shown++;

        if (fgets(key, sizeof(key), in) == NULL || key[0] == 'q') {   /* D6 */
            fprintf(out, "Replay stopped.\n");
            return shown;
        }
        if (strchr(key, '\n') == NULL) {         /* long line: it is ONE key, not several */
            int c;

            while ((c = fgetc(in)) != EOF && c != '\n') {
            }
        }
    }
    light = light_at_end(log);
    if (light != current) {
        show_light(out, light, pico_fd);
    }
    fprintf(out, "End of the replay.\n");
    return shown;
}

int replay_trip_from_console(FILE *in, FILE *out, char *event_table[], int n_events)
{
    char path[REPLAY_LINE_SIZE];
    char error[128];
    TripLog log;
    PicoSensors pico;
    int pico_fd = NO_PICO;

    if (in == NULL || out == NULL) {
        return 0;
    }
    if (!FEATURE_TRIP_REPLAY) {                  /* D7 */
        fprintf(out, "This feature is not available yet.\n");
        return 0;
    }
    for (;;) {                                   /* D5: wrong input is refused and asked again */
        fprintf(out, "Log file of the trip: ");
        if (fgets(path, sizeof(path), in) == NULL) {
            return 0;
        }
        csv_strip_eol(path);
        trim_string(path);
        if (path[0] == '\0') {
            fprintf(out, "The path is required.\n");
            continue;
        }
        if (!load_trip_log(path, &log, error, sizeof(error))) {
            fprintf(out, "%s\n", error);
            continue;
        }
        break;
    }
    if (pico_sensors_open(&pico, PICO_DEFAULT_DEVICE, PICO_MIN_INTERVAL_MS)) {   /* #479 */
        pico_fd = pico.fd;
    } else {
        fprintf(out, "Pico not connected: the lights are shown in the console.\n");
    }
    replay_trip_with_pico(in, out, &log, event_table, n_events, pico_fd);
    if (pico_fd != NO_PICO) {
        pico_sensors_close(&pico);
    }
    trip_log_free(&log);
    return 1;
}