#define _DEFAULT_SOURCE                     /* cfmakeraw, nanosleep */
#include <errno.h>
#include <fcntl.h>
#include <poll.h>
#include <string.h>
#include <termios.h>
#include <time.h>
#include <unistd.h>
#include "asm.h"
#include "pico_sensors.h"

/* USAC08 - Sensors component on the Raspberry Pi Pico (doc/PICO) - João Teixeira */

static long long now_ms(void)
{
    struct timespec ts;
    clock_gettime(CLOCK_MONOTONIC, &ts);
    return (long long) ts.tv_sec * 1000 + ts.tv_nsec / 1000000;
}

static void sleep_ms(long long ms)
{
    if (ms <= 0) {
        return;
    }
    struct timespec ts = { (time_t) (ms / 1000), (long) (ms % 1000) * 1000000L };
    while (nanosleep(&ts, &ts) == -1 && errno == EINTR) {
        /* interrupted by a signal: sleep the rest */
    }
}

void pico_sensors_from_fd(PicoSensors *pico, int fd, int min_interval_ms)
{
    if (pico == NULL) {
        return;
    }
    pico->fd = fd;
    pico->min_interval_ms = min_interval_ms < 0 ? 0 : min_interval_ms;
    pico->reply_timeout_ms = PICO_REPLY_TIMEOUT_MS;
    pico->last_read_ms = -1;
    pico->owns_fd = 0;
    pico->has_saved = 0;
}

int pico_sensors_open(PicoSensors *pico, const char *device, int min_interval_ms)
{
    struct termios tio;
    struct termios saved;

    if (pico == NULL || device == NULL) {
        return 0;
    }
    int fd = open(device, O_RDWR | O_NOCTTY);
    if (fd < 0) {
        return 0;
    }
    /* 115200 baud, raw: every byte as it is, no echo, no line editing (doc/PICO §5) */
    if (tcgetattr(fd, &tio) != 0) {
        close(fd);
        return 0;
    }
    saved = tio;                            /* the settings the port had before */
    cfmakeraw(&tio);
    cfsetispeed(&tio, B115200);
    cfsetospeed(&tio, B115200);
    tio.c_cflag |= CLOCAL | CREAD;
    tio.c_cc[VMIN] = 0;
    tio.c_cc[VTIME] = 0;
    if (tcsetattr(fd, TCSANOW, &tio) != 0) {
        close(fd);
        return 0;
    }
    pico_sensors_from_fd(pico, fd, min_interval_ms);
    pico->owns_fd = 1;
    pico->saved = saved;                    /* put back by pico_sensors_close */
    pico->has_saved = 1;
    return 1;
}

void pico_sensors_close(PicoSensors *pico)
{
    if (pico == NULL) {
        return;
    }
    if (pico->owns_fd && pico->fd >= 0) {
        if (pico->has_saved) {
            tcsetattr(pico->fd, TCSANOW, &pico->saved);     /* the terminal is not left in raw mode */
        }
        close(pico->fd);
    }
    pico->fd = -1;
    pico->owns_fd = 0;
    pico->has_saved = 0;
}

int pico_read_line(void *ctx, char *line, int size)
{
    PicoSensors *pico = ctx;
    char op[] = "gth";
    int n = 0;

    if (pico == NULL || pico->fd < 0 || line == NULL || size < 2) {
        return 0;
    }
    line[0] = '\0';

    /* the DHT11 gives a new value about once every 2 s (doc/PICO §7) */
    if (pico->last_read_ms >= 0) {
        sleep_ms(pico->min_interval_ms - (now_ms() - pico->last_read_ms));
    }

    tcflush(pico->fd, TCIFLUSH);            /* old replies are discarded (fails harmlessly on a socket) */
    unsigned char command = (unsigned char) format_command(op, 0);     /* Sprint 2: 0x40 */
    if (command == 0 || write(pico->fd, &command, 1) != 1) {
        return 0;
    }
    pico->last_read_ms = now_ms();
    long long deadline = pico->last_read_ms + pico->reply_timeout_ms;   /* for the whole line */

    for (;;) {
        struct pollfd pfd = { pico->fd, POLLIN, 0 };
        char c;
        long long left = deadline - now_ms();
        if (left <= 0 || poll(&pfd, 1, (int) left) <= 0 || read(pico->fd, &c, 1) != 1) {
            line[0] = '\0';
            return 0;                       /* no complete reply in time */
        }
        if (c == '\n') {
            break;
        }
        if (c != '\r' && n < size - 1) {    /* Serial.println ends the line with \r\n */
            line[n++] = c;
        }
    }
    line[n] = '\0';
    return n > 0;
}

void pico_sensor_source(SensorSource *source, PicoSensors *pico)
{
    if (source == NULL) {
        return;
    }
    source->read = pico_read_line;
    source->ctx = pico;
}
