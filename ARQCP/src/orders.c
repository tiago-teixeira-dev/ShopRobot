#include <ctype.h>
#include <stdarg.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "asm.h"
#include "csv_line.h"
#include "orders.h"

/* USAC05 - Import of export-orders-robot.csv - João Teixeira */

#define FIRST_SIZE 8
#define MAX_SUB_ORDER_DIGITS 9      /* 999999999 still fits in an int */

static const char *FIELD_NAMES[ORDERS_FIELDS] = {
    "order id", "sub-order id", "start time", "delivery time", "robot id", "customer name", "customer email"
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

/* 1 if the order id has only letters and digits (forum d=8354: the client has no fixed pattern) */
static int valid_order_id(const char *id)
{
    for (; *id != '\0'; id++) {
        if (!isalnum((unsigned char) *id)) {
            return 0;
        }
    }
    return 1;
}

/* Reads a whole number greater than 0 with at most 9 digits; 0 if the text is not one */
static int parse_sub_order_id(const char *s, int *value)
{
    int n = 0;
    int digits = 0;

    for (; *s != '\0'; s++) {
        if (!isdigit((unsigned char) *s) || ++digits > MAX_SUB_ORDER_DIGITS) {
            return 0;
        }
        n = n * 10 + (*s - '0');
    }
    *value = n;
    return n > 0;
}

/* Number of the two digits at s[0] and s[1] */
static int two_digits(const char *s)
{
    return (s[0] - '0') * 10 + (s[1] - '0');
}

/* 1 if the text has the shape YYYY-MM-DD HH:MM (USLP18, CsvExportWriter) */
static int time_shape(const char *t)
{
    static const char SHAPE[] = "9999-99-99 99:99";

    if (strlen(t) != sizeof(SHAPE) - 1) {
        return 0;
    }
    for (int i = 0; SHAPE[i] != '\0'; i++) {
        if (SHAPE[i] == '9' ? !isdigit((unsigned char) t[i]) : t[i] != SHAPE[i]) {
            return 0;
        }
    }
    return 1;
}

/* 1 if the date and time of a text with the right shape exist (also 29 February of a leap year) */
static int time_exists(const char *t)
{
    static const int DAYS[12] = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
    int year = two_digits(t) * 100 + two_digits(t + 2);
    int month = two_digits(t + 5);
    int day = two_digits(t + 8);
    int hour = two_digits(t + 11);
    int minute = two_digits(t + 14);
    int leap = (year % 4 == 0 && year % 100 != 0) || year % 400 == 0;

    if (month < 1 || month > 12 || hour > 23 || minute > 59) {
        return 0;
    }
    int days = DAYS[month - 1] + (month == 2 && leap);
    return day >= 1 && day <= days;
}

/* NULL if the time is right, else the problem */
static const char *check_time(const char *t, const char *name, char *problem, int size)
{
    if (!time_shape(t)) {
        snprintf(problem, (size_t) size, "%s must be YYYY-MM-DD HH:MM", name);
        return problem;
    }
    if (!time_exists(t)) {
        snprintf(problem, (size_t) size, "%s is not a valid date and time", name);
        return problem;
    }
    return NULL;
}

/* 1 if the email has one @ with text on both sides and no spaces */
static int valid_email(const char *email)
{
    const char *at = strchr(email, '@');

    return at != NULL && at != email && at[1] != '\0' && strchr(at + 1, '@') == NULL
        && strchr(email, ' ') == NULL;
}

/* 1 if the robot was loaded by USAC04 (AC3: the robot has to be registered in the system) */
static int robot_registered(const Robot *robots, int robot_count, const char *robot_id)
{
    for (int i = 0; i < robot_count; i++) {
        if (strcmp(robots[i].id, robot_id) == 0) {
            return 1;
        }
    }
    return 0;
}

/* Fills the sub-order from one line; NULL if it is right, else the problem */
static const char *parse_line(char *line, const Robot *robots, int robot_count, SubOrder *sub,
                              char *problem, int size)
{
    char *f[ORDERS_FIELDS];
    const char *bad;

    if (csv_split(line, ';', f, ORDERS_FIELDS) != ORDERS_FIELDS) {
        return "wrong number of fields (7 expected)";
    }
    for (int i = 0; i < ORDERS_FIELDS; i++) {
        trim_string(f[i]);
        if (f[i][0] == '\0') {
            snprintf(problem, (size_t) size, "empty %s", FIELD_NAMES[i]);
            return problem;
        }
    }
    if (strlen(f[0]) >= ORDER_ID_SIZE) {
        return "order id too long (15 characters at most)";
    }
    if (!valid_order_id(f[0])) {
        return "order id must have only letters and digits";
    }
    if (!parse_sub_order_id(f[1], &sub->sub_order_id)) {
        return "sub-order id must be a whole number greater than 0";
    }
    if ((bad = check_time(f[2], "start time", problem, size)) != NULL) {
        return bad;
    }
    if ((bad = check_time(f[3], "delivery time", problem, size)) != NULL) {
        return bad;
    }
    if (strlen(f[4]) >= ROBOT_ID_SIZE || !robot_registered(robots, robot_count, f[4])) {
        snprintf(problem, (size_t) size, "robot %.20s is not registered", f[4]);
        return problem;
    }
    if (strlen(f[5]) >= CUSTOMER_TEXT_SIZE) {
        return "customer name too long (63 characters at most)";
    }
    if (strlen(f[6]) >= CUSTOMER_TEXT_SIZE) {
        return "customer email too long (63 characters at most)";
    }
    if (!valid_email(f[6])) {
        return "invalid customer email";
    }
    strcpy(sub->order_id, f[0]);
    strcpy(sub->start_time, f[2]);
    strcpy(sub->delivery_time, f[3]);
    strcpy(sub->robot_id, f[4]);
    strcpy(sub->customer_name, f[5]);
    strcpy(sub->customer_email, f[6]);
    return NULL;
}

/* Reads the header and the sub-orders into a dynamic array; 0 on the first wrong line */
static int read_rows(FILE *f, const Robot *robots, int robot_count, SubOrder **list, int *n,
                     char *error, int error_size)
{
    char line[ORDERS_LINE_SIZE];
    char problem[96];
    int capacity = 0;
    int line_no = 0;

    while (fgets(line, sizeof(line), f) != NULL) {
        line_no++;
        if (strchr(line, '\n') == NULL && !feof(f)) {
            set_error(error, error_size, "line %d: the line is too long (%d characters at most)",
                      line_no, ORDERS_LINE_SIZE - 2);
            return 0;
        }
        csv_strip_eol(line);
        if (line_no == 1) {
            if (strcmp(line, ORDERS_HEADER) != 0) {
                set_error(error, error_size, "line 1: wrong header (expected \"%s\")", ORDERS_HEADER);
                return 0;
            }
            continue;
        }

        if (*n == capacity) {
            int bigger = capacity == 0 ? FIRST_SIZE : capacity * 2;
            SubOrder *grown = realloc(*list, (size_t) bigger * sizeof(SubOrder));
            if (grown == NULL) {
                set_error(error, error_size, "not enough memory");
                return 0;
            }
            *list = grown;
            capacity = bigger;
        }
        SubOrder *sub = &(*list)[*n];
        const char *bad = parse_line(line, robots, robot_count, sub, problem, sizeof(problem));
        if (bad != NULL) {
            set_error(error, error_size, "line %d: %s", line_no, bad);
            return 0;
        }
        for (int i = 0; i < *n; i++) {
            if ((*list)[i].sub_order_id == sub->sub_order_id && strcmp((*list)[i].order_id, sub->order_id) == 0) {
                set_error(error, error_size, "line %d: repeated sub-order %d of order %s", line_no,
                          sub->sub_order_id, sub->order_id);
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
        set_error(error, error_size, "the file has no sub-orders");
        return 0;
    }
    return 1;
}

int load_orders(const char *path, const Robot *robots, int robot_count,
                SubOrder **orders, int *count, char *error, int error_size)
{
    SubOrder *list = NULL;
    int n = 0;
    FILE *f;
    int ok;

    if (orders != NULL) {
        *orders = NULL;
    }
    if (count != NULL) {
        *count = 0;
    }
    if (error != NULL && error_size > 0) {
        error[0] = '\0';
    }
    if (path == NULL || orders == NULL || count == NULL) {
        set_error(error, error_size, "missing argument");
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
    ok = read_rows(f, robots, robot_count, &list, &n, error, error_size);
    fclose(f);

    if (!ok) {
        free(list);
        return 0;
    }
    *orders = list;
    *count = n;
    return 1;
}

void free_orders(SubOrder *orders)
{
    free(orders);
}

/* 1 if the order of orders[i] already appears before position i */
static int seen_before(const SubOrder *orders, int i)
{
    for (int j = 0; j < i; j++) {
        if (strcmp(orders[j].order_id, orders[i].order_id) == 0) {
            return 1;
        }
    }
    return 0;
}

int count_orders(const SubOrder *orders, int count)
{
    int different = 0;

    if (orders == NULL) {
        return 0;
    }
    for (int i = 0; i < count; i++) {
        if (!seen_before(orders, i)) {
            different++;
        }
    }
    return different;
}

void print_orders(FILE *out, const SubOrder *orders, int count)
{
    int n_orders = count_orders(orders, count);

    fprintf(out, "%d %s, %d %s\n", n_orders, n_orders == 1 ? "order" : "orders", count,
            count == 1 ? "sub-order" : "sub-orders");
    /* One block per order, in the order of the file; its sub-orders may be anywhere in the file */
    for (int i = 0; i < count; i++) {
        if (seen_before(orders, i)) {
            continue;
        }
        fprintf(out, "Order %s\n", orders[i].order_id);
        fprintf(out, "  sub-order | robot   | start            | delivery         | customer\n");
        for (int j = i; j < count; j++) {
            if (strcmp(orders[j].order_id, orders[i].order_id) == 0) {
                fprintf(out, "  %-9d | %-7s | %s | %s | %s <%s>\n", orders[j].sub_order_id, orders[j].robot_id,
                        orders[j].start_time, orders[j].delivery_time, orders[j].customer_name,
                        orders[j].customer_email);
            }
        }
    }
}

/* Asks the path; Enter uses the default path (forum d=8467). 0 if the input ends */
static int read_path(FILE *in, FILE *out, char *path, int size)
{
    char line[ORDERS_LINE_SIZE];

    for (;;) {
        fputs("Path of export-orders-robot.csv [" ORDERS_DEFAULT_PATH "]: ", out);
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
        const char *chosen = length == 0 ? ORDERS_DEFAULT_PATH : start;
        if (strlen(chosen) >= (size_t) size) {
            fputs("Invalid path: too long.\n", out);
            continue;
        }
        strcpy(path, chosen);
        return 1;
    }
}

int import_orders_from_console(FILE *in, FILE *out, const Robot *robots, int robot_count,
                               SubOrder **orders, int *count)
{
    char path[ORDERS_LINE_SIZE];
    char error[160];
    SubOrder *loaded = NULL;
    int loaded_count = 0;

    if (in == NULL || out == NULL || orders == NULL || count == NULL) {
        return 0;
    }
    if (!read_path(in, out, path, sizeof(path))) {
        return 0;
    }
    if (!load_orders(path, robots, robot_count, &loaded, &loaded_count, error, sizeof(error))) {
        fprintf(out, "The file was rejected: %s\n", error);
        return 0;
    }
    if (*orders != NULL) {
        fprintf(out, "The %d sub-order(s) loaded before are replaced.\n", *count);
    }
    free_orders(*orders);
    *orders = loaded;
    *count = loaded_count;
    print_orders(out, *orders, *count);
    return 1;
}
