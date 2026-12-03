#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "asm.h"
#include "unity.h"
#include "../src/csv_line.h"
#include "../src/stations.h"

/* USAC03 - unit tests of the import of export-stations.csv - João Teixeira */

#define TEST_FILE "test_stations_tmp.csv"
#define HEADER "station_id;name;level;longitude;latitude;max_capacity\n"

/* The sample file of the CSV contract of USLP18 (doc/USLP18/samples/export-stations.csv) */
#define SAMPLE HEADER \
    "S001;Station North;0;-8.65600000;41.18000000;10\n" \
    "S002;Station South;1;-8.65300000;41.18200000;8\n"

/* Writes the text of a test file in the working folder */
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

/* Loads TEST_FILE and checks that the whole file was rejected with a message that has the text */
static void assert_rejected(const char *content, const char *message_part)
{
    Station *stations = NULL;
    int count = -1;
    char error[128] = "";

    write_file(content);
    TEST_ASSERT_EQUAL_INT(0, load_stations(TEST_FILE, &stations, &count, error, sizeof(error)));
    TEST_ASSERT_NULL(stations);
    TEST_ASSERT_EQUAL_INT(0, count);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(error, message_part), error);
    remove(TEST_FILE);
}

/* Text of a whole stream, from its start */
static void read_all(FILE *f, char *out, size_t size)
{
    rewind(f);
    size_t n = fread(out, 1, size - 1, f);
    out[n] = '\0';
}

/* AC1 - every line of the file becomes a station with its six values */
void test_stations_valid_file_loads_every_station(void)
{
    Station *stations = NULL;
    int count = 0;
    char error[128] = "";

    write_file(SAMPLE);
    TEST_ASSERT_EQUAL_INT(1, load_stations(TEST_FILE, &stations, &count, error, sizeof(error)));
    TEST_ASSERT_EQUAL_INT(2, count);
    TEST_ASSERT_EQUAL_STRING("S001", stations[0].id);
    TEST_ASSERT_EQUAL_STRING("Station North", stations[0].name);
    TEST_ASSERT_TRUE(near(stations[0].level, 0));
    TEST_ASSERT_TRUE(near(stations[0].longitude, -8.656));
    TEST_ASSERT_TRUE(near(stations[0].latitude, 41.18));
    TEST_ASSERT_EQUAL_INT(10, stations[0].max_capacity);
    TEST_ASSERT_EQUAL_STRING("S002", stations[1].id);
    TEST_ASSERT_EQUAL_STRING("Station South", stations[1].name);
    TEST_ASSERT_TRUE(near(stations[1].level, 1));
    TEST_ASSERT_TRUE(near(stations[1].longitude, -8.653));
    TEST_ASSERT_TRUE(near(stations[1].latitude, 41.182));
    TEST_ASSERT_EQUAL_INT(8, stations[1].max_capacity);
    free_stations(stations);
    remove(TEST_FILE);
}

/* AC1 - the level is written without useless zeros by USLP18, so it can be negative or a decimal */
void test_stations_level_may_be_negative_or_a_decimal(void)
{
    Station *stations = NULL;
    int count = 0;
    char error[128] = "";

    write_file(HEADER "S001;Garage;-1;-8.65;41.18;6\n" "S002;Mezzanine;0.5;-8.65;41.18;12\n");
    TEST_ASSERT_EQUAL_INT(1, load_stations(TEST_FILE, &stations, &count, error, sizeof(error)));
    TEST_ASSERT_EQUAL_INT(2, count);
    TEST_ASSERT_TRUE(near(stations[0].level, -1));
    TEST_ASSERT_TRUE(near(stations[1].level, 0.5));
    free_stations(stations);
    remove(TEST_FILE);
}

/* The name is cleaned with trim_string (Sprint 2): no spaces at the ends, one space between words */
void test_stations_name_is_cleaned_with_trim_string(void)
{
    Station *stations = NULL;
    int count = 0;
    char error[128] = "";

    write_file(HEADER "S001;  Station   East ;0;-8.65;41.18;8\n");
    TEST_ASSERT_EQUAL_INT(1, load_stations(TEST_FILE, &stations, &count, error, sizeof(error)));
    TEST_ASSERT_EQUAL_STRING("Station East", stations[0].name);
    free_stations(stations);
    remove(TEST_FILE);
}

/* A file written on Windows (lines end with \r\n) and a last line without line break are accepted */
void test_stations_crlf_lines_and_last_line_without_line_break_are_accepted(void)
{
    Station *stations = NULL;
    int count = 0;
    char error[128] = "";

    write_file("station_id;name;level;longitude;latitude;max_capacity\r\n"
               "S001;Station North;0;-8.65;41.18;10\r\n"
               "S002;Station South;1;-8.65;41.18;8");
    TEST_ASSERT_EQUAL_INT(1, load_stations(TEST_FILE, &stations, &count, error, sizeof(error)));
    TEST_ASSERT_EQUAL_INT(2, count);
    TEST_ASSERT_EQUAL_STRING("Station South", stations[1].name);
    TEST_ASSERT_EQUAL_INT(8, stations[1].max_capacity);
    free_stations(stations);
    remove(TEST_FILE);
}

/* The array is dynamic: more stations than its first size */
void test_stations_many_stations_grow_the_array(void)
{
    Station *stations = NULL;
    int count = 0;
    char error[128] = "";
    char line[64];

    FILE *f = fopen(TEST_FILE, "wb");
    TEST_ASSERT_NOT_NULL(f);
    fputs(HEADER, f);
    for (int i = 1; i <= 40; i++) {
        snprintf(line, sizeof(line), "S%03d;Station %d;0;-8.65;41.18;%d\n", i, i, 6 + 2 * (i % 4));
        fputs(line, f);
    }
    fclose(f);

    TEST_ASSERT_EQUAL_INT(1, load_stations(TEST_FILE, &stations, &count, error, sizeof(error)));
    TEST_ASSERT_EQUAL_INT(40, count);
    TEST_ASSERT_EQUAL_STRING("S001", stations[0].id);
    TEST_ASSERT_EQUAL_STRING("S040", stations[39].id);
    TEST_ASSERT_EQUAL_STRING("Station 40", stations[39].name);
    free_stations(stations);
    remove(TEST_FILE);
}

/* AC1 - the list of the stations is shown */
void test_stations_print_lists_every_station(void)
{
    Station stations[2] = {
        {"S001", "Station North", 0, -8.656, 41.18, 10},
        {"S002", "Station South", 1, -8.653, 41.182, 8}
    };
    char text[512];
    FILE *out = tmpfile();

    TEST_ASSERT_NOT_NULL(out);
    print_stations(out, stations, 2);
    read_all(out, text, sizeof(text));
    fclose(out);

    TEST_ASSERT_NOT_NULL(strstr(text, "2 stations"));
    TEST_ASSERT_NOT_NULL(strstr(text, "S001"));
    TEST_ASSERT_NOT_NULL(strstr(text, "Station North"));
    TEST_ASSERT_NOT_NULL(strstr(text, "S002"));
    TEST_ASSERT_NOT_NULL(strstr(text, "Station South"));
    TEST_ASSERT_NOT_NULL(strstr(text, "-8.65600000"));
    TEST_ASSERT_NOT_NULL(strstr(text, "41.18200000"));
}

/* AC2 - the header must be exactly the one of the contract */
void test_stations_wrong_header_rejects_the_file(void)
{
    assert_rejected("id;name;level;longitude;latitude;max_capacity\n"
                    "S001;Station North;0;-8.65;41.18;10\n", "line 1");
}

/* AC2 - a file that does not exist, an empty file and a file without stations are rejected */
void test_stations_missing_empty_or_header_only_file_is_rejected(void)
{
    Station *stations = NULL;
    int count = -1;
    char error[128] = "";

    remove(TEST_FILE);
    TEST_ASSERT_EQUAL_INT(0, load_stations(TEST_FILE, &stations, &count, error, sizeof(error)));
    TEST_ASSERT_NOT_NULL(strstr(error, "cannot open"));

    assert_rejected("", "empty");
    assert_rejected(HEADER, "no stations");
}

/* AC2 - six values in every line: fewer or more rejects the file, and the message has the line */
void test_stations_wrong_number_of_fields_rejects_the_file(void)
{
    assert_rejected(HEADER "S001;Station North;0;-8.65;41.18;10\n" "S002;Station South;1;-8.65;41.18\n",
                    "line 3");
    assert_rejected(HEADER "S001;Station North;0;-8.65;41.18;10;extra\n", "line 2");
    assert_rejected(HEADER "S001;Station North;0;-8.65;41.18;10\n" "\n", "line 3");
}

/* AC2 - the level, the coordinates and the capacity must be numbers */
void test_stations_value_that_is_not_a_number_rejects_the_file(void)
{
    assert_rejected(HEADER "S001;Station North;ground;-8.65;41.18;10\n", "level");
    assert_rejected(HEADER "S001;Station North;0;west;41.18;10\n", "longitude");
    assert_rejected(HEADER "S001;Station North;0;-8.65;;10\n", "latitude");
    assert_rejected(HEADER "S001;Station North;0;-8.65;41.18;ten\n", "capacity");
    assert_rejected(HEADER "S001;Station North;0;-8.65;41.18;8.5\n", "capacity");
    assert_rejected(HEADER "S001;Station North;1e3;-8.65;41.18;10\n", "level");
    assert_rejected(HEADER "S001;Station North;0;-8.65;41.18;10x\n", "capacity");
}

/* AC2 - semantic validation (forum): the capacity is an even number from 6 to 12, as in USLP14 */
void test_stations_capacity_outside_the_rule_of_uslp14_rejects_the_file(void)
{
    assert_rejected(HEADER "S001;Station North;0;-8.65;41.18;7\n", "capacity must be an even number from 6 to 12");
    assert_rejected(HEADER "S001;Station North;0;-8.65;41.18;4\n", "capacity must be an even number from 6 to 12");
    assert_rejected(HEADER "S001;Station North;0;-8.65;41.18;14\n", "capacity must be an even number from 6 to 12");
    assert_rejected(HEADER "S001;Station North;0;-8.65;41.18;11\n", "capacity must be an even number from 6 to 12");
}

/* AC2 - semantic validation (forum): the id is "S" and three digits, as in USLP14 */
void test_stations_id_outside_the_rule_of_uslp14_rejects_the_file(void)
{
    assert_rejected(HEADER "A001;Station North;0;-8.65;41.18;10\n", "station id must be S and three digits");
    assert_rejected(HEADER "s001;Station North;0;-8.65;41.18;10\n", "station id must be S and three digits");
    assert_rejected(HEADER "S1;Station North;0;-8.65;41.18;10\n", "station id must be S and three digits");
    assert_rejected(HEADER "S0001;Station North;0;-8.65;41.18;10\n", "station id must be S and three digits");
    assert_rejected(HEADER "S00A;Station North;0;-8.65;41.18;10\n", "station id must be S and three digits");
}

/* AC2 - the name is unique (USLP14), ignoring upper and lower case */
void test_stations_repeated_name_rejects_the_file(void)
{
    assert_rejected(SAMPLE "S003;station NORTH;0;-8.65;41.18;8\n", "repeated station name");
}

/* AC2 - values that are numbers but cannot be a place or a capacity */
void test_stations_value_out_of_range_rejects_the_file(void)
{
    assert_rejected(HEADER "S001;Station North;0;-180.5;41.18;10\n", "longitude");
    assert_rejected(HEADER "S001;Station North;0;181;41.18;10\n", "longitude");
    assert_rejected(HEADER "S001;Station North;0;-8.65;90.1;10\n", "latitude");
    assert_rejected(HEADER "S001;Station North;0;-8.65;-91;10\n", "latitude");
    assert_rejected(HEADER "S001;Station North;0;-8.65;41.18;0\n", "capacity");
    assert_rejected(HEADER "S001;Station North;0;-8.65;41.18;-3\n", "capacity");
    assert_rejected(HEADER "S001;Station North;0;-8.65;41.18;99999999999\n", "capacity");
}

/* AC2 - id and name are required */
void test_stations_empty_id_or_name_rejects_the_file(void)
{
    assert_rejected(HEADER ";Station North;0;-8.65;41.18;10\n", "station id");
    assert_rejected(HEADER "S001;;0;-8.65;41.18;10\n", "station name");
    assert_rejected(HEADER "S001;   ;0;-8.65;41.18;10\n", "station name");
}

/* AC2 - texts that do not fit in the station */
void test_stations_id_or_name_too_long_rejects_the_file(void)
{
    assert_rejected(HEADER "S0000000000000001;Station North;0;-8.65;41.18;10\n", "station id must be");
    assert_rejected(HEADER "S001;Station with a name that is much too long to be kept in a station of "
                    "the robot control application;0;-8.65;41.18;10\n", "station name");
}

/* AC2 - a station is in the file once */
void test_stations_repeated_id_rejects_the_file(void)
{
    assert_rejected(SAMPLE "S001;Station East;0;-8.65;41.18;8\n", "repeated station id S001");
}

/* AC2 - a line that does not fit in the line buffer is a wrong line, not a cut one */
void test_stations_line_too_long_rejects_the_file(void)
{
    char line[600];

    memset(line, 'x', sizeof(line) - 1);
    line[sizeof(line) - 1] = '\0';
    char content[700];
    snprintf(content, sizeof(content), HEADER "S001;%s;0;-8.65;41.18;10\n", line);
    assert_rejected(content, "too long");
}

/* AC2 - the whole file is rejected: the valid lines before the wrong one are not kept */
void test_stations_valid_lines_before_a_wrong_line_are_not_kept(void)
{
    assert_rejected(SAMPLE "S003;Station East;0;-8.65;41.18;oops\n", "line 4");
}

/* Calls with missing arguments do not crash */
void test_stations_null_arguments_return_0_and_free_stations_accepts_null(void)
{
    Station *stations = NULL;
    int count = 0;
    char error[64];

    TEST_ASSERT_EQUAL_INT(0, load_stations(NULL, &stations, &count, error, sizeof(error)));
    TEST_ASSERT_EQUAL_INT(0, load_stations(TEST_FILE, NULL, &count, error, sizeof(error)));
    TEST_ASSERT_EQUAL_INT(0, load_stations(TEST_FILE, &stations, NULL, error, sizeof(error)));
    write_file("");
    TEST_ASSERT_EQUAL_INT(0, load_stations(TEST_FILE, &stations, &count, NULL, 0));
    remove(TEST_FILE);
    free_stations(NULL);
}

/* The console option: the path is typed, the file is imported and the list is shown */
void test_stations_console_imports_and_lists_the_stations(void)
{
    Station *stations = NULL;
    int count = 0;
    char text[1024];
    FILE *in = tmpfile();
    FILE *out = tmpfile();

    TEST_ASSERT_NOT_NULL(in);
    TEST_ASSERT_NOT_NULL(out);
    write_file(SAMPLE);
    fputs(TEST_FILE "\n", in);
    rewind(in);

    TEST_ASSERT_EQUAL_INT(1, import_stations_from_console(in, out, &stations, &count));
    TEST_ASSERT_EQUAL_INT(2, count);
    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL(strstr(text, "Station North"));
    TEST_ASSERT_NOT_NULL(strstr(text, "Station South"));
    free_stations(stations);
    fclose(in);
    fclose(out);
    remove(TEST_FILE);
}

/* Console input refuses an empty path and asks again */
void test_stations_console_refuses_an_empty_path_and_asks_again(void)
{
    Station *stations = NULL;
    int count = 0;
    char text[1024];
    FILE *in = tmpfile();
    FILE *out = tmpfile();

    TEST_ASSERT_NOT_NULL(in);
    TEST_ASSERT_NOT_NULL(out);
    write_file(SAMPLE);
    fputs("\n   \n" TEST_FILE "\n", in);
    rewind(in);

    TEST_ASSERT_EQUAL_INT(1, import_stations_from_console(in, out, &stations, &count));
    TEST_ASSERT_EQUAL_INT(2, count);
    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL(strstr(text, "Invalid path"));
    free_stations(stations);
    fclose(in);
    fclose(out);
    remove(TEST_FILE);
}

/* Forum: each file is a scenario, so a new file replaces the stations loaded before */
void test_stations_console_new_file_replaces_the_loaded_stations(void)
{
    Station *stations = NULL;
    int count = 0;
    char text[2048];
    FILE *in = tmpfile();
    FILE *out = tmpfile();

    TEST_ASSERT_NOT_NULL(in);
    TEST_ASSERT_NOT_NULL(out);
    write_file(SAMPLE);
    fputs(TEST_FILE "\n", in);
    rewind(in);
    TEST_ASSERT_EQUAL_INT(1, import_stations_from_console(in, out, &stations, &count));
    TEST_ASSERT_EQUAL_INT(2, count);
    fclose(in);

    in = tmpfile();
    TEST_ASSERT_NOT_NULL(in);
    write_file(HEADER "S007;Station East;-1;-8.65;41.18;12\n");
    fputs(TEST_FILE "\n", in);
    rewind(in);
    TEST_ASSERT_EQUAL_INT(1, import_stations_from_console(in, out, &stations, &count));
    TEST_ASSERT_EQUAL_INT(1, count);
    TEST_ASSERT_EQUAL_STRING("S007", stations[0].id);
    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL(strstr(text, "replaced"));
    free_stations(stations);
    fclose(in);
    fclose(out);
    remove(TEST_FILE);
}

/* A rejected file does not change the stations loaded before */
void test_stations_console_rejected_file_keeps_the_loaded_stations(void)
{
    Station *stations = NULL;
    int count = 0;
    FILE *in = tmpfile();
    FILE *out = tmpfile();

    TEST_ASSERT_NOT_NULL(in);
    TEST_ASSERT_NOT_NULL(out);
    write_file(SAMPLE);
    fputs(TEST_FILE "\n", in);
    rewind(in);
    TEST_ASSERT_EQUAL_INT(1, import_stations_from_console(in, out, &stations, &count));
    fclose(in);

    in = tmpfile();
    TEST_ASSERT_NOT_NULL(in);
    write_file(HEADER "S007;Station East;0;-8.65;41.18;7\n");
    fputs(TEST_FILE "\n", in);
    rewind(in);
    TEST_ASSERT_EQUAL_INT(0, import_stations_from_console(in, out, &stations, &count));
    TEST_ASSERT_EQUAL_INT(2, count);
    TEST_ASSERT_EQUAL_STRING("S001", stations[0].id);
    TEST_ASSERT_EQUAL_STRING("S002", stations[1].id);
    free_stations(stations);
    fclose(in);
    fclose(out);
    remove(TEST_FILE);
}

/* A wrong file is rejected and the message is shown; nothing is returned */
void test_stations_console_shows_the_error_of_a_wrong_file(void)
{
    Station *stations = NULL;
    int count = 0;
    char text[1024];
    FILE *in = tmpfile();
    FILE *out = tmpfile();

    TEST_ASSERT_NOT_NULL(in);
    TEST_ASSERT_NOT_NULL(out);
    write_file(HEADER "S001;Station North;0;-8.65;41.18;oops\n");
    fputs(TEST_FILE "\n", in);
    rewind(in);

    TEST_ASSERT_EQUAL_INT(0, import_stations_from_console(in, out, &stations, &count));
    TEST_ASSERT_NULL(stations);
    TEST_ASSERT_EQUAL_INT(0, count);
    read_all(out, text, sizeof(text));
    TEST_ASSERT_NOT_NULL(strstr(text, "rejected"));
    TEST_ASSERT_NOT_NULL(strstr(text, "line 2"));
    fclose(in);
    fclose(out);
    remove(TEST_FILE);
}

/* When the input ends before a path is typed, the option stops */
void test_stations_console_end_of_input_returns_0(void)
{
    Station *stations = NULL;
    int count = 0;
    FILE *in = tmpfile();
    FILE *out = tmpfile();

    TEST_ASSERT_NOT_NULL(in);
    TEST_ASSERT_NOT_NULL(out);
    TEST_ASSERT_EQUAL_INT(0, import_stations_from_console(in, out, &stations, &count));
    TEST_ASSERT_NULL(stations);
    TEST_ASSERT_EQUAL_INT(0, count);
    fclose(in);
    fclose(out);
}

/* The CSV line splitter used by the import (shared with the other imports of the robot control application) */
void test_csv_split_cuts_the_line_at_each_separator(void)
{
    char line[] = "a;bb;;ccc";
    char *fields[6];

    TEST_ASSERT_EQUAL_INT(4, csv_split(line, ';', fields, 6));
    TEST_ASSERT_EQUAL_STRING("a", fields[0]);
    TEST_ASSERT_EQUAL_STRING("bb", fields[1]);
    TEST_ASSERT_EQUAL_STRING("", fields[2]);
    TEST_ASSERT_EQUAL_STRING("ccc", fields[3]);
}

void test_csv_split_more_fields_than_the_maximum_returns_minus_1(void)
{
    char line[] = "a;b;c;d";
    char *fields[3];

    TEST_ASSERT_EQUAL_INT(-1, csv_split(line, ';', fields, 3));
}

void test_csv_split_empty_line_is_one_empty_field(void)
{
    char line[] = "";
    char *fields[3];

    TEST_ASSERT_EQUAL_INT(1, csv_split(line, ';', fields, 3));
    TEST_ASSERT_EQUAL_STRING("", fields[0]);
}

void test_csv_strip_eol_removes_the_line_break(void)
{
    char a[] = "abc\n";
    char b[] = "abc\r\n";
    char c[] = "abc";

    csv_strip_eol(a);
    csv_strip_eol(b);
    csv_strip_eol(c);
    TEST_ASSERT_EQUAL_STRING("abc", a);
    TEST_ASSERT_EQUAL_STRING("abc", b);
    TEST_ASSERT_EQUAL_STRING("abc", c);
}
