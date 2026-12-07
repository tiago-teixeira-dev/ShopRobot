#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "asm.h"
#include "unity.h"
#include "../src/stations.h"
#include "../src/robots.h"

/* USAC04 - tests of the robots import - Carlos Pires */

#ifdef FEATURE_USAC04

#define TEST_FILE "test_robots_tmp.csv"
#define HEADER "robot_id;battery;status;station_id;level;longitude;latitude;max_weight_kg;max_volume_l;cooling\n"

/* Rows of the USLP18 sample */
#define R0002 "R0002;87.00;READY;S001;0;-8.65600000;41.18000000;25.00;80.00;0\n"
#define R0005 "R0005;64.50;READY;S002;1;-8.65300000;41.18200000;25.00;80.00;1\n"
#define SAMPLE HEADER R0002 R0005

/* Stations loaded by USAC03 */
static const Station STATIONS[3] = {
    {"S001", "Station North", 0, -8.656, 41.18, 10},
    {"S002", "Station South", 1, -8.653, 41.182, 8},
    {"S003", "Station East", 0, -8.655, 41.181, 6}
};

/* Writes the test file */
static void write_file(const char *content)
{
    FILE *f = fopen(TEST_FILE, "wb");
    TEST_ASSERT_NOT_NULL(f);
    fputs(content, f);
    fclose(f);
}

static int near(double a, double b)
{
    double d = a - b;
    return d < 1e-9 && d > -1e-9;
}

/* Checks that the file is rejected with the message */
static void assert_rejected(const char *content, const char *message_part)
{
    Robot *robots = NULL;
    int count = -1;
    char error[128] = "";

    write_file(content);
    TEST_ASSERT_EQUAL_INT(0, load_robots(TEST_FILE, STATIONS, 3, &robots, &count, error, sizeof(error)));
    TEST_ASSERT_NULL(robots);
    TEST_ASSERT_EQUAL_INT(0, count);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(error, message_part), error);
    remove(TEST_FILE);
}

/* Checks that the file is loaded with `expected` robots */
static Robot *assert_loaded(const char *content, int expected)
{
    Robot *robots = NULL;
    int count = 0;
    char error[128] = "";

    write_file(content);
    TEST_ASSERT_EQUAL_INT_MESSAGE(1, load_robots(TEST_FILE, STATIONS, 3, &robots, &count, error, sizeof(error)), error);
    TEST_ASSERT_EQUAL_INT(expected, count);
    remove(TEST_FILE);
    return robots;
}

/* Reads the whole stream */
static void read_all(FILE *f, char *out, size_t size)
{
    rewind(f);
    size_t n = fread(out, 1, size - 1, f);
    out[n] = '\0';
}

/* Writes a file with n robots in the station */
static void write_robots_of_station(int n, const char *station)
{
    char line[128];
    FILE *f = fopen(TEST_FILE, "wb");

    TEST_ASSERT_NOT_NULL(f);
    fputs(HEADER, f);
    for (int i = 1; i <= n; i++) {
        snprintf(line, sizeof(line), "R%04d;80.00;READY;%s;0;-8.65;41.18;20.00;60.00;0\n", i, station);
        fputs(line, f);
    }
    fclose(f);
}

/* AC1 - every robot is loaded */
void test_robots_valid_file_loads_every_robot(void)
{
    Robot *robots = assert_loaded(SAMPLE, 2);

    TEST_ASSERT_EQUAL_STRING("R0002", robots[0].id);
    TEST_ASSERT_TRUE(near(robots[0].battery, 87));
    TEST_ASSERT_EQUAL_STRING("READY", robots[0].status);
    TEST_ASSERT_EQUAL_STRING("S001", robots[0].station_id);
    TEST_ASSERT_TRUE(near(robots[0].level, 0));
    TEST_ASSERT_TRUE(near(robots[0].longitude, -8.656));
    TEST_ASSERT_TRUE(near(robots[0].latitude, 41.18));
    TEST_ASSERT_TRUE(near(robots[0].max_weight, 25));
    TEST_ASSERT_TRUE(near(robots[0].max_volume, 80));
    TEST_ASSERT_EQUAL_INT(0, robots[0].cooling);
    TEST_ASSERT_EQUAL_STRING("R0005", robots[1].id);
    TEST_ASSERT_TRUE(near(robots[1].battery, 64.5));
    TEST_ASSERT_EQUAL_STRING("S002", robots[1].station_id);
    TEST_ASSERT_TRUE(near(robots[1].level, 1));
    TEST_ASSERT_EQUAL_INT(1, robots[1].cooling);
    free_robots(robots);
}

/* AC1 - the four states and the limits are accepted */
void test_robots_every_status_and_the_limits_are_accepted(void)
{
    Robot *robots = assert_loaded(HEADER
        "R0001;0;READY;S001;0;-8.65;41.18;30;80;0\n"
        "R0002;100;BUSY;S001;-1;-8.65;41.18;0.5;0.5;1\n"
        "R0003;15.25;CHARGING;S002;0.5;-8.65;41.18;20;60;0\n"
        "R0004;45;MAINTENANCE;S002;1;-8.65;41.18;20;60;0\n", 4);

    TEST_ASSERT_EQUAL_STRING("BUSY", robots[1].status);
    TEST_ASSERT_EQUAL_STRING("CHARGING", robots[2].status);
    TEST_ASSERT_EQUAL_STRING("MAINTENANCE", robots[3].status);
    TEST_ASSERT_TRUE(near(robots[0].battery, 0));
    TEST_ASSERT_TRUE(near(robots[1].battery, 100));
    TEST_ASSERT_TRUE(near(robots[1].level, -1));
    TEST_ASSERT_TRUE(near(robots[2].level, 0.5));
    free_robots(robots);
}

/* Text fields cleaned with trim_string */
void test_robots_text_fields_are_cleaned_with_trim_string(void)
{
    Robot *robots = assert_loaded(HEADER " R0002 ;87.00;  READY ; S001 ;0;-8.65;41.18;25;80;0\n", 1);

    TEST_ASSERT_EQUAL_STRING("R0002", robots[0].id);
    TEST_ASSERT_EQUAL_STRING("READY", robots[0].status);
    TEST_ASSERT_EQUAL_STRING("S001", robots[0].station_id);
    free_robots(robots);
}

/* Windows line breaks are accepted */
void test_robots_crlf_lines_and_last_line_without_line_break_are_accepted(void)
{
    Robot *robots = assert_loaded(
        "robot_id;battery;status;station_id;level;longitude;latitude;max_weight_kg;max_volume_l;cooling\r\n"
        "R0002;87.00;READY;S001;0;-8.65600000;41.18000000;25.00;80.00;0\r\n"
        "R0005;64.50;READY;S002;1;-8.65300000;41.18200000;25.00;80.00;1", 2);

    TEST_ASSERT_EQUAL_INT(0, robots[0].cooling);
    TEST_ASSERT_EQUAL_INT(1, robots[1].cooling);
    free_robots(robots);
}

/* The array grows */
void test_robots_many_robots_grow_the_array(void)
{
    Station big[1] = {{"S001", "Station North", 0, -8.656, 41.18, 12}};
    Robot *robots = NULL;
    int count = 0;
    char error[128] = "";
    char line[128];
    FILE *f = fopen(TEST_FILE, "wb");

    TEST_ASSERT_NOT_NULL(f);
    fputs(HEADER, f);
    for (int i = 1; i <= 12; i++) {
        snprintf(line, sizeof(line), "R%04d;%d;READY;S001;0;-8.65;41.18;20;60;%d\n", i, 50 + i, i % 2);
        fputs(line, f);
    }
    fclose(f);

    TEST_ASSERT_EQUAL_INT_MESSAGE(1, load_robots(TEST_FILE, big, 1, &robots, &count, error, sizeof(error)), error);
    TEST_ASSERT_EQUAL_INT(12, count);
    TEST_ASSERT_EQUAL_STRING("R0001", robots[0].id);
    TEST_ASSERT_EQUAL_STRING("R0012", robots[11].id);
    TEST_ASSERT_TRUE(near(robots[11].battery, 62));
    free_robots(robots);
    remove(TEST_FILE);
}

/* AC1 - the fleet is printed */
void test_robots_print_lists_the_fleet(void)
{
    Robot robots[2] = {
        {"R0002", "S001", "READY", 0, 87, 0, -8.656, 41.18, 25, 80},
        {"R0005", "S002", "CHARGING", 1, 64.5, 1, -8.653, 41.182, 25, 80}
    };
    char text[1024];
    FILE *out = tmpfile();

    TEST_ASSERT_NOT_NULL(out);
    print_robots(out, robots, 2);
    read_all(out, text, sizeof(text));
    fclose(out);

    TEST_ASSERT_NOT_NULL(strstr(text, "2 robots"));
    TEST_ASSERT_NOT_NULL(strstr(text, "R0002"));
    TEST_ASSERT_NOT_NULL(strstr(text, "S001"));
    TEST_ASSERT_NOT_NULL(strstr(text, "87.00"));
    TEST_ASSERT_NOT_NULL(strstr(text, "R0005"));
    TEST_ASSERT_NOT_NULL(strstr(text, "CHARGING"));
    TEST_ASSERT_NOT_NULL(strstr(text, "64.50"));
}

/* AC2 - wrong header */
void test_robots_wrong_header_rejects_the_file(void)
{
    assert_rejected("id;battery;status;station_id;level;longitude;latitude;max_weight_kg;max_volume_l;cooling\n"
                    R0002, "line 1");
}

/* AC2 - missing, empty or header-only file */
void test_robots_missing_empty_or_header_only_file_is_rejected(void)
{
    Robot *robots = NULL;
    int count = -1;
    char error[128] = "";

    remove(TEST_FILE);
    TEST_ASSERT_EQUAL_INT(0, load_robots(TEST_FILE, STATIONS, 3, &robots, &count, error, sizeof(error)));
    TEST_ASSERT_NOT_NULL(strstr(error, "cannot open"));

    assert_rejected("", "empty");
    assert_rejected(HEADER, "no robots");
}

/* AC2 - wrong number of fields */
void test_robots_wrong_number_of_fields_rejects_the_file(void)
{
    assert_rejected(HEADER "R0002;87.00;READY;S001;0;-8.65;41.18;25.00;80.00\n", "line 2: wrong number of fields");
    assert_rejected(HEADER "R0002;87.00;READY;S001;0;-8.65;41.18;25.00;80.00;0;1\n", "line 2: wrong number of fields");
    assert_rejected(HEADER R0002 "\n" R0005, "line 3: wrong number of fields");
}

/* AC2 - missing data */
void test_robots_empty_field_rejects_the_file(void)
{
    assert_rejected(HEADER ";87.00;READY;S001;0;-8.65;41.18;25;80;0\n", "line 2: empty robot id");
    assert_rejected(HEADER "R0002;;READY;S001;0;-8.65;41.18;25;80;0\n", "line 2: empty battery");
    assert_rejected(HEADER "R0002;87.00;;S001;0;-8.65;41.18;25;80;0\n", "line 2: empty status");
    assert_rejected(HEADER "R0003;54.50;BUSY;;;;;20.00;60.00;0\n", "line 2: empty station id");
    assert_rejected(HEADER "R0002;87.00;READY;S001;;-8.65;41.18;25;80;0\n", "line 2: empty level");
    assert_rejected(HEADER "R0002;87.00;READY;S001;0;-8.65;41.18;25;80;\n", "line 2: empty cooling");
}

/* AC2 - value that is not a number */
void test_robots_value_that_is_not_a_number_rejects_the_file(void)
{
    assert_rejected(HEADER "R0002;abc;READY;S001;0;-8.65;41.18;25;80;0\n", "line 2: battery is not a number");
    assert_rejected(HEADER "R0002;87x;READY;S001;0;-8.65;41.18;25;80;0\n", "line 2: battery is not a number");
    assert_rejected(HEADER "R0002;87;READY;S001;1e3;-8.65;41.18;25;80;0\n", "line 2: level is not a number");
    assert_rejected(HEADER "R0002;87;READY;S001;0;west;41.18;25;80;0\n", "line 2: longitude is not a number");
    assert_rejected(HEADER "R0002;87;READY;S001;0;-8.65;north;25;80;0\n", "line 2: latitude is not a number");
    assert_rejected(HEADER "R0002;87;READY;S001;0;-8.65;41.18;heavy;80;0\n", "line 2: maximum weight is not a number");
    assert_rejected(HEADER "R0002;87;READY;S001;0;-8.65;41.18;25;big;0\n", "line 2: maximum volume is not a number");
}

/* AC2 - value out of range */
void test_robots_value_out_of_range_rejects_the_file(void)
{
    assert_rejected(HEADER "R0002;-1;READY;S001;0;-8.65;41.18;25;80;0\n", "line 2: battery must be from 0 to 100");
    assert_rejected(HEADER "R0002;100.5;READY;S001;0;-8.65;41.18;25;80;0\n", "line 2: battery must be from 0 to 100");
    assert_rejected(HEADER "R0002;87;READY;S001;0;-180.5;41.18;25;80;0\n", "line 2: longitude out of range");
    assert_rejected(HEADER "R0002;87;READY;S001;0;-8.65;90.5;25;80;0\n", "line 2: latitude out of range");
    assert_rejected(HEADER "R0002;87;READY;S001;0;-8.65;41.18;0;80;0\n", "line 2: maximum weight out of range");
    assert_rejected(HEADER "R0002;87;READY;S001;0;-8.65;41.18;30.5;80;0\n", "line 2: maximum weight out of range");
    assert_rejected(HEADER "R0002;87;READY;S001;0;-8.65;41.18;25;0;0\n", "line 2: maximum volume out of range");
    assert_rejected(HEADER "R0002;87;READY;S001;0;-8.65;41.18;25;81;0\n", "line 2: maximum volume out of range");
}

/* AC2 - unknown status or cooling */
void test_robots_unknown_status_or_cooling_rejects_the_file(void)
{
    assert_rejected(HEADER "R0002;87;ready;S001;0;-8.65;41.18;25;80;0\n", "line 2: unknown status ready");
    assert_rejected(HEADER "R0002;87;OFF;S001;0;-8.65;41.18;25;80;0\n", "line 2: unknown status OFF");
    assert_rejected(HEADER "R0002;87;READY;S001;0;-8.65;41.18;25;80;2\n", "line 2: cooling must be 0 or 1");
    assert_rejected(HEADER "R0002;87;READY;S001;0;-8.65;41.18;25;80;yes\n", "line 2: cooling must be 0 or 1");
}

/* AC2 - wrong or repeated robot id */
void test_robots_wrong_or_repeated_id_rejects_the_file(void)
{
    assert_rejected(HEADER "X0002;87;READY;S001;0;-8.65;41.18;25;80;0\n", "line 2: robot id must be R and four digits");
    assert_rejected(HEADER "r0002;87;READY;S001;0;-8.65;41.18;25;80;0\n", "line 2: robot id must be R and four digits");
    assert_rejected(HEADER "R2;87;READY;S001;0;-8.65;41.18;25;80;0\n", "line 2: robot id must be R and four digits");
    assert_rejected(HEADER "R00002;87;READY;S001;0;-8.65;41.18;25;80;0\n", "line 2: robot id must be R and four digits");
    assert_rejected(HEADER "R00A2;87;READY;S001;0;-8.65;41.18;25;80;0\n", "line 2: robot id must be R and four digits");
    assert_rejected(HEADER R0002 R0005 R0002, "line 4: repeated robot id R0002");
}

/* AC3 - station not loaded */
void test_robots_station_not_loaded_rejects_the_file(void)
{
    assert_rejected(HEADER R0002 "R0009;70;READY;S009;0;-8.65;41.18;25;80;0\n", "line 3: station S009 was not loaded");
}

/* AC4 - station over its capacity */
void test_robots_full_station_rejects_the_file(void)
{
    Robot *robots = NULL;
    int count = -1;
    char error[128] = "";

    write_robots_of_station(7, "S003");
    TEST_ASSERT_EQUAL_INT(0, load_robots(TEST_FILE, STATIONS, 3, &robots, &count, error, sizeof(error)));
    TEST_ASSERT_NULL(robots);
    TEST_ASSERT_EQUAL_INT(0, count);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(error, "line 8: station S003 is full (capacity 6)"), error);
    remove(TEST_FILE);
}

/* AC4 - station exactly full */
void test_robots_station_exactly_full_is_accepted(void)
{
    Robot *robots = NULL;
    int count = 0;
    char error[128] = "";

    write_robots_of_station(6, "S003");
    TEST_ASSERT_EQUAL_INT_MESSAGE(1, load_robots(TEST_FILE, STATIONS, 3, &robots, &count, error, sizeof(error)), error);
    TEST_ASSERT_EQUAL_INT(6, count);
    free_robots(robots);
    remove(TEST_FILE);
}

/* No stations loaded */
void test_robots_no_stations_loaded_rejects_the_file(void)
{
    Robot *robots = NULL;
    int count = -1;
    char error[128] = "";

    write_file(SAMPLE);
    TEST_ASSERT_EQUAL_INT(0, load_robots(TEST_FILE, NULL, 0, &robots, &count, error, sizeof(error)));
    TEST_ASSERT_NULL(robots);
    TEST_ASSERT_EQUAL_INT(0, count);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(error, "load the stations first"), error);
    remove(TEST_FILE);
}

/* Line too long */
void test_robots_line_too_long_rejects_the_file(void)
{
    char content[512];

    snprintf(content, sizeof(content), "%sR0002;87.%0250d;READY;S001;0;-8.65;41.18;25;80;0\n", HEADER, 0);
    assert_rejected(content, "line 2: the line is too long");
}

/* AC2 - the whole file is rejected */
void test_robots_valid_lines_before_a_wrong_line_are_not_kept(void)
{
    assert_rejected(HEADER R0002 R0005 "R0007;50;READY;S001;0;-8.65;41.18;25;80;9\n", "line 4");
}

/* NULL arguments */
void test_robots_null_arguments_return_0_and_free_robots_accepts_null(void)
{
    Robot *robots = NULL;
    int count = 0;
    char error[64];

    TEST_ASSERT_EQUAL_INT(0, load_robots(NULL, STATIONS, 3, &robots, &count, error, sizeof(error)));
    TEST_ASSERT_EQUAL_INT(0, load_robots(TEST_FILE, STATIONS, 3, NULL, &count, error, sizeof(error)));
    TEST_ASSERT_EQUAL_INT(0, load_robots(TEST_FILE, STATIONS, 3, &robots, NULL, error, sizeof(error)));
    write_file("");
    TEST_ASSERT_EQUAL_INT(0, load_robots(TEST_FILE, STATIONS, 3, &robots, &count, NULL, 0));
    remove(TEST_FILE);
    free_robots(NULL);
}

/* Console - imports and prints the fleet */
void test_robots_console_imports_and_lists_the_fleet(void)
{
    Robot *robots = NULL;
    int count = 0;
    char text[1024];
    FILE *in = tmpfile();
    FILE *out = tmpfile();

    TEST_ASSERT_NOT_NULL(in);
    TEST_ASSERT_NOT_NULL(out);
    write_file(SAMPLE);
    fputs(TEST_FILE "\n", in);
    rewind(in);

    TEST_ASSERT_EQUAL_INT(1, import_robots_from_console(in, out, STATIONS, 3, &robots, &count));
    TEST_ASSERT_EQUAL_INT(2, count);
    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL(strstr(text, "R0002"));
    TEST_ASSERT_NOT_NULL(strstr(text, "R0005"));
    free_robots(robots);
    fclose(in);
    fclose(out);
    remove(TEST_FILE);
}

/* Console - empty path is asked again */
void test_robots_console_refuses_an_empty_path_and_asks_again(void)
{
    Robot *robots = NULL;
    int count = 0;
    char text[1024];
    FILE *in = tmpfile();
    FILE *out = tmpfile();

    TEST_ASSERT_NOT_NULL(in);
    TEST_ASSERT_NOT_NULL(out);
    write_file(SAMPLE);
    fputs("\n   \n" TEST_FILE "\n", in);
    rewind(in);

    TEST_ASSERT_EQUAL_INT(1, import_robots_from_console(in, out, STATIONS, 3, &robots, &count));
    TEST_ASSERT_EQUAL_INT(2, count);
    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL(strstr(text, "Invalid path"));
    free_robots(robots);
    fclose(in);
    fclose(out);
    remove(TEST_FILE);
}

/* Console - a new file replaces the fleet */
void test_robots_console_new_file_replaces_the_loaded_fleet(void)
{
    Robot *robots = NULL;
    int count = 0;
    char text[2048];
    FILE *in = tmpfile();
    FILE *out = tmpfile();

    TEST_ASSERT_NOT_NULL(in);
    TEST_ASSERT_NOT_NULL(out);
    write_file(SAMPLE);
    fputs(TEST_FILE "\n", in);
    rewind(in);
    TEST_ASSERT_EQUAL_INT(1, import_robots_from_console(in, out, STATIONS, 3, &robots, &count));
    TEST_ASSERT_EQUAL_INT(2, count);
    fclose(in);

    in = tmpfile();
    TEST_ASSERT_NOT_NULL(in);
    write_file(HEADER "R0013;78;READY;S003;0;-8.65;41.18;25;80;0\n");
    fputs(TEST_FILE "\n", in);
    rewind(in);
    TEST_ASSERT_EQUAL_INT(1, import_robots_from_console(in, out, STATIONS, 3, &robots, &count));
    TEST_ASSERT_EQUAL_INT(1, count);
    TEST_ASSERT_EQUAL_STRING("R0013", robots[0].id);
    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL(strstr(text, "The 2 robot(s) loaded before are replaced."));
    free_robots(robots);
    fclose(in);
    fclose(out);
    remove(TEST_FILE);
}

/* Console - a rejected file keeps the fleet */
void test_robots_console_rejected_file_keeps_the_loaded_fleet(void)
{
    Robot *robots = NULL;
    int count = 0;
    char text[2048];
    FILE *in = tmpfile();
    FILE *out = tmpfile();

    TEST_ASSERT_NOT_NULL(in);
    TEST_ASSERT_NOT_NULL(out);
    write_file(SAMPLE);
    fputs(TEST_FILE "\n", in);
    rewind(in);
    TEST_ASSERT_EQUAL_INT(1, import_robots_from_console(in, out, STATIONS, 3, &robots, &count));
    fclose(in);

    in = tmpfile();
    TEST_ASSERT_NOT_NULL(in);
    write_file(HEADER "R0013;78;READY;S009;0;-8.65;41.18;25;80;0\n");
    fputs(TEST_FILE "\n", in);
    rewind(in);
    TEST_ASSERT_EQUAL_INT(0, import_robots_from_console(in, out, STATIONS, 3, &robots, &count));
    TEST_ASSERT_EQUAL_INT(2, count);
    TEST_ASSERT_EQUAL_STRING("R0002", robots[0].id);
    TEST_ASSERT_EQUAL_STRING("R0005", robots[1].id);
    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL(strstr(text, "The file was rejected: line 2: station S009 was not loaded"));
    free_robots(robots);
    fclose(in);
    fclose(out);
    remove(TEST_FILE);
}

/* Console - end of input */
void test_robots_console_end_of_input_returns_0(void)
{
    Robot *robots = NULL;
    int count = 0;
    FILE *in = tmpfile();
    FILE *out = tmpfile();

    TEST_ASSERT_NOT_NULL(in);
    TEST_ASSERT_NOT_NULL(out);
    TEST_ASSERT_EQUAL_INT(0, import_robots_from_console(in, out, STATIONS, 3, &robots, &count));
    TEST_ASSERT_NULL(robots);
    TEST_ASSERT_EQUAL_INT(0, count);
    fclose(in);
    fclose(out);
}

#endif
