#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "asm.h"
#include "../src/csv_line.h"
#include "../src/step_events.h"
#include "../src/trip_sim.h"
#include "../src/pico_sensors.h"

/* USAC08 - runs the trip simulation from the console, with the sensors of the Pico or a simulated
 * source - João Teixeira
 *
 * The robot control application has no menu yet, so this small program is the entry point of the
 * story (make trip). When the menu exists, its option calls simulate_trip_from_console with the
 * same arguments and this file can be removed.
 * The orders are built here until the import of orders and routes (USAC05, USAC06) is merged. */

/* Global event table (USAC01), filled with insert_event; same indexes as step_events.h */
static char *events[TABLE_SIZE];

static int fill_events(int *count)
{
    static char *names[] = {
        "Nothing", "Crash", "Delay", "Flat tire", "Hardware failure", "Out-of-service elevator",
        "Obstacle", "Order not ready", "Customer not at the spot", "Elevator full"
    };
    int index = 0;
    for (size_t i = 0; i < sizeof(names) / sizeof(names[0]); i++) {
        if (!insert_event(events, TABLE_SIZE, &index, names[i])) {
            return 0;
        }
    }
    *count = index;
    return 1;
}

/* Two sample orders: a regular robot and a refrigerated one (the one that reads the sensors) */
static int make_orders(TripOrder orders[2])
{
    int ok = trip_order_init(&orders[0], 12, "R0002", 0, 90)
        && trip_order_add_step(&orders[0], STEP_MOVE, "S001", "Continente", 0, 600)
        && trip_order_add_step(&orders[0], STEP_SHOP, "Continente", "Continente", 0, 1200)
        && trip_order_add_step(&orders[0], STEP_MOVE, "Continente", "Elevator 2", 0, 270)
        && trip_order_add_step(&orders[0], STEP_ELEVATOR, "Elevator 2", "Elevator 2", 1, 300)
        && trip_order_add_step(&orders[0], STEP_MOVE, "Elevator 2", "Spot 3", 1, 420)
        && trip_order_add_step(&orders[0], STEP_DELIVERY, "Spot 3", "Spot 3", 1, 300);
    ok = ok && trip_order_init(&orders[1], 15, "R0005", 1, 80)
        && trip_order_add_step(&orders[1], STEP_MOVE, "S002", "Pingo Doce", 0, 480)
        && trip_order_add_step(&orders[1], STEP_SHOP, "Pingo Doce", "Pingo Doce", 0, 900)
        && trip_order_add_step(&orders[1], STEP_MOVE, "Pingo Doce", "Spot 1", 0, 360)
        && trip_order_add_step(&orders[1], STEP_DELIVERY, "Spot 1", "Spot 1", 0, 300);
    return ok;
}

/* Asks where the sensor readings come from: 1 Pico, 2 simulated. 0 if the input ends */
static int choose_sensors(SensorSource *sensors, PicoSensors *pico, SimulatedSensors *sim)
{
    static const char *SIMULATED[] = {
        "{\"hum\":60, \"temp\":4}", "{\"hum\":62, \"temp\":5}", "{\"hum\":75, \"temp\":8}",
        "{\"hum\":58, \"temp\":3}", "{\"hum\":80, \"temp\":9}"
    };
    char line[256];

    for (;;) {
        printf("Sensors of the refrigerated robot: 1) Raspberry Pi Pico  2) simulated readings: ");
        if (fgets(line, sizeof(line), stdin) == NULL) {
            return 0;
        }
        csv_strip_eol(line);
        trim_string(line);
        if (strcmp(line, "2") == 0) {
            simulated_sensors_init(sensors, sim, SIMULATED, 5);
            return 1;
        }
        if (strcmp(line, "1") != 0) {
            printf("Invalid option: type 1 or 2.\n");
            continue;
        }
        printf("Serial port of the Pico [%s]: ", PICO_DEFAULT_DEVICE);
        if (fgets(line, sizeof(line), stdin) == NULL) {
            return 0;
        }
        csv_strip_eol(line);
        trim_string(line);
        const char *device = line[0] != '\0' ? line : PICO_DEFAULT_DEVICE;
        if (pico_sensors_open(pico, device, PICO_MIN_INTERVAL_MS)) {
            pico_sensor_source(sensors, pico);
            printf("Pico on %s (one reading every %d ms).\n", device, PICO_MIN_INTERVAL_MS);
            return 1;
        }
        printf("The port %s could not be opened (is the Pico connected? see doc/PICO).\n", device);
    }
}

int main(void)
{
    TripOrder orders[2];
    StepEventTable *by_type[STEP_TABLES_COUNT] = { NULL };
    SimConfig cfg;
    SensorSource sensors = { NULL, NULL };
    PicoSensors pico = { .fd = -1, .last_read_ms = -1 };
    SimulatedSensors sim;
    int n_events = 0;
    int n_tables = 0;
    int status = 1;

    memset(orders, 0, sizeof(orders));
    StepEventTable *tables = create_step_event_tables(&n_tables);
    if (tables == NULL || !fill_events(&n_events) || !make_orders(orders)) {
        fprintf(stderr, "The simulation could not be prepared (no memory).\n");
    } else {
        /* forum d=8221: one table is assigned to each step type before the simulation */
        for (int type = 0; type < STEP_TABLES_COUNT; type++) {
            by_type[type] = find_step_event_table(tables, n_tables, (StepTableType) type);
        }
        sim_default_config(&cfg);
        if (choose_sensors(&sensors, &pico, &sim)) {
            status = simulate_trip_from_console(stdin, stdout, orders, 2, by_type, &cfg, get_rnd_value,
                                                &sensors, events, n_events) ? 0 : 1;
        }
    }

    pico_sensors_close(&pico);
    trip_order_free(&orders[0]);
    trip_order_free(&orders[1]);
    free_step_event_tables(tables, n_tables);
    return status;
}
