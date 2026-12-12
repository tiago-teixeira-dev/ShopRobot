#include <stdio.h>
#include <string.h>
#include "asm.h"
#include "../src/step_events.h"
#include "../src/trip_sim.h"
#include "../src/batch_sim.h"

/* USAC10 - runs the batch simulation from the console (make batch) - João Teixeira
 *
 * Like make trip (USAC08), this small program is the entry point of the story until option 8 of the
 * robot control menu is linked: that needs the orders and routes of USAC05/USAC06 turned into
 * trips, which does not exist yet. Then the option calls batch_simulation_from_console with the
 * same arguments and this file can be removed.
 * The refrigerated robots use simulated sensor readings: the batch runs without any input (AC2)
 * and the Pico needs a pause between readings. */

#define N_SAMPLE_ORDERS 5

static int make_orders(TripOrder orders[N_SAMPLE_ORDERS])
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
    ok = ok && trip_order_init(&orders[2], 18, "R0001", 0, 100)
        && trip_order_add_step(&orders[2], STEP_MOVE, "S001", "Zara", 0, 300)
        && trip_order_add_step(&orders[2], STEP_SHOP, "Zara", "Zara", 0, 600)
        && trip_order_add_step(&orders[2], STEP_MOVE, "Zara", "Spot 2", 0, 240)
        && trip_order_add_step(&orders[2], STEP_DELIVERY, "Spot 2", "Spot 2", 0, 300);
    ok = ok && trip_order_init(&orders[3], 21, "R0003", 0, 5)       /* little battery */
        && trip_order_add_step(&orders[3], STEP_MOVE, "S003", "Fnac", 1, 900)
        && trip_order_add_step(&orders[3], STEP_SHOP, "Fnac", "Fnac", 1, 1200)
        && trip_order_add_step(&orders[3], STEP_MOVE, "Fnac", "Spot 5", 1, 600)
        && trip_order_add_step(&orders[3], STEP_DELIVERY, "Spot 5", "Spot 5", 1, 300);
    ok = ok && trip_order_init(&orders[4], 24, "R0006", 1, 70)
        && trip_order_add_step(&orders[4], STEP_MOVE, "S002", "Mercadona", 0, 420)
        && trip_order_add_step(&orders[4], STEP_SHOP, "Mercadona", "Mercadona", 0, 900)
        && trip_order_add_step(&orders[4], STEP_MOVE, "Mercadona", "Elevator 1", 0, 300)
        && trip_order_add_step(&orders[4], STEP_ELEVATOR, "Elevator 1", "Elevator 1", 1, 240)
        && trip_order_add_step(&orders[4], STEP_MOVE, "Elevator 1", "Spot 4", 1, 360)
        && trip_order_add_step(&orders[4], STEP_DELIVERY, "Spot 4", "Spot 4", 1, 300);
    return ok;
}

int main(void)
{
    static const char *SIMULATED[] = {
        "{\"hum\":60, \"temp\":4}", "{\"hum\":62, \"temp\":5}", "{\"hum\":75, \"temp\":8}",
        "{\"hum\":58, \"temp\":3}", "{\"hum\":80, \"temp\":9}"
    };
    TripOrder orders[N_SAMPLE_ORDERS];
    StepEventTable *by_type[STEP_TABLES_COUNT] = { NULL };
    SimConfig cfg;
    SensorSource sensors;
    SimulatedSensors sim;
    int n_tables = 0;
    int status = 1;

    memset(orders, 0, sizeof(orders));
    StepEventTable *tables = create_step_event_tables(&n_tables);
    if (tables == NULL || !make_orders(orders)) {
        fprintf(stderr, "The batch could not be prepared (no memory).\n");
    } else {
        for (int type = 0; type < STEP_TABLES_COUNT; type++) {
            by_type[type] = find_step_event_table(tables, n_tables, (StepTableType) type);
        }
        sim_default_config(&cfg);
        simulated_sensors_init(&sensors, &sim, SIMULATED, 5);
        status = batch_simulation_from_console(stdin, stdout, orders, N_SAMPLE_ORDERS, by_type, &cfg,
                                               get_rnd_value, &sensors) ? 0 : 1;
    }

    for (int i = 0; i < N_SAMPLE_ORDERS; i++) {
        trip_order_free(&orders[i]);
    }
    free_step_event_tables(tables, n_tables);
    return status;
}
