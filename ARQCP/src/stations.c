#include <ctype.h>
#include <errno.h>
#include <stdarg.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "asm.h"
#include "csv_line.h"
#include "stations.h"

/* USAC03 - Import of export-stations.csv (the format of USLP18) - João Teixeira */

#define FIRST_SIZE 8    /* stations of the array before it grows; it doubles when it is full */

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

/* 1 if the text is [-]digits, or [-]digits.digits when the fraction is allowed: no spaces, no exponent */
static int is_decimal(const char *s, int allow_fraction)
{
    int digits = 0;

    if (*s == '-') {
        s++;
    }
    while (*s >= '0' && *s <= '9') {
        s++;
        digits++;
    }
    if (allow_fraction && *s == '.') {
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

/* Reads a decimal number; 0 if the text is not one or does not fit */
static int parse_double(const char *s, double *value)
{
    char *end;

    if (!is_decimal(s, 1)) {
        return 0;
    }
    errno = 0;
    *value = strtod(s, &end);
    return errno == 0 && *end == '\0';
}

/* Reads a whole number; 0 if the text is not one or does not fit in a long */
static int parse_int(const char *s, int *value)
{
    char *end;
    long v;

    if (!is_decimal(s, 0)) {
        return 0;
    }
    errno = 0;
    v = strtol(s, &end, 10);
    if (errno != 0 || *end != '\0' || v > 2147483647L || v < -2147483647L) {
        return 0;
    }
    *value = (int) v;
    return 1;
}

/* 1 if the id is "S" and three digits (the rule of USLP14), for example S001 */
static int valid_id(const char *id)
{
    return strlen(id) == 4 && id[0] == 'S' && isdigit((unsigned char) id[1])
        && isdigit((unsigned char) id[2]) && isdigit((unsigned char) id[3]);
}

/* 1 if the two names are the same, ignoring upper and lower case (the name is unique, USLP14) */
static int same_name(const char *a, const char *b)
{
    while (*a != '\0' && tolower((unsigned char) *a) == tolower((unsigned char) *b)) {
        a++;
        b++;
    }
    return *a == *b;
}

/* Fills the station from one line (without the line break); NULL if it is right, else the problem */
static const char *parse_line(char *line, Station *station)
{
    char *fields[STATIONS_FIELDS];

    if (csv_split(line, ';', fields, STATIONS_FIELDS) != STATIONS_FIELDS) {
        return "wrong number of fields (6 expected)";
    }
    if (fields[0][0] == '\0') {
        return "empty station id";
    }
    if (!valid_id(fields[0])) {
        return "station id must be S and three digits (for example S001)";
    }
    trim_string(fields[1]);     /* Sprint 2: no spaces at the ends, one space between words */
    if (fields[1][0] == '\0') {
        return "empty station name";
    }
    if (strlen(fields[1]) >= STATION_NAME_SIZE) {
        return "station name too long (63 characters at most)";
    }
    if (!parse_double(fields[2], &station->level)) {
        return "level is not a number";
    }
    if (!parse_double(fields[3], &station->longitude)) {
        return "longitude is not a number";
    }
    if (station->longitude < -180.0 || station->longitude > 180.0) {
        return "longitude out of range (-180 to 180)";
    }
    if (!parse_double(fields[4], &station->latitude)) {
        return "latitude is not a number";
    }
    if (station->latitude < -90.0 || station->latitude > 90.0) {
        return "latitude out of range (-90 to 90)";
    }
    if (!parse_int(fields[5], &station->max_capacity)) {
        return "capacity is not a whole number";
    }
    if (station->max_capacity < 6 || station->max_capacity > 12 || station->max_capacity % 2 != 0) {
        return "capacity must be an even number from 6 to 12";
    }
    strcpy(station->id, fields[0]);
    strcpy(station->name, fields[1]);
    return NULL;
}

/* Reads the header and the lines into a dynamic array; on a problem returns 0 and the caller frees
 * what was read (the whole file is rejected) */
static int read_rows(FILE *f, Station **list, int *n, char *error, int error_size)
{
    char line[STATIONS_LINE_SIZE];
    int capacity = 0;
    int line_no = 0;

    while (fgets(line, sizeof(line), f) != NULL) {
        line_no++;
        if (strchr(line, '\n') == NULL && !feof(f)) {
            set_error(error, error_size, "line %d: the line is too long (%d characters at most)",
                      line_no, STATIONS_LINE_SIZE - 2);
            return 0;
        }
        csv_strip_eol(line);
        if (line_no == 1) {
            if (strcmp(line, STATIONS_HEADER) != 0) {
                set_error(error, error_size, "line 1: wrong header (expected \"%s\")", STATIONS_HEADER);
                return 0;
            }
            continue;
        }

        if (*n == capacity) {
            int bigger = capacity == 0 ? FIRST_SIZE : capacity * 2;
            Station *grown = realloc(*list, (size_t) bigger * sizeof(Station));
            if (grown == NULL) {
                set_error(error, error_size, "not enough memory");
                return 0;
            }
            *list = grown;
            capacity = bigger;
        }
        const char *problem = parse_line(line, &(*list)[*n]);
        if (problem != NULL) {
            set_error(error, error_size, "line %d: %s", line_no, problem);
            return 0;
        }
        for (int i = 0; i < *n; i++) {
            if (strcmp((*list)[i].id, (*list)[*n].id) == 0) {
                set_error(error, error_size, "line %d: repeated station id %s", line_no, (*list)[*n].id);
                return 0;
            }
            if (same_name((*list)[i].name, (*list)[*n].name)) {
                set_error(error, error_size, "line %d: repeated station name %s", line_no, (*list)[*n].name);
                return 0;
            }
        }
        (*n)++;
    }

    if (line_no == 0) {
        set_error(error, error_size, "the file is empty");
        return 0;
    }
    if (*n == 0) {
        set_error(error, error_size, "the file has no stations");
        return 0;
    }
    return 1;
}

int load_stations(const char *path, Station **stations, int *count, char *error, int error_size)
{
    Station *list = NULL;
    int n = 0;
    FILE *f;
    int ok;

    if (stations != NULL) {
        *stations = NULL;
    }
    if (count != NULL) {
        *count = 0;
    }
    if (error != NULL && error_size > 0) {
        error[0] = '\0';
    }
    if (path == NULL || stations == NULL || count == NULL) {
        set_error(error, error_size, "missing argument");
        return 0;
    }

    f = fopen(path, "r");
    if (f == NULL) {
        set_error(error, error_size, "cannot open the file %s", path);
        return 0;
    }
    ok = read_rows(f, &list, &n, error, error_size);
    fclose(f);

    if (!ok) {
        free(list);
        return 0;
    }
    *stations = list;
    *count = n;
    return 1;
}

void free_stations(Station *stations)
{
    free(stations);
}

void print_stations(FILE *out, const Station *stations, int count)
{
    fprintf(out, "%d %s\n", count, count == 1 ? "station" : "stations");
    fprintf(out, "id     | name                     | level | longitude    | latitude     | capacity\n");
    for (int i = 0; i < count; i++) {
        fprintf(out, "%-6s | %-24s | %5g | %12.8f | %12.8f | %d\n", stations[i].id, stations[i].name,
                stations[i].level, stations[i].longitude, stations[i].latitude, stations[i].max_capacity);
    }
}

/* Asks the path until it is not empty; 0 if the input ends. Spaces at the ends are ignored */
static int read_path(FILE *in, FILE *out, char *path, int size)
{
    char line[STATIONS_LINE_SIZE];

    for (;;) {
        fputs("Path of export-stations.csv: ", out);
        if (fgets(line, sizeof(line), in) == NULL) {
            return 0;
        }
        if (strchr(line, '\n') == NULL && !feof(in)) {
            int c;
            while ((c = fgetc(in)) != EOF && c != '\n') {
                /* the rest of the line is discarded */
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

int import_stations_from_console(FILE *in, FILE *out, Station **stations, int *count)
{
    char path[STATIONS_LINE_SIZE];
    char error[160];
    Station *loaded = NULL;
    int loaded_count = 0;

    if (in == NULL || out == NULL || stations == NULL || count == NULL) {
        return 0;
    }
    if (!read_path(in, out, path, sizeof(path))) {
        return 0;
    }
    if (!load_stations(path, &loaded, &loaded_count, error, sizeof(error))) {
        fprintf(out, "The file was rejected: %s\n", error);     /* the stations already loaded stay */
        return 0;
    }
    if (*stations != NULL) {
        fprintf(out, "The %d station(s) loaded before are replaced.\n", *count);
    }
    free_stations(*stations);       /* each file is a scenario: the new one replaces the old one */
    *stations = loaded;
    *count = loaded_count;
    print_stations(out, *stations, *count);
    return 1;
}
