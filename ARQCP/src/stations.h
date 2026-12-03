#ifndef STATIONS_H
#define STATIONS_H

#include <stdio.h>

/* USAC03 - Import of export-stations.csv (the format of USLP18) - João Teixeira */

#define STATION_ID_SIZE 8           /* "S" and three digits, and the end of the text */
#define STATION_NAME_SIZE 64        /* 63 characters and the end of the text */
#define STATIONS_FIELDS 6
#define STATIONS_LINE_SIZE 256      /* longest line accepted, with the line break */
#define STATIONS_HEADER "station_id;name;level;longitude;latitude;max_capacity"

typedef struct {
    char id[STATION_ID_SIZE];       /* station_id: "S" and three digits, for example "S001" */
    char name[STATION_NAME_SIZE];   /* name, cleaned with trim_string; unique in the file */
    double level;                   /* level; USLP18 writes it as a decimal ("-1", "0.5") */
    double longitude;               /* degrees, -180 to 180 */
    double latitude;                /* degrees, -90 to 90 */
    int max_capacity;               /* maximum number of robots: even number from 6 to 12 (USLP14) */
} Station;

/* Reads the file. On success returns 1: *stations is an array in dynamic memory with *count stations
 * (free it with free_stations). If any line does not follow the format, returns 0 and the WHOLE file
 * is rejected: *stations is NULL, *count is 0 and `error` has the message, with the line number.
 * `error` may be NULL. */
int load_stations(const char *path, Station **stations, int *count, char *error, int error_size);

/* Frees the array of load_stations; accepts NULL */
void free_stations(Station *stations);

/* Writes the list of stations */
void print_stations(FILE *out, const Station *stations, int count);

/* Console option of the robot control application: asks the path of the file (an empty path is
 * refused and asked again), imports it, and shows the list of stations or the error.
 * `*stations` and `*count` are the stations loaded now (NULL and 0 at the start). A new file REPLACES
 * them (forum: each file is a scenario); a rejected file leaves them as they were.
 * Returns 1 if a file was imported (free the array with free_stations), 0 if it was rejected or the
 * input ends. */
int import_stations_from_console(FILE *in, FILE *out, Station **stations, int *count);

#endif
