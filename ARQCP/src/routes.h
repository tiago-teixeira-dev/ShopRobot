#ifndef ROUTES_H
#define ROUTES_H

#include <stdio.h>
#include "robots.h"
#include "orders.h"

/* USAC06 - Import of export-route.csv - Gonçalo Leite
 *
 * The file has one line per stop of each route (format of USLP18): shops, two elevator lines for
 * each level change (enter and leave) and the delivery spot as the last stop. Each route is turned
 * into the steps of the trip: it starts at the station of the robot, and every move is followed by
 * its stop (shop 10 min, elevator 5 min, delivery spot 10 min). */

#define ROUTES_FIELDS 9
#define ROUTES_LINE_SIZE 256
#define ROUTES_HEADER "order_id;sub_order_id;stop_order;location_type;location_name;level;longitude;latitude;expected_time"
#define ROUTES_DEFAULT_PATH "export-route.csv"
#define ROUTE_NAME_SIZE 64              /* 63 characters and the end of the text */

#define SHOP_MINUTES 10                 /* pause at a shop to collect the items */
#define ELEVATOR_MINUTES 5              /* change of level by elevator */
#define DELIVERY_MINUTES 10             /* stop at the delivery spot */

typedef enum {
    ROUTE_STEP_MOVE = 0,                /* moving to a place */
    ROUTE_STEP_SHOP,                    /* pausing at a shop to collect order items */
    ROUTE_STEP_ELEVATOR,                /* changing level by elevator */
    ROUTE_STEP_DELIVERY                 /* stopping at the delivery spot */
} RouteStepType;

/* One step of the trip. A move goes from `from` to `to`; a stop has from = to (the place). */
typedef struct {
    RouteStepType type;
    char from[ROUTE_NAME_SIZE];
    char to[ROUTE_NAME_SIZE];
    double level;                       /* level where the step ends (the new level for an elevator) */
    int minutes;                        /* stop: 10 / 5 / 10; move: time from the file (see readme) */
    int table_id;                       /* USAC07: id of the step event table of its type, 0 = none yet */
} RouteStep;

/* Route of one sub-order */
typedef struct {
    char order_id[ORDER_ID_SIZE];
    int sub_order_id;
    char robot_id[ROBOT_ID_SIZE];
    char station_id[STATION_ID_SIZE];   /* where the route starts: the station of the robot */
    RouteStep *steps;                   /* dynamic array (§7.4.2.1) */
    int n_steps;
} Route;

/* Loads the routes of the file. The order and sub-order of every line must be loaded (USAC05) and
 * the robot of the sub-order must be in the fleet (USAC04). Rejects the whole file on any error:
 * returns 0, *routes = NULL, *count = 0 and `error` has the reason. Returns 1 on success. */
int load_routes(const char *path, const SubOrder *orders, int order_count,
                const Robot *robots, int robot_count,
                Route **routes, int *count, char *error, int error_size);

/* Frees the steps of every route and the array; NULL is accepted */
void free_routes(Route *routes, int count);

/* Prints every route with its steps */
void print_routes(FILE *out, const Route *routes, int count);

/* Name of a step type: "Move", "Shop", "Elevator", "Delivery" */
const char *route_step_name(RouteStepType type);

/* Console option: asks the path (Enter uses ROUTES_DEFAULT_PATH), imports the file and shows the
 * routes or the error. A new file replaces the routes loaded before; a rejected file keeps them.
 * Returns 1 if a file was imported, 0 otherwise (also at the end of the input). */
int import_routes_from_console(FILE *in, FILE *out, const SubOrder *orders, int order_count,
                               const Robot *robots, int robot_count, Route **routes, int *count);

#endif
