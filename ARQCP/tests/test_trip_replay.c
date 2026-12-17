#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/socket.h>
#include <unistd.h>
#include "asm.h"
#include "unity.h"
#include "../src/trip_sim.h"
#include "../src/trip_replay.h"

/* USAC09 - unit tests of the trip replay - Tiago Teixeira */

#define TEST_FILE "test_trip_replay_tmp.log"
#define HEADER "step;type;from;to;level;minutes;battery;event;penalty;action\n"
#define STEP1 "1;MOVE;S001;Continente;0;3.2;86.8;0;0;3\n"
#define STEP2 "2;SHOP;Continente;Continente;0;10.0;86.1;2;10;3\n"
#define STEP3 "3;MOVE;Continente;Spot 7;0;4.5;85.2;0;0;3\n"
#define STEP4 "4;DELIVERY;Spot 7;Spot 7;0;2.0;85.0;0;0;3\n"
#define RESULT_OK "RESULT;SUCCESS;19.7;9.7;10.0\n"
#define SAMPLE HEADER STEP1 STEP2 STEP3 STEP4 RESULT_OK
#define ABORTED HEADER STEP1 "2;MOVE;Continente;Spot 7;0;4.5;85.9;1;-1;1\n" "RESULT;ABORTED;7.7;7.7;0.0\n"

/* event table of USAC01 used only by these tests (same indexes as step_events.h) */
static char *test_events[TABLE_SIZE] = {
    "Nothing", "Crash", "Delay", "Flat tire", "Hardware failure",
    "Out-of-service elevator", "Obstacle", "Order not ready",
    "Customer not at the spot", "Elevator full"
};
#define TEST_EVENTS_COUNT 10

static void write_file(const char *content)
{
    FILE *f = fopen(TEST_FILE, "wb");
    TEST_ASSERT_NOT_NULL(f);
    fputs(content, f);
    fclose(f);
}

static void read_all(FILE *f, char *out, size_t size)
{
    rewind(f);
    size_t n = fread(out, 1, size - 1, f);
    out[n] = '\0';
}

static int count_of(const char *text, const char *part)
{
    int n = 0;
    const char *p = text;
    while ((p = strstr(p, part)) != NULL) {
        n++;
        p += strlen(part);
    }
    return n;
}

/* A log line without reading a file */
static TripLogLine make_line(StepKind kind, const char *from, const char *to, int battery_tenths,
                             int event, int penalty, int action)
{
    TripLogLine l;
    memset(&l, 0, sizeof(l));
    l.step = 1;
    l.kind = kind;
    strncpy(l.from, from, sizeof(l.from) - 1);
    strncpy(l.to, to, sizeof(l.to) - 1);
    l.seconds = 192;                 /* 3.2 min */
    l.battery_tenths = battery_tenths;
    l.event = event;
    l.penalty = penalty;
    l.action = action;
    return l;
}

/* Loads the file and replays it with the given keys; returns what was printed in `text` */
static int replay_file(const char *content, const char *keys, char *text, size_t size)
{
    TripLog log;
    char error[128];
    FILE *in = tmpfile();
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(in);
    TEST_ASSERT_NOT_NULL(out);
    write_file(content);
    TEST_ASSERT_EQUAL_INT(1, load_trip_log(TEST_FILE, &log, error, sizeof(error)));
    fputs(keys, in);
    rewind(in);

    int shown = replay_trip(in, out, &log, test_events, TEST_EVENTS_COUNT);

    read_all(out, text, size);
    fclose(in);
    fclose(out);
    trip_log_free(&log);
    remove(TEST_FILE);
    return shown;
}

/* AC3 - each light gives the sli byte of format_command (0x80 | bit of the light) */
void test_trip_replay_light_command_each_light(void)
{
    TEST_ASSERT_EQUAL_HEX8(0x81, light_command(LIGHT_RB));
    TEST_ASSERT_EQUAL_HEX8(0x82, light_command(LIGHT_RS));
    TEST_ASSERT_EQUAL_HEX8(0x84, light_command(LIGHT_GB));
    TEST_ASSERT_EQUAL_HEX8(0x88, light_command(LIGHT_GS));
    TEST_ASSERT_EQUAL_HEX8(0x90, light_command(LIGHT_YB));
}

/* AC1 - only MOVE is a moving step */
void test_trip_replay_is_moving_step(void)
{
    TripLogLine move = make_line(STEP_MOVE, "S001", "Continente", 868, 0, 0, ACTION_CONTINUE);
    TripLogLine shop = make_line(STEP_SHOP, "Continente", "Continente", 861, 0, 0, ACTION_CONTINUE);
    TripLogLine delivery = make_line(STEP_DELIVERY, "Spot 7", "Spot 7", 850, 0, 0, ACTION_CONTINUE);
    TripLogLine elevator = make_line(STEP_ELEVATOR, "Elevator 2", "Elevator 2", 849, 0, 0,
                                     ACTION_CONTINUE);

    TEST_ASSERT_TRUE(is_moving_step(&move));
    TEST_ASSERT_FALSE(is_moving_step(&shop));
    TEST_ASSERT_FALSE(is_moving_step(&delivery));
    TEST_ASSERT_FALSE(is_moving_step(&elevator));
}

/* AC1 - a moving step: "->" from one place to the other */
void test_trip_replay_format_step_moving(void)
{
    char out[160];
    TripLogLine move = make_line(STEP_MOVE, "S001", "Continente", 868, 0, 0, ACTION_CONTINUE);

    format_step(&move, out, sizeof(out));

    TEST_ASSERT_NOT_NULL(strstr(out, "-> MOVE"));
    TEST_ASSERT_NOT_NULL(strstr(out, "S001 -> Continente"));
    TEST_ASSERT_NOT_NULL(strstr(out, "3.2 min"));
    TEST_ASSERT_NOT_NULL(strstr(out, "86.8%"));
    TEST_ASSERT_NULL(strstr(out, "[]"));
}

/* AC1 - a stationary step: "[]" and the place */
void test_trip_replay_format_step_stationary(void)
{
    char out[160];
    TripLogLine shop = make_line(STEP_SHOP, "Continente", "Continente", 861, 0, 0, ACTION_CONTINUE);
    TripLogLine elevator = make_line(STEP_ELEVATOR, "Elevator 2", "Elevator 2", 849, 0, 0,
                                     ACTION_CONTINUE);
    elevator.level = 1;

    format_step(&shop, out, sizeof(out));
    TEST_ASSERT_NOT_NULL(strstr(out, "[] SHOP"));
    TEST_ASSERT_NOT_NULL(strstr(out, "at Continente"));
    TEST_ASSERT_NULL(strstr(out, "->"));

    format_step(&elevator, out, sizeof(out));
    TEST_ASSERT_NOT_NULL(strstr(out, "[] ELEVATOR"));
    TEST_ASSERT_NOT_NULL(strstr(out, "(level 1)"));
}

/* AC2 - name (get_event), penalty and action */
void test_trip_replay_format_event_name_penalty_action(void)
{
    char out[160];
    TripLogLine shop = make_line(STEP_SHOP, "Continente", "Continente", 861, EVENT_DELAY, 10,
                                 ACTION_CONTINUE);

    format_event(&shop, test_events, TEST_EVENTS_COUNT, out, sizeof(out));

    TEST_ASSERT_NOT_NULL(strstr(out, "Delay, penalty 10, action: Continue"));
}

/* AC2 - the three actions of §5.2 */
void test_trip_replay_format_event_each_action(void)
{
    char out[160];
    TripLogLine l = make_line(STEP_MOVE, "S001", "Continente", 800, EVENT_CRASH, -1,
                              ACTION_CALL_ANTONIO);

    format_event(&l, test_events, TEST_EVENTS_COUNT, out, sizeof(out));
    TEST_ASSERT_NOT_NULL(strstr(out, "action: Call António"));

    l.action = ACTION_RETURN_TO_STATION;
    format_event(&l, test_events, TEST_EVENTS_COUNT, out, sizeof(out));
    TEST_ASSERT_NOT_NULL(strstr(out, "action: Return to the robot base station"));
}

/* Edge case - an index outside the event table */
void test_trip_replay_format_event_unknown_index(void)
{
    char out[160];
    TripLogLine l = make_line(STEP_MOVE, "S001", "Continente", 800, 42, 0, ACTION_CONTINUE);

    format_event(&l, test_events, TEST_EVENTS_COUNT, out, sizeof(out));

    TEST_ASSERT_NOT_NULL(strstr(out, "Unknown event 42"));
}

/* AC3, A3 - light during the trip: RB when António is called, otherwise YB */
void test_trip_replay_light_for_step_rules(void)
{
    TripLogLine move = make_line(STEP_MOVE, "S001", "Continente", 868, 0, 0, ACTION_CONTINUE);
    TripLogLine delay = make_line(STEP_SHOP, "Continente", "Continente", 861, EVENT_DELAY, 10,
                                  ACTION_CONTINUE);
    TripLogLine crash = make_line(STEP_MOVE, "S001", "Continente", 800, EVENT_CRASH, -1,
                                  ACTION_CALL_ANTONIO);

    TEST_ASSERT_EQUAL_INT(LIGHT_YB, light_for_step(&move));
    TEST_ASSERT_EQUAL_INT(LIGHT_YB, light_for_step(&delay));
    TEST_ASSERT_EQUAL_INT(LIGHT_RB, light_for_step(&crash));
}

/* AC3, A3 - light at the end: RS if António was called, GB charging, GS full */
void test_trip_replay_light_at_end_rules(void)
{
    TripLogLine lines[1];
    TripLog log;
    memset(&log, 0, sizeof(log));
    log.lines = lines;
    log.count = 1;

    lines[0] = make_line(STEP_DELIVERY, "Spot 7", "Spot 7", 850, 0, 0, ACTION_CONTINUE);
    log.status = TRIP_SUCCESS;
    TEST_ASSERT_EQUAL_INT(LIGHT_GB, light_at_end(&log));

    lines[0].battery_tenths = 1000;
    TEST_ASSERT_EQUAL_INT(LIGHT_GS, light_at_end(&log));

    lines[0] = make_line(STEP_MOVE, "S001", "Continente", 700, EVENT_FLAT_TIRE, 20,
                         ACTION_RETURN_TO_STATION);
    log.status = TRIP_ABORTED;
    TEST_ASSERT_EQUAL_INT(LIGHT_GB, light_at_end(&log));

    lines[0] = make_line(STEP_MOVE, "S001", "Continente", 800, EVENT_CRASH, -1,
                         ACTION_CALL_ANTONIO);
    TEST_ASSERT_EQUAL_INT(LIGHT_RS, light_at_end(&log));
}

/* D1 - a valid log (format of USAC08) is read into a dynamic array */
void test_trip_replay_load_valid_log(void)
{
    TripLog log;
    char error[128];
    write_file(SAMPLE);

    TEST_ASSERT_EQUAL_INT(1, load_trip_log(TEST_FILE, &log, error, sizeof(error)));

    TEST_ASSERT_EQUAL_INT(4, log.count);
    TEST_ASSERT_EQUAL_INT(TRIP_SUCCESS, log.status);
    TEST_ASSERT_EQUAL_INT(2, log.lines[1].step);
    TEST_ASSERT_EQUAL_INT(STEP_SHOP, log.lines[1].kind);
    TEST_ASSERT_EQUAL_STRING("Continente", log.lines[1].from);
    TEST_ASSERT_EQUAL_INT(600, log.lines[1].seconds);          /* 10.0 min */
    TEST_ASSERT_EQUAL_INT(861, log.lines[1].battery_tenths);   /* 86.1% */
    TEST_ASSERT_EQUAL_INT(EVENT_DELAY, log.lines[1].event);
    TEST_ASSERT_EQUAL_INT(10, log.lines[1].penalty);
    TEST_ASSERT_EQUAL_INT(ACTION_CONTINUE, log.lines[1].action);
    TEST_ASSERT_EQUAL_INT(STEP_DELIVERY, log.lines[3].kind);
    trip_log_free(&log);
    remove(TEST_FILE);
}

/* Contract with USAC08 - what write_trip_log writes, load_trip_log reads back */
void test_trip_replay_reads_what_usac08_writes(void)
{
    TripLogLine lines[2];
    TripLog written;
    TripLog read;
    char error[128];
    memset(&written, 0, sizeof(written));
    lines[0] = make_line(STEP_MOVE, "S001", "Continente", 868, 0, 0, ACTION_CONTINUE);
    lines[1] = make_line(STEP_SHOP, "Continente", "Continente", 861, EVENT_DELAY, 10,
                         ACTION_CONTINUE);
    lines[1].step = 2;
    written.lines = lines;
    written.count = 2;
    written.status = TRIP_SUCCESS;
    FILE *f = fopen(TEST_FILE, "wb");
    TEST_ASSERT_NOT_NULL(f);
    TEST_ASSERT_EQUAL_INT(1, write_trip_log(f, &written));
    fclose(f);

    TEST_ASSERT_EQUAL_INT(1, load_trip_log(TEST_FILE, &read, error, sizeof(error)));

    TEST_ASSERT_EQUAL_INT(2, read.count);
    TEST_ASSERT_EQUAL_INT(192, read.lines[0].seconds);
    TEST_ASSERT_EQUAL_INT(861, read.lines[1].battery_tenths);
    TEST_ASSERT_EQUAL_INT(EVENT_DELAY, read.lines[1].event);
    trip_log_free(&read);
    remove(TEST_FILE);
}

/* D1 - many steps grow the array with realloc */
void test_trip_replay_load_many_steps_grow_the_array(void)
{
    char line[96];
    char error[128];
    TripLog log;
    FILE *f = fopen(TEST_FILE, "wb");
    TEST_ASSERT_NOT_NULL(f);
    fputs(HEADER, f);
    for (int i = 1; i <= 50; i++) {
        snprintf(line, sizeof(line), "%d;MOVE;A;B;0;1.0;90.0;0;0;3\n", i);
        fputs(line, f);
    }
    fputs("RESULT;SUCCESS;50.0;50.0;0.0\n", f);
    fclose(f);

    TEST_ASSERT_EQUAL_INT(1, load_trip_log(TEST_FILE, &log, error, sizeof(error)));
    TEST_ASSERT_EQUAL_INT(50, log.count);
    TEST_ASSERT_EQUAL_INT(50, log.lines[49].step);
    trip_log_free(&log);
    remove(TEST_FILE);
}

/* Edge case - a wrong line rejects the whole log, nothing is kept and the line is named */
void test_trip_replay_load_invalid_line_is_rejected(void)
{
    TripLog log;
    char error[128];

    write_file(HEADER STEP1 "2;SHOP;Continente;Continente;0;10.0\n" RESULT_OK);
    TEST_ASSERT_EQUAL_INT(0, load_trip_log(TEST_FILE, &log, error, sizeof(error)));
    TEST_ASSERT_NULL(log.lines);
    TEST_ASSERT_EQUAL_STRING("Invalid line 3 in the log.", error);

    write_file(HEADER "1;FLY;S001;Continente;0;3.2;86.8;0;0;3\n" RESULT_OK);
    TEST_ASSERT_EQUAL_INT(0, load_trip_log(TEST_FILE, &log, error, sizeof(error)));
    TEST_ASSERT_NULL(log.lines);

    write_file(HEADER "1;MOVE;S001;Continente;0;3.2;86.8;0;0;7\n" RESULT_OK);
    TEST_ASSERT_EQUAL_INT(0, load_trip_log(TEST_FILE, &log, error, sizeof(error)));

    write_file("wrong header\n" STEP1 RESULT_OK);
    TEST_ASSERT_EQUAL_INT(0, load_trip_log(TEST_FILE, &log, error, sizeof(error)));
    remove(TEST_FILE);
}

/* Robustness - numbers that do not fit, signs and spaces before a number refuse the whole log
 * (a minutes or battery value of at most 7 digits is accepted: 9999999.9 is the largest) */
void test_trip_replay_load_refuses_numbers_out_of_range(void)
{
    TripLog log;
    char error[128];

    write_file(HEADER "1;MOVE;S001;Continente;0;99999999;86.8;0;0;3\n" RESULT_OK);    /* 8 digits */
    TEST_ASSERT_EQUAL_INT(0, load_trip_log(TEST_FILE, &log, error, sizeof(error)));
    TEST_ASSERT_NULL(log.lines);
    TEST_ASSERT_EQUAL_STRING("Invalid line 2 in the log.", error);

    write_file(HEADER "1;MOVE;S001;Continente;0;3.2;99999999.0;0;0;3\n" RESULT_OK);
    TEST_ASSERT_EQUAL_INT(0, load_trip_log(TEST_FILE, &log, error, sizeof(error)));

    write_file(HEADER "1;MOVE;S001;Continente;0; -5.0;86.8;0;0;3\n" RESULT_OK);        /* space and - */
    TEST_ASSERT_EQUAL_INT(0, load_trip_log(TEST_FILE, &log, error, sizeof(error)));

    write_file(HEADER "1;MOVE;S001;Continente;0;3.2;-5.0;0;0;3\n" RESULT_OK);          /* negative */
    TEST_ASSERT_EQUAL_INT(0, load_trip_log(TEST_FILE, &log, error, sizeof(error)));

    write_file(HEADER "1;MOVE;S001;Continente;0;+3.2;86.8;0;0;3\n" RESULT_OK);         /* + sign */
    TEST_ASSERT_EQUAL_INT(0, load_trip_log(TEST_FILE, &log, error, sizeof(error)));

    write_file(HEADER "1;MOVE;S001;Continente;0;3.2;86.8;99999999999;0;3\n" RESULT_OK); /* > int */
    TEST_ASSERT_EQUAL_INT(0, load_trip_log(TEST_FILE, &log, error, sizeof(error)));

    write_file(HEADER "99999999999;MOVE;S001;Continente;0;3.2;86.8;0;0;3\n" RESULT_OK);
    TEST_ASSERT_EQUAL_INT(0, load_trip_log(TEST_FILE, &log, error, sizeof(error)));

    write_file(HEADER "1;MOVE;S001;Continente;0;9999999.9;86.8;0;0;3\n" "RESULT;SUCCESS;9999999.9;1.0;0.0\n");
    TEST_ASSERT_EQUAL_INT(1, load_trip_log(TEST_FILE, &log, error, sizeof(error)));
    TEST_ASSERT_EQUAL_INT(599999994, log.lines[0].seconds);       /* 99999999 tenths x 6 s fits */
    trip_log_free(&log);
    remove(TEST_FILE);
}

/* Edge case - missing file; a log without steps */
void test_trip_replay_load_missing_or_empty_log(void)
{
    TripLog log;
    char error[128];
    remove(TEST_FILE);

    TEST_ASSERT_EQUAL_INT(0, load_trip_log(TEST_FILE, &log, error, sizeof(error)));
    TEST_ASSERT_EQUAL_STRING("File not found.", error);

    write_file(HEADER RESULT_OK);
    TEST_ASSERT_EQUAL_INT(0, load_trip_log(TEST_FILE, &log, error, sizeof(error)));
    TEST_ASSERT_EQUAL_STRING("The trip has no steps.", error);
    TEST_ASSERT_NULL(log.lines);
    remove(TEST_FILE);
}

/* AC1, AC2, AC3 - the whole replay, one Enter per step */
void test_trip_replay_replay_shows_steps_events_and_lights(void)
{
    char text[2048];

    TEST_ASSERT_EQUAL_INT(4, replay_file(SAMPLE, "\n\n\n\n", text, sizeof(text)));

    TEST_ASSERT_EQUAL_INT(1, count_of(text, "sli 0x90"));          /* YB once, not per step */
    TEST_ASSERT_EQUAL_INT(1, count_of(text, "sli 0x84"));          /* GB at the end */
    TEST_ASSERT_TRUE(strstr(text, "sli 0x90") < strstr(text, "sli 0x84"));
    TEST_ASSERT_EQUAL_INT(2, count_of(text, "-> MOVE"));
    TEST_ASSERT_NOT_NULL(strstr(text, "[] SHOP"));
    TEST_ASSERT_NOT_NULL(strstr(text, "[] DELIVERY"));
    TEST_ASSERT_NOT_NULL(strstr(text, "Delay, penalty 10, action: Continue"));
    TEST_ASSERT_NOT_NULL(strstr(text, "End of the replay."));
}

/* AC3 - aborted trip: YB, RB when António is called, RS at the end */
void test_trip_replay_aborted_trip_lights(void)
{
    char text[2048];

    TEST_ASSERT_EQUAL_INT(2, replay_file(ABORTED, "\n\n", text, sizeof(text)));

    const char *yb = strstr(text, "sli 0x90");
    const char *rb = strstr(text, "sli 0x81");
    const char *rs = strstr(text, "sli 0x82");
    TEST_ASSERT_NOT_NULL(yb);
    TEST_ASSERT_NOT_NULL(rb);
    TEST_ASSERT_NOT_NULL(rs);
    TEST_ASSERT_TRUE(yb < rb && rb < rs);
    TEST_ASSERT_NOT_NULL(strstr(text, "Crash, penalty -1, action: Call António"));
}

/* D6 - q stops the replay */
void test_trip_replay_q_stops_the_replay(void)
{
    char text[2048];

    TEST_ASSERT_EQUAL_INT(1, replay_file(SAMPLE, "q\n", text, sizeof(text)));

    TEST_ASSERT_NULL(strstr(text, "[] SHOP"));
    TEST_ASSERT_NOT_NULL(strstr(text, "Replay stopped."));
}

/* D5 - the console trims the path (trim_string), refuses wrong input and asks again */
void test_trip_replay_console_refuses_wrong_input_and_asks_again(void)
{
    char text[4096];
    FILE *in = tmpfile();
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(in);
    TEST_ASSERT_NOT_NULL(out);
    write_file(SAMPLE);
    fputs("\n", in);                                   /* empty: refused */
    fputs("missing_file.log\n", in);                   /* not found: refused */
    fputs("   " TEST_FILE "   \n", in);                /* spaces: trimmed and accepted */
    fputs("\n\n\n\n", in);
    rewind(in);

    TEST_ASSERT_EQUAL_INT(1, replay_trip_from_console(in, out, test_events, TEST_EVENTS_COUNT));

    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL(strstr(text, "The path is required."));
    TEST_ASSERT_NOT_NULL(strstr(text, "File not found."));
    TEST_ASSERT_NOT_NULL(strstr(text, "End of the replay."));
    fclose(in);
    fclose(out);
    remove(TEST_FILE);
}

/* The console returns 0 when the input ends; null arguments do not crash */
void test_trip_replay_end_of_input_and_null_arguments(void)
{
    char error[128];
    TripLog log;
    FILE *in = tmpfile();
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(in);
    TEST_ASSERT_NOT_NULL(out);

    TEST_ASSERT_EQUAL_INT(0, replay_trip_from_console(in, out, test_events, TEST_EVENTS_COUNT));
    TEST_ASSERT_EQUAL_INT(0, load_trip_log(NULL, &log, error, sizeof(error)));
    TEST_ASSERT_EQUAL_INT(0, replay_trip(in, out, NULL, test_events, TEST_EVENTS_COUNT));
    fclose(in);
    fclose(out);
}

/* Bugfix - with the Pico connected, each light change is sent as the sli byte (aborted trip) */
void test_trip_replay_sends_the_light_bytes_to_the_pico(void)
{
    int sv[2];
    unsigned char got[8];
    char text[2048];
    char error[128];
    TripLog log;
    FILE *in = tmpfile();
    FILE *out = tmpfile();
    TEST_ASSERT_NOT_NULL(in);
    TEST_ASSERT_NOT_NULL(out);
    TEST_ASSERT_EQUAL_INT(0, socketpair(AF_UNIX, SOCK_STREAM, 0, sv));   /* sv[1] plays the Pico */
    write_file(ABORTED);
    TEST_ASSERT_EQUAL_INT(1, load_trip_log(TEST_FILE, &log, error, sizeof(error)));
    fputs("\n\n", in);
    rewind(in);

    TEST_ASSERT_EQUAL_INT(2, replay_trip_with_pico(in, out, &log, test_events, TEST_EVENTS_COUNT,
                                                   sv[0]));

    TEST_ASSERT_EQUAL_INT(3, (int) read(sv[1], got, sizeof(got)));
    TEST_ASSERT_EQUAL_HEX8(0x90, got[0]);                                 /* YB */
    TEST_ASSERT_EQUAL_HEX8(0x81, got[1]);                                 /* RB */
    TEST_ASSERT_EQUAL_HEX8(0x82, got[2]);                                 /* RS */
    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL(strstr(text, "[LIGHT] sli 0x90"));               /* also shown */
    close(sv[0]);
    close(sv[1]);
    fclose(in);
    fclose(out);
    trip_log_free(&log);
    remove(TEST_FILE);
}

/* A very long line typed at "Enter = next" is one key, not several: the next line is a normal 'q' */
void test_trip_replay_long_key_line_counts_as_one_key(void)
{
    char text[4096];
    char keys[512];

    memset(keys, 'x', 200);
    strcpy(keys + 200, "\nq\n");

    TEST_ASSERT_EQUAL_INT(2, replay_file(SAMPLE, keys, text, sizeof(text)));
    TEST_ASSERT_NOT_NULL(strstr(text, "Replay stopped."));
}
