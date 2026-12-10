#ifndef TRIP_REPLAY_H
#define TRIP_REPLAY_H

#include <stdio.h>
#include "trip_sim.h"

/* USAC09 - Replay a completed delivery trip in the console, with the robot's lights - Tiago Teixeira
 *
 * Reads the log written by USAC08 (write_trip_log) into a TripLog and shows it step by step:
 * moving steps with "->", stationary steps with "[]", the event of each step and the light
 * indicators, sent as sli commands built with format_command (printed when there is no Pico). */

/* Lights of §5.2.1: the value is the sli argument bit of each light (§5.2.5.1) */
typedef enum {
    LIGHT_RB = 0x01,                /* red blinking: emitting an alert */
    LIGHT_RS = 0x02,                /* red steady: out of service */
    LIGHT_GB = 0x04,                /* green blinking: charging at the base station */
    LIGHT_GS = 0x08,                /* green steady: ready */
    LIGHT_YB = 0x10                 /* yellow blinking: moving or stopped during a trip */
} Light;

/* Reads the log into `log` (lines in a dynamic array that grows with realloc).
 * Returns 1 on success; 0 on error, with `log` empty and the message in `error`:
 * "File not found.", "Invalid line N in the log." or "The trip has no steps." */
int load_trip_log(const char *path, TripLog *log, char *error, int error_size);

/* AC1: 1 if the step moves the robot between two points (MOVE), 0 if it is stationary */
int is_moving_step(const TripLogLine *line);

/* AC1: "  1 -> MOVE      S001 -> Continente    3.2 min  86.8%" or
 *      "  2 [] SHOP      at Continente        10.0 min  86.1%" */
void format_step(const TripLogLine *line, char *out, int size);

/* AC2: "     ! Delay, penalty 10, action: Continue" (name read with get_event) */
void format_event(const TripLogLine *line, char *event_table[], int n_events, char *out, int size);

/* AC3: light during a step: RB if António is called, otherwise YB */
Light light_for_step(const TripLogLine *line);

/* AC3: light after the last step: RS if António was called (immobilised), otherwise back at the
 * station: GB if the battery is below 100%, GS if it is full */
Light light_at_end(const TripLog *log);

/* AC3: sli command byte of a light, built with format_command("sli", light) */
unsigned char light_command(Light light);

/* Short text of a light: "YB - moving or stopped during a trip" */
const char *light_name(Light light);

/* Replays the log: prints each step and its event, and a "[LIGHT] sli 0x.. (..)" line only when
 * the light changes. Waits for Enter after each step; "q" stops. Returns the number of steps
 * shown, 0 if an argument is NULL. */
int replay_trip(FILE *in, FILE *out, const TripLog *log, char *event_table[], int n_events);

/* Bugfix #479: the same replay, and each light change is also written to the Pico (the serial
 * port of pico_sensors_open, USAC08). With pico_fd -1 the commands are only shown in the console.
 * Returns the number of steps shown, 0 if an argument is NULL. */
int replay_trip_with_pico(FILE *in, FILE *out, const TripLog *log, char *event_table[],
                          int n_events, int pico_fd);

/* Menu option: asks the log path (fgets + trim_string; empty or not found is refused and asked
 * again), loads it, replays it and frees it. With FEATURE_TRIP_REPLAY 0 it only says that the
 * feature is not available. Returns 1 if a trip was replayed, 0 if the input ended. */
int replay_trip_from_console(FILE *in, FILE *out, char *event_table[], int n_events);

#endif