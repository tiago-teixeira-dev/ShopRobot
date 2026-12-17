#define _GNU_SOURCE
#include <fcntl.h>
#include <signal.h>
#include <stdlib.h>
#include <string.h>
#include <termios.h>
#include <time.h>
#include <unistd.h>
#include <sys/socket.h>
#include <sys/wait.h>
#include "asm.h"
#include "unity.h"
#include "../src/trip_sim.h"
#include "../src/pico_sensors.h"

/* USAC08 AC8 - unit tests of the sensor source of the Pico - João Teixeira
 * The Pico is replaced by the other end of a socketpair: the test reads the command byte that was
 * sent and writes the reply that the firmware would send (doc/PICO §2). */

static int pair[2];

static void open_pair(PicoSensors *pico)
{
    TEST_ASSERT_EQUAL_INT(0, socketpair(AF_UNIX, SOCK_STREAM, 0, pair));
    pico_sensors_from_fd(pico, pair[0], 0);
    pico->reply_timeout_ms = 200;
}

static void close_pair(PicoSensors *pico)
{
    pico_sensors_close(pico);       /* does not close a descriptor it did not open */
    close(pair[0]);
    close(pair[1]);
}

static void pico_replies(const char *text)
{
    TEST_ASSERT_EQUAL_INT((int) strlen(text), (int) write(pair[1], text, strlen(text)));
}

/* Given the Pico, when a reading is taken, then the gth byte 0x40 is sent and the JSON line is read */
void test_pico_source_sends_gth_and_reads_the_json_line(void)
{
    PicoSensors pico;
    char line[64];
    unsigned char command = 0;

    open_pair(&pico);
    pico_replies("{\"hum\":55, \"temp\":22}\r\n");

    TEST_ASSERT_EQUAL_INT(1, pico_read_line(&pico, line, sizeof(line)));
    TEST_ASSERT_EQUAL_STRING("{\"hum\":55, \"temp\":22}", line);
    TEST_ASSERT_EQUAL_INT(1, (int) read(pair[1], &command, 1));
    TEST_ASSERT_EQUAL_HEX8(0x40, command);

    close_pair(&pico);
}

/* Given a Pico that does not reply, then the reading fails after the timeout */
void test_pico_source_without_reply_returns_0(void)
{
    PicoSensors pico;
    char line[64];

    open_pair(&pico);
    TEST_ASSERT_EQUAL_INT(0, pico_read_line(&pico, line, sizeof(line)));
    TEST_ASSERT_EQUAL_INT(0, pico_read_line(NULL, line, sizeof(line)));
    close_pair(&pico);
}

/* Given the error reply of the firmware, then the line is read but extract_data refuses it */
void test_pico_source_error_reply_fails_extract_data(void)
{
    PicoSensors pico;
    char line[64];
    int temp = 1;
    int hum = 1;

    open_pair(&pico);
    pico_replies("{\"error\":1}\n");
    TEST_ASSERT_EQUAL_INT(1, pico_read_line(&pico, line, sizeof(line)));
    TEST_ASSERT_EQUAL_INT(0, extract_data(line, &temp, &hum));
    close_pair(&pico);
}

/* Given the Pico as the source of a refrigerated robot, then five gth commands give the medians */
void test_pico_source_gives_five_readings_to_read_step_factor(void)
{
    PicoSensors pico;
    SensorSource sensors;
    SimConfig cfg;
    unsigned char commands[8];
    int temp = 0;
    int hum = 0;

    sim_default_config(&cfg);
    open_pair(&pico);
    pico_sensor_source(&sensors, &pico);
    for (int i = 0; i < 5; i++) {
        pico_replies("{\"hum\":90, \"temp\":10}\n");
    }

    TEST_ASSERT_EQUAL_INT(120, read_step_factor(1, &sensors, &cfg, &temp, &hum));
    TEST_ASSERT_EQUAL_INT(10, temp);
    TEST_ASSERT_EQUAL_INT(90, hum);
    TEST_ASSERT_EQUAL_INT(5, (int) read(pair[1], commands, sizeof(commands)));
    for (int i = 0; i < 5; i++) {
        TEST_ASSERT_EQUAL_HEX8(0x40, commands[i]);
    }

    close_pair(&pico);
}

/* Given a device that does not exist, then pico_sensors_open fails */
void test_pico_open_missing_device_returns_0(void)
{
    PicoSensors pico;
    TEST_ASSERT_EQUAL_INT(0, pico_sensors_open(&pico, "/dev/no_such_pico_device", 0));
    TEST_ASSERT_EQUAL_INT(0, pico_sensors_open(NULL, PICO_DEFAULT_DEVICE, 0));
    pico_sensors_close(NULL);
}

/* Robustness - a device that keeps sending bytes without a line break cannot block the reading:
 * the whole line has reply_timeout_ms (200 ms here), not each byte */
void test_pico_source_endless_bytes_without_line_break_returns_0(void)
{
    PicoSensors pico;
    char line[64];
    struct timespec t0;
    struct timespec t1;
    pid_t child;

    open_pair(&pico);
    child = fork();
    TEST_ASSERT_TRUE(child >= 0);
    if (child == 0) {                       /* plays a Pico that never ends the line (for 1.5 s) */
        for (int i = 0; i < 75; i++) {
            if (write(pair[1], "A", 1) != 1) {
                break;
            }
            usleep(20000);
        }
        _exit(0);
    }

    clock_gettime(CLOCK_MONOTONIC, &t0);
    TEST_ASSERT_EQUAL_INT(0, pico_read_line(&pico, line, sizeof(line)));
    clock_gettime(CLOCK_MONOTONIC, &t1);
    long long ms = (long long) (t1.tv_sec - t0.tv_sec) * 1000 + (t1.tv_nsec - t0.tv_nsec) / 1000000;
    TEST_ASSERT_TRUE(ms < 800);             /* it gave up after about 200 ms, not after 1.5 s */
    TEST_ASSERT_EQUAL_STRING("", line);

    kill(child, SIGKILL);
    waitpid(child, NULL, 0);
    close_pair(&pico);
}

/* Robustness - only a serial port is accepted: a file or /dev/null is not a terminal */
void test_pico_open_refuses_a_device_that_is_not_a_terminal(void)
{
    PicoSensors pico;

    TEST_ASSERT_EQUAL_INT(0, pico_sensors_open(&pico, "/dev/null", 0));
    TEST_ASSERT_EQUAL_INT(0, pico_sensors_open(&pico, "/", 0));
}

/* Robustness - the port is raw while it is open and gets its old settings back when it is closed
 * (the master side of a pseudo-terminal plays the Pico, so there is no real device) */
void test_pico_close_puts_the_port_settings_back(void)
{
    PicoSensors pico;
    struct termios before;
    struct termios open_now;
    struct termios after;
    int master = posix_openpt(O_RDWR | O_NOCTTY);
    int slave;
    char *name;

    TEST_ASSERT_TRUE(master >= 0);
    TEST_ASSERT_EQUAL_INT(0, grantpt(master));
    TEST_ASSERT_EQUAL_INT(0, unlockpt(master));
    name = ptsname(master);
    TEST_ASSERT_NOT_NULL(name);

    slave = open(name, O_RDWR | O_NOCTTY);
    TEST_ASSERT_TRUE(slave >= 0);
    TEST_ASSERT_EQUAL_INT(0, tcgetattr(slave, &before));
    TEST_ASSERT_TRUE((before.c_lflag & ICANON) != 0);          /* a terminal starts in line mode */

    TEST_ASSERT_EQUAL_INT(1, pico_sensors_open(&pico, name, 0));
    TEST_ASSERT_EQUAL_INT(0, tcgetattr(slave, &open_now));
    TEST_ASSERT_TRUE((open_now.c_lflag & ICANON) == 0);        /* raw while it is open */

    pico_sensors_close(&pico);
    TEST_ASSERT_EQUAL_INT(0, tcgetattr(slave, &after));
    TEST_ASSERT_TRUE((after.c_lflag & ICANON) != 0);           /* line mode again */
    TEST_ASSERT_TRUE((after.c_lflag & ECHO) == (before.c_lflag & ECHO));
    TEST_ASSERT_EQUAL_INT(-1, pico.fd);

    close(slave);
    close(master);
}
