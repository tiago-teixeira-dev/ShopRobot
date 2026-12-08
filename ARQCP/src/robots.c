#include <ctype.h>
#include <errno.h>
#include <stdarg.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "asm.h"
#include "csv_line.h"
#include "robots.h"

/* USAC04 - Import of export-robots.csv - Carlos Pires */

#define FIRST_SIZE 8

static const char *FIELD_NAMES[ROBOTS_FIELDS] = {
    "robot id", "battery", "status", "station id", "level", "longitude", "latitude",
    "maximum weight", "maximum volume", "cooling"
};

/* Writes the error message; `error` may be NULL */
static void set_error(char *error, int size, const char *format, ...)
{
    va_list args;

    if (error == NULL || size <= 0) {
        return;
    }
    va_start(args, format);
    vsnprintf(error, (size_t) size, format, args);
    va_end(args);
}

/* 1 if the text is [-]digits or [-]digits.digits */
static int is_decimal(const char *s)
{
    int digits = 0;

    if (*s == '-') {
        s++;
    }
    while (*s >= '0' && *s <= '9') {
        s++;
        digits++;
    }
    if (*s == '.') {
        int fraction = 0;
        s++;
        while (*s >= '0' && *s <= '9') {
            s++;
            fraction++;
        }
        if (fraction == 0) {
            return 0;
        }
    }
    return digits > 0 && *s == '\0';
}

/* Reads a decimal number; 0 if the text is not one */
static int parse_double(const char *s, double *value)
{
    char *end;

    if (!is_decimal(s)) {
        return 0;
    }
    errno = 0;
    *value = strtod(s, &end);
    return errno == 0 && *end == '\0';
}

/* 1 if the id is "R" and four digits */
static int valid_id(const char *id)
{
    if (strlen(id) != 5 || id[0] != 'R') {
        return 0;
    }
    for (int i = 1; i < 5; i++) {
        if (!isdigit((unsigned char) id[i])) {
            return 0;
        }
    }
    return 1;
}

/* 1 if the status is one of the four states of the database */
static int valid_status(const char *status)
{
    return strcmp(status, "READY") == 0 || strcmp(status, "BUSY") == 0
        || strcmp(status, "CHARGING") == 0 || strcmp(status, "MAINTENANCE") == 0;
}

/* Fills the robot from one line; NULL if it is right, else the problem */
static const char *parse_line(char *line, Robot *robot, char *problem, int size)
{
    char *f[ROBOTS_FIELDS];

    if (csv_split(line, ';', f, ROBOTS_FIELDS) != ROBOTS_FIELDS) {
        return "wrong number of fields (10 expected)";
    }
    trim_string(f[0]);
    trim_string(f[2]);
    trim_string(f[3]);
    for (int i = 0; i < ROBOTS_FIELDS; i++) {
        if (f[i][0] == '\0') {
            snprintf(problem, (size_t) size, "empty %s", FIELD_NAMES[i]);
            return problem;
        }
    }
    if (!valid_id(f[0])) {
        return "robot id must be R and four digits (for example R0002)";
    }
    if (!parse_double(f[1], &robot->battery)) {
        return "battery is not a number";
    }
    if (robot->battery < 0.0 || robot->battery > 100.0) {
        return "battery must be from 0 to 100";
    }
    if (!valid_status(f[2])) {
        snprintf(problem, (size_t) size, "unknown status %.40s", f[2]);
        return problem;
    }
    if (strlen(f[3]) >= STATION_ID_SIZE) {
        return "station id too long";
    }
    if (!parse_double(f[4], &robot->level)) {
        return "level is not a number";
    }
    if (!parse_double(f[5], &robot->longitude)) {
        return "longitude is not a number";
    }
    if (robot->longitude < -180.0 || robot->longitude > 180.0) {
        return "longitude out of range (-180 to 180)";
    }
    if (!parse_double(f[6], &robot->latitude)) {
        return "latitude is not a number";
    }
    if (robot->latitude < -90.0 || robot->latitude > 90.0) {
        return "latitude out of range (-90 to 90)";
    }
    if (!parse_double(f[7], &robot->max_weight)) {
        return "maximum weight is not a number";
    }
    if (robot->max_weight <= 0.0 || robot->max_weight > 30.0) {
        return "maximum weight out of range (more than 0, at most 30 kg)";
    }
    if (!parse_double(f[8], &robot->max_volume)) {
        return "maximum volume is not a number";
    }
    if (robot->max_volume <= 0.0 || robot->max_volume > 80.0) {
        return "maximum volume out of range (more than 0, at most 80 l)";
    }
    if (strcmp(f[9], "0") != 0 && strcmp(f[9], "1") != 0) {
        return "cooling must be 0 or 1";
    }
    robot->cooling = f[9][0] - '0';
    strcpy(robot->id, f[0]);
    strcpy(robot->status, f[2]);
    strcpy(robot->station_id, f[3]);
    return NULL;
}

/* Station with the id, or NULL if it was not loaded */
static const Station *find_station(const Station *stations, int station_count, const char *id)
{
    for (int i = 0; i < station_count; i++) {
        if (strcmp(stations[i].id, id) == 0) {
            return &stations[i];
        }
    }
    return NULL;
}

/* Reads the header and the robots into a dynamic array; 0 on the first wrong line */
static int read_rows(FILE *f, const Station *stations, int station_count, Robot **list, int *n,
                     char *error, int error_size)
{
    char line[ROBOTS_LINE_SIZE];
    char problem[96];
    int capacity = 0;
    int line_no = 0;

    while (fgets(line, sizeof(line), f) != NULL) {
        line_no++;
        if (strchr(line, '\n') == NULL && !feof(f)) {
            set_error(error, error_size, "line %d: the line is too long (%d characters at most)",
                      line_no, ROBOTS_LINE_SIZE - 2);
            return 0;
        }
        csv_strip_eol(line);
        if (line_no == 1) {
            if (strcmp(line, ROBOTS_HEADER) != 0) {
                set_error(error, error_size, "line 1: wrong header (expected \"%s\")", ROBOTS_HEADER);
                return 0;
            }
            continue;
        }

        if (*n == capacity) {
            int bigger = capacity == 0 ? FIRST_SIZE : capacity * 2;
            Robot *grown = realloc(*list, (size_t) bigger * sizeof(Robot));
            if (grown == NULL) {
                set_error(error, error_size, "not enough memory");
                return 0;
            }
            *list = grown;
            capacity = bigger;
        }
        Robot *robot = &(*list)[*n];
        const char *bad = parse_line(line, robot, problem, sizeof(problem));
        if (bad != NULL) {
            set_error(error, error_size, "line %d: %s", line_no, bad);
            return 0;
        }
        for (int i = 0; i < *n; i++) {
            if (strcmp((*list)[i].id, robot->id) == 0) {
                set_error(error, error_size, "line %d: repeated robot id %s", line_no, robot->id);
                return 0;
            }
        }
        const Station *station = find_station(stations, station_count, robot->station_id);
        if (station == NULL) {
            set_error(error, error_size, "line %d: station %s was not loaded", line_no, robot->station_id);
            return 0;
        }
        if (count_robots_in_station(*list, *n, robot->station_id) >= station->max_capacity) {
            set_error(error, error_size, "line %d: station %s is full (capacity %d)", line_no, station->id,
                      station->max_capacity);
            return 0;
        }
        (*n)++;
    }

    if (line_no == 0) {
        set_error(error, error_size, "the file is empty");
        return 0;
    }
    if (*n == 0) {
        set_error(error, error_size, "the file has no robots");
        return 0;
    }
    return 1;
}

int load_robots(const char *path, const Station *stations, int station_count,
                Robot **robots, int *count, char *error, int error_size)
{
    Robot *list = NULL;
    int n = 0;
    FILE *f;
    int ok;

    if (robots != NULL) {
        *robots = NULL;
    }
    if (count != NULL) {
        *count = 0;
    }
    if (error != NULL && error_size > 0) {
        error[0] = '\0';
    }
    if (path == NULL || robots == NULL || count == NULL) {
        set_error(error, error_size, "missing argument");
        return 0;
    }
    if (stations == NULL || station_count <= 0) {
        set_error(error, error_size, "load the stations first (USAC03)");
        return 0;
    }

    f = fopen(path, "r");
    if (f == NULL) {
        set_error(error, error_size, "cannot open the file %s", path);
        return 0;
    }
    ok = read_rows(f, stations, station_count, &list, &n, error, error_size);
    fclose(f);

    if (!ok) {
        free(list);
        return 0;
    }
    *robots = list;
    *count = n;
    return 1;
}

void free_robots(Robot *robots)
{
    free(robots);
}

void print_robots(FILE *out, const Robot *robots, int count)
{
    fprintf(out, "%d %s\n", count, count == 1 ? "robot" : "robots");
    fprintf(out, "id     | station | status      | battery | level | max kg | max l | cooling\n");
    for (int i = 0; i < count; i++) {
        fprintf(out, "%-6s | %-7s | %-11s | %7.2f | %5g | %6.2f | %5.2f | %s\n", robots[i].id,
                robots[i].station_id, robots[i].status, robots[i].battery, robots[i].level,
                robots[i].max_weight, robots[i].max_volume, robots[i].cooling ? "yes" : "no");
    }
}

/* Asks the path until it is not empty; 0 if the input ends */
static int read_path(FILE *in, FILE *out, char *path, int size)
{
    char line[ROBOTS_LINE_SIZE];

    for (;;) {
        fputs("Path of export-robots.csv: ", out);
        if (fgets(line, sizeof(line), in) == NULL) {
            return 0;
        }
        if (strchr(line, '\n') == NULL && !feof(in)) {
            int c;
            while ((c = fgetc(in)) != EOF && c != '\n') {
            }
            fputs("Invalid path: too long.\n", out);
            continue;
        }
        csv_strip_eol(line);

        char *start = line;
        while (*start == ' ') {
            start++;
        }
        size_t length = strlen(start);
        while (length > 0 && start[length - 1] == ' ') {
            start[--length] = '\0';
        }
        if (length == 0) {
            fputs("Invalid path: type the path of the file.\n", out);
            continue;
        }
        if (length >= (size_t) size) {
            fputs("Invalid path: too long.\n", out);
            continue;
        }
        strcpy(path, start);
        return 1;
    }
}

int import_robots_from_console(FILE *in, FILE *out, const Station *stations, int station_count,
                               Robot **robots, int *count)
{
    char path[ROBOTS_LINE_SIZE];
    char error[160];
    Robot *loaded = NULL;
    int loaded_count = 0;

    if (in == NULL || out == NULL || robots == NULL || count == NULL) {
        return 0;
    }
    if (!read_path(in, out, path, sizeof(path))) {
        return 0;
    }
    if (!load_robots(path, stations, station_count, &loaded, &loaded_count, error, sizeof(error))) {
        fprintf(out, "The file was rejected: %s\n", error);
        return 0;
    }
    if (*robots != NULL) {
        fprintf(out, "The %d robot(s) loaded before are replaced.\n", *count);
    }
    free_robots(*robots);
    *robots = loaded;
    *count = loaded_count;
    print_robots(out, *robots, *count);
    return 1;
}
