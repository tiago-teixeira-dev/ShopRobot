#include <ctype.h>
#include <stdarg.h>
#include <stdlib.h>
#include <string.h>
#include "asm.h"
#include "csv_line.h"
#include "routes.h"

/* USAC06 - Import of export-route.csv - Gonçalo Leite */

#define FIRST_SIZE 16                   /* first size of the dynamic arrays; doubled when full */
#define MAX_DIGITS 9                    /* a whole number of at most 9 digits fits in an int */

static const char *FIELD_NAMES[ROUTES_FIELDS] = {
    "order_id", "sub_order_id", "stop_order", "location_type", "location_name",
    "level", "longitude", "latitude", "expected_time"
};

/* One line of the file: a stop of a route */
typedef struct {
    int line_no;                        /* line of the file, for the error messages */
    char order_id[ORDER_ID_SIZE];
    int sub_order_id;
    int stop_order;
    RouteStepType type;                 /* ROUTE_STEP_SHOP, ROUTE_STEP_ELEVATOR or ROUTE_STEP_DELIVERY */
    char name[ROUTE_NAME_SIZE];
    double level;
    double longitude;
    double latitude;
    long minute;                        /* expected_time in minutes (see time_to_minutes) */
} Stop;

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

/* ---------- values of a line ---------- */

/* 1 if the text has only letters and digits (the same rule as the order id of USAC05) */
static int letters_and_digits(const char *s)
{
    for (; *s != '\0'; s++) {
        if (!isalnum((unsigned char) *s)) {
            return 0;
        }
    }
    return 1;
}

/* Whole number greater than 0 with at most 9 digits; 1 if valid */
static int parse_positive(const char *s, int *value)
{
    size_t length = strlen(s);

    if (length == 0 || length > MAX_DIGITS) {
        return 0;
    }
    for (size_t i = 0; i < length; i++) {
        if (!isdigit((unsigned char) s[i])) {
            return 0;
        }
    }
    *value = atoi(s);
    return *value > 0;
}

/* Decimal number such as "0", "-1", "0.5" or "-8.65512340"; 1 if valid */
static int parse_number(const char *s, double *value)
{
    char *end;

    /* strtod also accepts "nan", "inf" and hexadecimal numbers: only digits, sign and point here */
    for (const char *p = s; *p != '\0'; p++) {
        if (!isdigit((unsigned char) *p) && *p != '-' && *p != '+' && *p != '.') {
            return 0;
        }
    }
    *value = strtod(s, &end);
    return end != s && *end == '\0';
}

/* 1 for a leap year */
static int leap_year(int year)
{
    return (year % 4 == 0 && year % 100 != 0) || year % 400 == 0;
}

/* Days from 1970-01-01 to the date (a day count, so that the minutes can cross midnight) */
static long days_from_epoch(int year, int month, int day)
{
    static const int BEFORE_MONTH[12] = { 0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334 };
    long days = 0;

    for (int y = 1970; y < year; y++) {
        days += leap_year(y) ? 366 : 365;
    }
    days += BEFORE_MONTH[month - 1] + (month > 2 && leap_year(year) ? 1 : 0);
    return days + day - 1;
}

/* "YYYY-MM-DD HH:MM", a real date and time from 1970 on; 1 if valid and *minute has the minutes */
static int time_to_minutes(const char *t, long *minute)
{
    static const int DAYS_IN_MONTH[12] = { 31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31 };
    static const char SHAPE[] = "dddd-dd-dd dd:dd";
    int year, month, day, hour, min;

    if (strlen(t) != sizeof(SHAPE) - 1) {
        return 0;
    }
    for (size_t i = 0; SHAPE[i] != '\0'; i++) {
        if (SHAPE[i] == 'd' ? !isdigit((unsigned char) t[i]) : t[i] != SHAPE[i]) {
            return 0;
        }
    }
    year = atoi(t);
    month = atoi(t + 5);
    day = atoi(t + 8);
    hour = atoi(t + 11);
    min = atoi(t + 14);
    if (year < 1970 || month < 1 || month > 12 || hour > 23 || min > 59) {
        return 0;
    }
    int last_day = DAYS_IN_MONTH[month - 1] + (month == 2 && leap_year(year) ? 1 : 0);
    if (day < 1 || day > last_day) {
        return 0;
    }
    *minute = days_from_epoch(year, month, day) * 24 * 60 + hour * 60 + min;
    return 1;
}

/* Reads the fields of one line into `stop`. Returns 1, or 0 with the reason in `problem`. */
static int parse_line(char *line, Stop *stop, char *problem, int size)
{
    char *fields[ROUTES_FIELDS + 1];
    int n = csv_split(line, ';', fields, ROUTES_FIELDS + 1);

    if (n != ROUTES_FIELDS) {
        set_error(problem, size, "wrong number of fields (%d expected)", ROUTES_FIELDS);
        return 0;
    }
    for (int i = 0; i < ROUTES_FIELDS; i++) {
        trim_string(fields[i]);                         /* Sprint 2: no extra spaces */
        if (fields[i][0] == '\0') {
            set_error(problem, size, "empty %s", FIELD_NAMES[i]);
            return 0;
        }
    }

    if (strlen(fields[0]) >= ORDER_ID_SIZE) {
        set_error(problem, size, "order_id too long (%d characters at most)", ORDER_ID_SIZE - 1);
        return 0;
    }
    if (!letters_and_digits(fields[0])) {
        set_error(problem, size, "order_id must have only letters and digits");
        return 0;
    }
    strcpy(stop->order_id, fields[0]);
    if (!parse_positive(fields[1], &stop->sub_order_id)) {
        set_error(problem, size, "sub_order_id must be a whole number greater than 0");
        return 0;
    }
    if (!parse_positive(fields[2], &stop->stop_order)) {
        set_error(problem, size, "stop_order must be a whole number greater than 0");
        return 0;
    }

    if (strcmp(fields[3], "shop") == 0) {
        stop->type = ROUTE_STEP_SHOP;
    } else if (strcmp(fields[3], "elevator") == 0) {
        stop->type = ROUTE_STEP_ELEVATOR;
    } else if (strcmp(fields[3], "delivery") == 0) {
        stop->type = ROUTE_STEP_DELIVERY;
    } else {
        set_error(problem, size, "location_type must be shop, elevator or delivery");
        return 0;
    }

    if (strlen(fields[4]) >= ROUTE_NAME_SIZE) {
        set_error(problem, size, "location_name too long (%d characters at most)", ROUTE_NAME_SIZE - 1);
        return 0;
    }
    strcpy(stop->name, fields[4]);

    if (!parse_number(fields[5], &stop->level)) {
        set_error(problem, size, "level must be a number");
        return 0;
    }
    if (!parse_number(fields[6], &stop->longitude) || stop->longitude < -180 || stop->longitude > 180) {
        set_error(problem, size, "longitude must be a number from -180 to 180");
        return 0;
    }
    if (!parse_number(fields[7], &stop->latitude) || stop->latitude < -90 || stop->latitude > 90) {
        set_error(problem, size, "latitude must be a number from -90 to 90");
        return 0;
    }
    if (!time_to_minutes(fields[8], &stop->minute)) {
        set_error(problem, size, "expected_time must be a real date and time YYYY-MM-DD HH:MM");
        return 0;
    }
    return 1;
}

/* ---------- order, sub-order and robot (AC3) ---------- */

/* Sub-order loaded by USAC05, or NULL */
static const SubOrder *find_sub_order(const SubOrder *orders, int count, const char *order_id, int sub_id)
{
    for (int i = 0; i < count; i++) {
        if (orders[i].sub_order_id == sub_id && strcmp(orders[i].order_id, order_id) == 0) {
            return &orders[i];
        }
    }
    return NULL;
}

/* Robot loaded by USAC04, or NULL */
static const Robot *find_robot(const Robot *robots, int count, const char *robot_id)
{
    for (int i = 0; i < count; i++) {
        if (strcmp(robots[i].id, robot_id) == 0) {
            return &robots[i];
        }
    }
    return NULL;
}

/* 1 if `stop` belongs to the same route as `other` */
static int same_route(const Stop *stop, const Stop *other)
{
    return stop->sub_order_id == other->sub_order_id && strcmp(stop->order_id, other->order_id) == 0;
}

/* Checks the stop against the stops read before it: a route is 1, 2, 3, ... in a row and does not
 * appear twice; its sub-order and the robot of the sub-order are loaded. 1 if right. */
static int check_stop(const Stop *stops, int n, const SubOrder *orders, int order_count,
                      const Robot *robots, int robot_count, char *problem, int size)
{
    const Stop *stop = &stops[n];
    const SubOrder *sub = find_sub_order(orders, order_count, stop->order_id, stop->sub_order_id);

    if (sub == NULL) {
        set_error(problem, size, "sub-order %d of order %s is not loaded", stop->sub_order_id,
                  stop->order_id);
        return 0;
    }

    if (n > 0 && same_route(stop, &stops[n - 1])) {         /* next stop of the same route */
        if (stop->stop_order != stops[n - 1].stop_order + 1) {
            set_error(problem, size, "stop %d of sub-order %d of order %s (%d expected)",
                      stop->stop_order, stop->sub_order_id, stop->order_id, stops[n - 1].stop_order + 1);
            return 0;
        }
        return 1;
    }

    for (int i = 0; i < n; i++) {                           /* first stop of a new route */
        if (same_route(stop, &stops[i])) {
            set_error(problem, size, "repeated route of sub-order %d of order %s", stop->sub_order_id,
                      stop->order_id);
            return 0;
        }
    }
    if (stop->stop_order != 1) {
        set_error(problem, size, "stop %d of sub-order %d of order %s (1 expected)",
                  stop->stop_order, stop->sub_order_id, stop->order_id);
        return 0;
    }
    if (find_robot(robots, robot_count, sub->robot_id) == NULL) {
        set_error(problem, size, "robot %s of sub-order %d is not loaded", sub->robot_id,
                  stop->sub_order_id);
        return 0;
    }
    return 1;
}

/* ---------- reading the file ---------- */

/* Reads the header and every stop into a dynamic array; 0 on the first wrong line */
static int read_stops(FILE *f, const SubOrder *orders, int order_count, const Robot *robots,
                      int robot_count, Stop **list, int *n, char *error, int error_size)
{
    char line[ROUTES_LINE_SIZE];
    char problem[160];
    int capacity = 0;
    int line_no = 0;

    while (fgets(line, sizeof(line), f) != NULL) {
        line_no++;
        if (strchr(line, '\n') == NULL && !feof(f)) {
            set_error(error, error_size, "line %d: the line is too long (%d characters at most)",
                      line_no, ROUTES_LINE_SIZE - 2);
            return 0;
        }
        csv_strip_eol(line);
        if (line_no == 1) {
            if (strcmp(line, ROUTES_HEADER) != 0) {
                set_error(error, error_size, "line 1: wrong header (expected \"%s\")", ROUTES_HEADER);
                return 0;
            }
            continue;
        }

        if (*n == capacity) {                                /* grow the array (§7.4.2.1) */
            int bigger = capacity == 0 ? FIRST_SIZE : capacity * 2;
            Stop *grown = realloc(*list, (size_t) bigger * sizeof(Stop));
            if (grown == NULL) {
                set_error(error, error_size, "not enough memory");
                return 0;
            }
            *list = grown;
            capacity = bigger;
        }
        Stop *stop = &(*list)[*n];
        stop->line_no = line_no;
        if (!parse_line(line, stop, problem, sizeof(problem))
            || !check_stop(*list, *n, orders, order_count, robots, robot_count, problem, sizeof(problem))) {
            set_error(error, error_size, "line %d: %s", line_no, problem);
            return 0;
        }
        (*n)++;
    }

    if (line_no == 0) {
        set_error(error, error_size, "the file is empty");
        return 0;
    }
    if (*n == 0) {
        set_error(error, error_size, "the file has no routes");
        return 0;
    }
    return 1;
}

/* ---------- steps of a route (AC4, AC5) ---------- */

/* Adds a step at the end of the route (the array already has room for it) */
static void add_step(Route *route, RouteStepType type, const char *from, const char *to,
                     double level, int minutes)
{
    RouteStep *s = &route->steps[route->n_steps++];
    s->type = type;
    strcpy(s->from, from);
    strcpy(s->to, to);
    s->level = level;
    s->minutes = minutes;
    s->table_id = 0;                                        /* assigned by USAC07 */
}

/* Checks the time the robot arrives at a stop: never before it can get there (`earliest`) */
static int check_arrival(const Stop *stop, long earliest, char *error, int error_size)
{
    if (stop->minute < earliest) {
        set_error(error, error_size, "line %d: expected_time is before the robot can arrive (%02ld:%02ld)",
                  stop->line_no, (earliest % (24 * 60)) / 60, earliest % 60);
        return 0;
    }
    return 1;
}

/* Builds the steps of a route from its stops (AC5): it starts at the station of the robot at the
 * start time of the sub-order, and every stop is a move to the place followed by the stop there:
 * shop 10 min, elevator 5 min (two lines: enter and leave), delivery spot 10 min (the last stop, AC4).
 * A move takes the minutes from leaving the last place to the expected time of the next stop. */
static int build_steps(Route *route, const Stop *stops, int n_stops, const SubOrder *sub,
                       char *error, int error_size)
{
    const Stop *last = &stops[n_stops - 1];
    long leave;                                             /* time the robot leaves `here` */
    const char *here = route->station_id;

    for (int i = 0; i < n_stops - 1; i++) {                 /* AC4: the delivery only at the end */
        if (stops[i].type == ROUTE_STEP_DELIVERY) {
            set_error(error, error_size, "line %d: the delivery spot must be the last stop of the route",
                      stops[i + 1].line_no);
            return 0;
        }
    }
    if (last->type != ROUTE_STEP_DELIVERY) {
        set_error(error, error_size, "line %d: the route of sub-order %d of order %s does not end at the delivery spot",
                  last->line_no, route->sub_order_id, route->order_id);
        return 0;
    }
    if (!time_to_minutes(sub->start_time, &leave)) {         /* checked by USAC05; checked again */
        set_error(error, error_size, "start time of sub-order %d of order %s is not valid",
                  route->sub_order_id, route->order_id);
        return 0;
    }

    route->steps = malloc((size_t) n_stops * 2 * sizeof(RouteStep));   /* at most 2 steps per stop */
    if (route->steps == NULL) {
        set_error(error, error_size, "not enough memory");
        return 0;
    }

    int i = 0;
    while (i < n_stops) {
        const Stop *stop = &stops[i];
        if (!check_arrival(stop, leave, error, error_size)) {
            return 0;
        }
        add_step(route, ROUTE_STEP_MOVE, here, stop->name, stop->level, (int) (stop->minute - leave));

        if (stop->type == ROUTE_STEP_ELEVATOR) {
            const Stop *next_level = i + 1 < n_stops ? &stops[i + 1] : NULL;     /* the line on the new level */
            if (next_level == NULL || next_level->type != ROUTE_STEP_ELEVATOR
                || strcmp(next_level->name, stop->name) != 0 || next_level->level == stop->level) {
                set_error(error, error_size, "line %d: an elevator line must be followed by the line of "
                          "the same elevator on the new level", stop->line_no + 1);
                return 0;
            }
            if (!check_arrival(next_level, stop->minute + ELEVATOR_MINUTES, error, error_size)) {
                return 0;
            }
            add_step(route, ROUTE_STEP_ELEVATOR, stop->name, stop->name, next_level->level, ELEVATOR_MINUTES);
            leave = next_level->minute;
            i += 2;
        } else {
            int minutes = stop->type == ROUTE_STEP_SHOP ? SHOP_MINUTES : DELIVERY_MINUTES;
            add_step(route, stop->type, stop->name, stop->name, stop->level, minutes);
            leave = stop->minute + minutes;
            i++;
        }
        here = stop->name;
    }
    return 1;
}

/* Groups the stops (already in order, one route after another) into routes */
static int make_routes(const Stop *stops, int n, const SubOrder *orders, int order_count,
                       const Robot *robots, int robot_count, Route **routes, int *count,
                       char *error, int error_size)
{
    int n_routes = 0;

    for (int k = 0; k < n; k++) {
        if (k == 0 || !same_route(&stops[k], &stops[k - 1])) {
            n_routes++;
        }
    }
    Route *list = calloc((size_t) n_routes, sizeof(Route));    /* steps = NULL, n_steps = 0 */
    if (list == NULL) {
        set_error(error, error_size, "not enough memory");
        return 0;
    }

    int r = -1;
    int i = 0;
    while (i < n) {
        int first = i;                                      /* first stop of the route */
        while (i < n && same_route(&stops[i], &stops[first])) {
            i++;
        }
        r++;
        const SubOrder *sub = find_sub_order(orders, order_count, stops[first].order_id,
                                             stops[first].sub_order_id);
        const Robot *robot = find_robot(robots, robot_count, sub->robot_id);   /* checked before */
        Route *route = &list[r];
        strcpy(route->order_id, sub->order_id);
        route->sub_order_id = sub->sub_order_id;
        strcpy(route->robot_id, robot->id);
        strcpy(route->station_id, robot->station_id);
        if (!build_steps(route, &stops[first], i - first, sub, error, error_size)) {
            free_routes(list, n_routes);
            return 0;
        }
    }
    *routes = list;
    *count = n_routes;
    return 1;
}

int load_routes(const char *path, const SubOrder *orders, int order_count,
                const Robot *robots, int robot_count,
                Route **routes, int *count, char *error, int error_size)
{
    Stop *stops = NULL;
    int n = 0;
    FILE *f;
    int ok;

    if (routes != NULL) {
        *routes = NULL;
    }
    if (count != NULL) {
        *count = 0;
    }
    if (error != NULL && error_size > 0) {
        error[0] = '\0';
    }
    if (path == NULL || routes == NULL || count == NULL) {
        set_error(error, error_size, "missing argument");
        return 0;
    }
    if (orders == NULL || order_count <= 0) {
        set_error(error, error_size, "load the orders first (USAC05)");
        return 0;
    }
    if (robots == NULL || robot_count <= 0) {
        set_error(error, error_size, "load the robots first (USAC04)");
        return 0;
    }

    f = fopen(path, "r");
    if (f == NULL) {
        set_error(error, error_size, "cannot open the file %s", path);
        return 0;
    }
    ok = read_stops(f, orders, order_count, robots, robot_count, &stops, &n, error, error_size);
    fclose(f);

    ok = ok && make_routes(stops, n, orders, order_count, robots, robot_count, routes, count,
                           error, error_size);
    free(stops);                                            /* the stops are only needed here */
    return ok;
}

void free_routes(Route *routes, int count)
{
    if (routes == NULL) {
        return;
    }
    for (int i = 0; i < count; i++) {
        free(routes[i].steps);
    }
    free(routes);
}

/* ---------- console ---------- */

const char *route_step_name(RouteStepType type)
{
    switch (type) {
    case ROUTE_STEP_MOVE:     return "Move";
    case ROUTE_STEP_SHOP:     return "Shop";
    case ROUTE_STEP_ELEVATOR: return "Elevator";
    case ROUTE_STEP_DELIVERY: return "Delivery";
    }
    return "Unknown";
}

void print_routes(FILE *out, const Route *routes, int count)
{
    if (out == NULL || routes == NULL) {
        return;
    }
    for (int i = 0; i < count; i++) {
        const Route *r = &routes[i];
        fprintf(out, "Order %s, sub-order %d, robot %s (%d steps)\n", r->order_id, r->sub_order_id,
                r->robot_id, r->n_steps);
        for (int k = 0; k < r->n_steps; k++) {
            const RouteStep *s = &r->steps[k];
            fprintf(out, "  %2d. ", k + 1);
            if (s->type == ROUTE_STEP_MOVE) {
                fprintf(out, "Move %s -> %s (level %g)", s->from, s->to, s->level);
            } else if (s->type == ROUTE_STEP_ELEVATOR) {
                fprintf(out, "Elevator %s to level %g", s->to, s->level);
            } else {
                fprintf(out, "%s %s", route_step_name(s->type), s->to);
            }
            fprintf(out, ", %d min\n", s->minutes);
        }
    }
}

/* Asks the path; Enter (or only spaces) uses the default path. 0 if the input ends */
static int read_path(FILE *in, FILE *out, char *path, int size)
{
    char line[ROUTES_LINE_SIZE];

    for (;;) {
        fputs("Path of export-route.csv [" ROUTES_DEFAULT_PATH "]: ", out);
        if (fgets(line, sizeof(line), in) == NULL) {
            return 0;
        }
        if (strchr(line, '\n') == NULL && !feof(in)) {      /* §5.2.3: refuse and ask again */
            int c;
            while ((c = fgetc(in)) != EOF && c != '\n') {
            }
            fputs("Invalid path: too long.\n", out);
            continue;
        }
        csv_strip_eol(line);
        trim_string(line);                                  /* Sprint 2 */
        const char *chosen = line[0] == '\0' ? ROUTES_DEFAULT_PATH : line;
        if (strlen(chosen) >= (size_t) size) {
            fputs("Invalid path: too long.\n", out);
            continue;
        }
        strcpy(path, chosen);
        return 1;
    }
}

int import_routes_from_console(FILE *in, FILE *out, const SubOrder *orders, int order_count,
                               const Robot *robots, int robot_count, Route **routes, int *count)
{
    char path[ROUTES_LINE_SIZE];
    char error[200];
    Route *loaded = NULL;
    int loaded_count = 0;

    if (in == NULL || out == NULL || routes == NULL || count == NULL) {
        return 0;
    }
    if (!read_path(in, out, path, sizeof(path))) {
        return 0;
    }
    if (!load_routes(path, orders, order_count, robots, robot_count, &loaded, &loaded_count,
                     error, sizeof(error))) {
        fprintf(out, "The file was rejected: %s\n", error);
        return 0;
    }
    if (*routes != NULL) {
        fprintf(out, "The %d route(s) loaded before are replaced.\n", *count);
    }
    free_routes(*routes, *count);
    *routes = loaded;
    *count = loaded_count;
    fprintf(out, "Routes loaded: %d\n", *count);
    print_routes(out, *routes, *count);
    return 1;
}
