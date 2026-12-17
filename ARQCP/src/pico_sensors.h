#ifndef PICO_SENSORS_H
#define PICO_SENSORS_H

#include <termios.h>
#include "trip_sim.h"

/* USAC08 - Sensors component on the Raspberry Pi Pico (firmware in pico/pico_shoprobot, doc/PICO)
 * - João Teixeira
 *
 * Each reading sends the gth command byte (format_command("gth", 0) = 0x40) over the USB serial port
 * and reads one line {"hum":xx, "temp":xx} (or {"error":1} when the DHT11 fails, which makes
 * extract_data return 0 and the reading is retried).
 * The DHT11 gives a new value about once every 2 s (doc/PICO §7), so the readings are spaced by
 * `min_interval_ms`. The whole reply line must arrive within `reply_timeout_ms`, so a device that
 * keeps sending bytes without a line break cannot block the reading. */

#define PICO_DEFAULT_DEVICE "/dev/ttyACM0"
#define PICO_MIN_INTERVAL_MS 2000       /* DHT11: one new value every 2 s */
#define PICO_REPLY_TIMEOUT_MS 3000      /* time to wait for the reply line */

typedef struct {
    int fd;                             /* serial port (or any stream socket in the tests) */
    int min_interval_ms;                /* minimum time between two readings */
    int reply_timeout_ms;               /* time to wait for the whole reply line */
    long long last_read_ms;             /* time of the last reading, -1 before the first */
    int owns_fd;                        /* 1 if pico_sensors_close must close fd */
    struct termios saved;               /* settings of the port before pico_sensors_open changed them */
    int has_saved;                      /* 1 if `saved` is valid: pico_sensors_close puts it back */
} PicoSensors;

/* Opens the serial port at 115200 baud, raw mode. Returns 1 on success, 0 otherwise
 * (also when the device is not a terminal, such as /dev/null or a file) */
int pico_sensors_open(PicoSensors *pico, const char *device, int min_interval_ms);

/* Uses a descriptor that is already open (the tests use one end of a socketpair) */
void pico_sensors_from_fd(PicoSensors *pico, int fd, int min_interval_ms);

/* Puts the settings of the port back and closes it, if it was opened by pico_sensors_open;
 * accepts NULL */
void pico_sensors_close(PicoSensors *pico);

/* SensorReadFn: waits for min_interval_ms since the last reading, sends 0x40 and reads one line
 * (without the line break) with a timeout. 1 if a line was read, 0 otherwise */
int pico_read_line(void *ctx, char *line, int size);

/* Fills a SensorSource that reads from the Pico */
void pico_sensor_source(SensorSource *source, PicoSensors *pico);

#endif
