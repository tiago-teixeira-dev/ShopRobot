#ifndef ORDERS_H
#define ORDERS_H

#include <stdio.h>
#include "robots.h"

/* USAC05 - Import of export-orders-robot.csv - João Teixeira */

#define ORDER_ID_SIZE 16
#define ORDER_TIME_SIZE 17          /* "YYYY-MM-DD HH:MM" and the '\0' */
#define CUSTOMER_TEXT_SIZE 64
#define ORDERS_FIELDS 7
#define ORDERS_LINE_SIZE 256
#define ORDERS_HEADER "order_id;sub_order_id;start_time;delivery_time;robot_id;customer_name;customer_email"
#define ORDERS_DEFAULT_PATH "export-orders-robot.csv"

/* One line of the file: a sub-order and the order it belongs to */
typedef struct {
    char order_id[ORDER_ID_SIZE];
    int sub_order_id;
    char start_time[ORDER_TIME_SIZE];
    char delivery_time[ORDER_TIME_SIZE];
    char robot_id[ROBOT_ID_SIZE];
    char customer_name[CUSTOMER_TEXT_SIZE];
    char customer_email[CUSTOMER_TEXT_SIZE];
} SubOrder;

/* Loads the sub-orders of the file into a dynamic array; the robot of each one must be in the fleet
 * loaded by USAC04. Rejects the whole file on any error: returns 0, *orders = NULL, *count = 0. */
int load_orders(const char *path, const Robot *robots, int robot_count,
                SubOrder **orders, int *count, char *error, int error_size);

/* Frees the array of sub-orders */
void free_orders(SubOrder *orders);

/* Number of different orders in the array */
int count_orders(const SubOrder *orders, int count);

/* Prints the orders, each one with its sub-orders */
void print_orders(FILE *out, const SubOrder *orders, int count);

/* Console option: asks the path (Enter uses ORDERS_DEFAULT_PATH), imports the file and shows the
 * orders or the error. A new file replaces the orders loaded before; a rejected file keeps them. */
int import_orders_from_console(FILE *in, FILE *out, const Robot *robots, int robot_count,
                               SubOrder **orders, int *count);

#endif
