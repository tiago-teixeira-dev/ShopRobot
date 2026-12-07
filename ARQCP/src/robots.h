#ifndef ROBOTS_H
#define ROBOTS_H

#include <stdio.h>
#include "stations.h"

/* USAC04 - Import of export-robots.csv - Carlos Pires */

#define ROBOT_ID_SIZE 8
#define ROBOT_STATUS_SIZE 12
#define ROBOTS_FIELDS 10
#define ROBOTS_LINE_SIZE 256
#define ROBOTS_HEADER "robot_id;battery;status;station_id;level;longitude;latitude;max_weight_kg;max_volume_l;cooling"

/* Robot of the file; station_id is at offset 8 and the struct has 80 bytes (used by the assembly) */
typedef struct {
    char id[ROBOT_ID_SIZE];
    char station_id[STATION_ID_SIZE];
    char status[ROBOT_STATUS_SIZE];
    int cooling;
    double battery;
    double level;
    double longitude;
    double latitude;
    double max_weight;
    double max_volume;
} Robot;

/* Loads the robots of the file into a dynamic array; rejects the whole file on any error */
int load_robots(const char *path, const Station *stations, int station_count,
                Robot **robots, int *count, char *error, int error_size);

/* Frees the array of robots */
void free_robots(Robot *robots);

/* Prints the fleet */
void print_robots(FILE *out, const Robot *robots, int count);

/* Console option: asks the path, imports the file and shows the fleet or the error */
int import_robots_from_console(FILE *in, FILE *out, const Station *stations, int station_count,
                               Robot **robots, int *count);

/* Assembly: counts the robots of the array that are in the station */
int count_robots_in_station(const Robot *robots, int count, const char *station_id);

#endif
