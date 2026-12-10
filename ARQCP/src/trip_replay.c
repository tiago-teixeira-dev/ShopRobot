#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "asm.h"
#include "config.h"
#include "trip_sim.h"
#include "trip_replay.h"

/* USAC09 - Replay a completed delivery trip in the console, with the robot's lights - Tiago Teixeira */

/* Writes `text` in `error` if there is room for it */
static void set_error(char *error, int size, const char *text)
{
    if (error != NULL && size > 0) {
        snprintf(error, size, "%s", text);
    }
}

int load_trip_log(const char *path, TripLog *log, char *error, int error_size)
{
    if (log != NULL) {
        memset(log, 0, sizeof(*log));
    }
    (void) path;
    /* TODO #454: open the file ("File not found."), check the header, read each step line with
     * csv_split into a TripLogLine (array grown with realloc), read the RESULT line into status;
     * any wrong line -> trip_log_free and "Invalid line N in the log."; no steps ->
     * "The trip has no steps." */
    set_error(error, error_size, "Not implemented.");
    return 0;
}

int is_moving_step(const TripLogLine *line)
{
    (void) line;
    /* TODO #454: MOVE is moving; SHOP, DELIVERY and ELEVATOR are stationary */
    return 0;
}

void format_step(const TripLogLine *line, char *out, int size)
{
    (void) line;
    /* TODO #454: "->" with from -> to for moving steps, "[]" with "at <place>" for the others */
    if (out != NULL && size > 0) {
        out[0] = '\0';
    }
}

void format_event(const TripLogLine *line, char *event_table[], int n_events, char *out, int size)
{
    (void) line;
    (void) event_table;
    (void) n_events;
    /* TODO #455: name with get_event (or "Unknown event N"), penalty and action */
    if (out != NULL && size > 0) {
        out[0] = '\0';
    }
}

Light light_for_step(const TripLogLine *line)
{
    (void) line;
    /* TODO #455: RB if the action is Call António, otherwise YB */
    return LIGHT_GS;
}

Light light_at_end(const TripLog *log)
{
    (void) log;
    /* TODO #455: RS if the last action is Call António; otherwise GB below 100%, GS at 100% */
    return LIGHT_YB;
}

unsigned char light_command(Light light)
{
    (void) light;
    /* TODO #455: return (unsigned char) format_command("sli", (int) light); */
    return 0;
}

const char *light_name(Light light)
{
    (void) light;
    /* TODO #455: short text of each light */
    return "";
}

int replay_trip(FILE *in, FILE *out, const TripLog *log, char *event_table[], int n_events)
{
    (void) in;
    (void) out;
    (void) log;
    (void) event_table;
    (void) n_events;
    /* TODO #454/#455: for each step: light (print only when it changes), format_step,
     * format_event if event != 0, wait for Enter ("q" stops: "Replay stopped.");
     * then the light at the end and "End of the replay." */
    return 0;
}

int replay_trip_from_console(FILE *in, FILE *out, char *event_table[], int n_events)
{
    (void) in;
    (void) out;
    (void) event_table;
    (void) n_events;
    /* TODO #454: FEATURE_TRIP_REPLAY; ask the path (fgets + trim_string), refuse empty
     * ("The path is required.") and errors of load_trip_log, replay, trip_log_free */
    return 0;
}