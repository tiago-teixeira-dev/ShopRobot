#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "asm.h"
#include "unity.h"
#include "../src/robots.h"
#include "../src/orders.h"

/* USAC05 - tests of the orders import - João Teixeira */

#ifdef FEATURE_USAC05

#define TEST_FILE "test_orders_tmp.csv"
#define HEADER "order_id;sub_order_id;start_time;delivery_time;robot_id;customer_name;customer_email\n"

/* Rows of the USLP18 sample (doc/USLP18/samples/export-orders-robot.csv) */
#define SUB_31 "O0012;31;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana Silva;ana.silva@mail.com\n"
#define SUB_32 "O0012;32;2026-12-05 14:05;2026-12-05 15:00;R0005;Ana Silva;ana.silva@mail.com\n"
#define SUB_33 "O0015;33;2026-12-05 16:20;2026-12-05 17:30;R0003;Rui Costa;rui.costa@mail.com\n"
#define SAMPLE HEADER SUB_31 SUB_32 SUB_33

/* Fleet loaded by USAC04 */
static const Robot ROBOTS[3] = {
    {.id = "R0002", .station_id = "S001", .status = "READY"},
    {.id = "R0003", .station_id = "S001", .status = "BUSY"},
    {.id = "R0005", .station_id = "S002", .status = "READY"}
};

/* Writes the test file */
static void write_file(const char *path, const char *content)
{
    FILE *f = fopen(path, "wb");
    TEST_ASSERT_NOT_NULL(f);
    fputs(content, f);
    fclose(f);
}

/* Checks that the file is rejected with the message and that nothing is kept */
static void assert_rejected(const char *content, const char *message_part)
{
    SubOrder *orders = NULL;
    int count = -1;
    char error[160] = "";

    write_file(TEST_FILE, content);
    TEST_ASSERT_EQUAL_INT(0, load_orders(TEST_FILE, ROBOTS, 3, &orders, &count, error, sizeof(error)));
    TEST_ASSERT_NULL(orders);
    TEST_ASSERT_EQUAL_INT(0, count);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(error, message_part), error);
    remove(TEST_FILE);
}

/* Checks that the file is loaded with `expected` sub-orders */
static SubOrder *assert_loaded(const char *content, int expected)
{
    SubOrder *orders = NULL;
    int count = 0;
    char error[160] = "";

    write_file(TEST_FILE, content);
    TEST_ASSERT_EQUAL_INT_MESSAGE(1, load_orders(TEST_FILE, ROBOTS, 3, &orders, &count, error, sizeof(error)),
                                  error);
    TEST_ASSERT_EQUAL_INT(expected, count);
    remove(TEST_FILE);
    return orders;
}

/* Reads the whole stream */
static void read_all(FILE *f, char *out, size_t size)
{
    rewind(f);
    size_t n = fread(out, 1, size - 1, f);
    out[n] = '\0';
}

/* Runs the console option with the typed text */
static int run_console(const char *typed, SubOrder **orders, int *count, char *text, size_t size)
{
    FILE *in = tmpfile();
    FILE *out = tmpfile();
    int result;

    TEST_ASSERT_NOT_NULL(in);
    TEST_ASSERT_NOT_NULL(out);
    fputs(typed, in);
    rewind(in);
    result = import_orders_from_console(in, out, ROBOTS, 3, orders, count);
    read_all(out, text, size);
    fclose(in);
    fclose(out);
    return result;
}

/* AC1 - Given a file in the USLP18 format, when it is imported, then every sub-order is loaded */
void test_orders_givenValidFile_whenLoaded_thenEverySubOrderIsLoaded(void)
{
    SubOrder *orders = assert_loaded(SAMPLE, 3);

    TEST_ASSERT_EQUAL_INT(2, count_orders(orders, 3));
    free_orders(orders);
}

/* AC1 - every field keeps the value of the file */
void test_orders_givenValidFile_whenLoaded_thenFieldsKeepTheirValues(void)
{
    SubOrder *orders = assert_loaded(SAMPLE, 3);

    TEST_ASSERT_EQUAL_STRING("O0012", orders[0].order_id);
    TEST_ASSERT_EQUAL_INT(31, orders[0].sub_order_id);
    TEST_ASSERT_EQUAL_STRING("2026-12-05 13:41", orders[0].start_time);
    TEST_ASSERT_EQUAL_STRING("2026-12-05 15:00", orders[0].delivery_time);
    TEST_ASSERT_EQUAL_STRING("R0002", orders[0].robot_id);
    TEST_ASSERT_EQUAL_STRING("Ana Silva", orders[0].customer_name);
    TEST_ASSERT_EQUAL_STRING("ana.silva@mail.com", orders[0].customer_email);
    TEST_ASSERT_EQUAL_STRING("O0015", orders[2].order_id);
    TEST_ASSERT_EQUAL_INT(33, orders[2].sub_order_id);
    TEST_ASSERT_EQUAL_STRING("R0003", orders[2].robot_id);
    free_orders(orders);
}

/* AC1 - Windows line breaks and a last line without a line break (as the sample in the repository) */
void test_orders_givenCrlfAndNoFinalLineBreak_whenLoaded_thenEveryLineIsLoaded(void)
{
    SubOrder *orders = assert_loaded(
        "order_id;sub_order_id;start_time;delivery_time;robot_id;customer_name;customer_email\r\n"
        "O0012;31;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana Silva;ana.silva@mail.com\r\n"
        "O0015;33;2026-12-05 16:20;2026-12-05 17:30;R0003;Rui Costa;rui.costa@mail.com", 2);

    TEST_ASSERT_EQUAL_STRING("rui.costa@mail.com", orders[1].customer_email);
    free_orders(orders);
}

/* AC1 - more sub-orders than the first size of the dynamic array */
void test_orders_givenManySubOrders_whenLoaded_thenTheArrayGrows(void)
{
    char line[128];
    FILE *f = fopen(TEST_FILE, "wb");
    SubOrder *orders = NULL;
    int count = 0;
    char error[160] = "";

    TEST_ASSERT_NOT_NULL(f);
    fputs(HEADER, f);
    for (int i = 1; i <= 20; i++) {
        snprintf(line, sizeof(line), "O%04d;%d;2026-12-05 10:00;2026-12-05 11:00;R0002;Ana;a@b.pt\n", i, i);
        fputs(line, f);
    }
    fclose(f);

    TEST_ASSERT_EQUAL_INT_MESSAGE(1, load_orders(TEST_FILE, ROBOTS, 3, &orders, &count, error, sizeof(error)),
                                  error);
    TEST_ASSERT_EQUAL_INT(20, count);
    TEST_ASSERT_EQUAL_INT(20, count_orders(orders, count));
    TEST_ASSERT_EQUAL_STRING("O0020", orders[19].order_id);
    free_orders(orders);
    remove(TEST_FILE);
}

/* AC1 - the text fields are cleaned with trim_string (Sprint 2 assembly) */
void test_orders_givenSpacesAroundFields_whenLoaded_thenTheyAreCleanedWithTrimString(void)
{
    SubOrder *orders = assert_loaded(HEADER " O0012 ; 31 ;2026-12-05 13:41;2026-12-05 15:00; R0002 ;  Ana   Silva ; ana@mail.com \n", 1);

    TEST_ASSERT_EQUAL_STRING("O0012", orders[0].order_id);
    TEST_ASSERT_EQUAL_INT(31, orders[0].sub_order_id);
    TEST_ASSERT_EQUAL_STRING("R0002", orders[0].robot_id);
    TEST_ASSERT_EQUAL_STRING("Ana Silva", orders[0].customer_name);
    TEST_ASSERT_EQUAL_STRING("ana@mail.com", orders[0].customer_email);
    free_orders(orders);
}

/* AC1 - "I see the list": each order is shown with its sub-orders */
void test_orders_givenLoadedOrders_whenPrinted_thenEachOrderShowsItsSubOrders(void)
{
    SubOrder *orders = assert_loaded(SAMPLE, 3);
    char text[2048];
    FILE *out = tmpfile();

    TEST_ASSERT_NOT_NULL(out);
    print_orders(out, orders, 3);
    read_all(out, text, sizeof(text));

    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "2 orders, 3 sub-orders"), text);
    char *first = strstr(text, "Order O0012");
    char *second = strstr(text, "Order O0015");
    TEST_ASSERT_NOT_NULL(first);
    TEST_ASSERT_NOT_NULL(second);
    TEST_ASSERT_TRUE(first < second);
    TEST_ASSERT_NULL(strstr(first + 1, "Order O0012"));    /* O0012 is shown once, with two sub-orders */
    TEST_ASSERT_NOT_NULL(strstr(text, "31"));
    TEST_ASSERT_NOT_NULL(strstr(text, "R0005"));
    TEST_ASSERT_NOT_NULL(strstr(text, "2026-12-05 16:20"));
    TEST_ASSERT_NOT_NULL(strstr(text, "Rui Costa <rui.costa@mail.com>"));
    fclose(out);
    free_orders(orders);
}

/* Forum d=6789: delivery_time is the time the customer wants; starting later is a late delivery */
void test_orders_givenStartAfterDeliveryTime_whenLoaded_thenSubOrderIsAccepted(void)
{
    free_orders(assert_loaded(HEADER "O0012;31;2026-12-05 16:00;2026-12-05 15:00;R0002;Ana;a@b.pt\n", 1));
}

/* AC2 - the dates follow the calendar, also on a leap year */
void test_orders_givenFebruary29OfALeapYear_whenLoaded_thenItIsAccepted(void)
{
    free_orders(assert_loaded(HEADER "O0012;31;2028-02-29 00:00;2028-02-29 23:59;R0002;Ana;a@b.pt\n", 1));
}

/* AC2 - Given a wrong header, when imported, then the file is rejected with an error message */
void test_orders_givenWrongHeader_whenLoaded_thenFileIsRejected(void)
{
    assert_rejected("order;sub_order;start;delivery;robot;name;email\n" SUB_31, "line 1: wrong header");
    assert_rejected("order_id,sub_order_id,start_time,delivery_time,robot_id,customer_name,customer_email\n" SUB_31,
                    "line 1: wrong header");
}

/* AC2 - missing file, empty file and file with the header only */
void test_orders_givenMissingEmptyOrHeaderOnlyFile_whenLoaded_thenFileIsRejected(void)
{
    SubOrder *orders = NULL;
    int count = -1;
    char error[160] = "";

    remove(TEST_FILE);
    TEST_ASSERT_EQUAL_INT(0, load_orders(TEST_FILE, ROBOTS, 3, &orders, &count, error, sizeof(error)));
    TEST_ASSERT_NULL(orders);
    TEST_ASSERT_EQUAL_INT(0, count);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(error, "cannot open the file"), error);

    assert_rejected("", "the file is empty");
    assert_rejected(HEADER, "the file has no sub-orders");
}

/* AC2 - a line without the seven fields */
void test_orders_givenWrongNumberOfFields_whenLoaded_thenFileIsRejected(void)
{
    assert_rejected(HEADER "O0012;31;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana Silva\n",
                    "line 2: wrong number of fields (7 expected)");
    assert_rejected(HEADER "O0012;31;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana Silva;a@b.pt;x\n",
                    "line 2: wrong number of fields (7 expected)");
}

/* AC2 - missing data: an empty field (also only spaces) */
void test_orders_givenEmptyField_whenLoaded_thenFileIsRejected(void)
{
    assert_rejected(HEADER ";31;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana;a@b.pt\n", "line 2: empty order id");
    assert_rejected(HEADER "O0012;31;;2026-12-05 15:00;R0002;Ana;a@b.pt\n", "line 2: empty start time");
    assert_rejected(HEADER "O0012;31;2026-12-05 13:41;2026-12-05 15:00;   ;Ana;a@b.pt\n", "line 2: empty robot id");
    assert_rejected(HEADER "O0012;31;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana;\n",
                    "line 2: empty customer email");
}

/* AC2 - the order id has letters and digits only, 15 at most (forum d=8354: no fixed pattern) */
void test_orders_givenOrderIdWithSymbolsOrTooLong_whenLoaded_thenFileIsRejected(void)
{
    assert_rejected(HEADER "O-12;31;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana;a@b.pt\n",
                    "line 2: order id must have only letters and digits");
    assert_rejected(HEADER "O000000000000012;31;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana;a@b.pt\n",
                    "line 2: order id too long");
}

/* AC2 - the sub-order id is a whole number greater than 0 */
void test_orders_givenSubOrderIdNotAPositiveNumber_whenLoaded_thenFileIsRejected(void)
{
    assert_rejected(HEADER "O0012;S31;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana;a@b.pt\n",
                    "line 2: sub-order id must be a whole number greater than 0");
    assert_rejected(HEADER "O0012;0;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana;a@b.pt\n",
                    "line 2: sub-order id must be a whole number greater than 0");
    assert_rejected(HEADER "O0012;-3;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana;a@b.pt\n",
                    "line 2: sub-order id must be a whole number greater than 0");
    assert_rejected(HEADER "O0012;3.5;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana;a@b.pt\n",
                    "line 2: sub-order id must be a whole number greater than 0");
    assert_rejected(HEADER "O0012;99999999999;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana;a@b.pt\n",
                    "line 2: sub-order id must be a whole number greater than 0");
}

/* AC2 - the times are YYYY-MM-DD HH:MM (USLP18) and a real date and time */
void test_orders_givenInvalidTime_whenLoaded_thenFileIsRejected(void)
{
    assert_rejected(HEADER "O0012;31;2026-12-05T13:41;2026-12-05 15:00;R0002;Ana;a@b.pt\n",
                    "line 2: start time must be YYYY-MM-DD HH:MM");
    assert_rejected(HEADER "O0012;31;2026-12-05 13:41:00;2026-12-05 15:00;R0002;Ana;a@b.pt\n",
                    "line 2: start time must be YYYY-MM-DD HH:MM");
    assert_rejected(HEADER "O0012;31;05-12-2026 13:41;2026-12-05 15:00;R0002;Ana;a@b.pt\n",
                    "line 2: start time must be YYYY-MM-DD HH:MM");
    assert_rejected(HEADER "O0012;31;2026-13-05 13:41;2026-12-05 15:00;R0002;Ana;a@b.pt\n",
                    "line 2: start time is not a valid date and time");
    assert_rejected(HEADER "O0012;31;2026-02-29 13:41;2026-12-05 15:00;R0002;Ana;a@b.pt\n",
                    "line 2: start time is not a valid date and time");
    assert_rejected(HEADER "O0012;31;2026-12-05 13:41;2026-04-31 15:00;R0002;Ana;a@b.pt\n",
                    "line 2: delivery time is not a valid date and time");
    assert_rejected(HEADER "O0012;31;2026-12-05 24:00;2026-12-05 15:00;R0002;Ana;a@b.pt\n",
                    "line 2: start time is not a valid date and time");
    assert_rejected(HEADER "O0012;31;2026-12-05 13:41;2026-12-05 15:60;R0002;Ana;a@b.pt\n",
                    "line 2: delivery time is not a valid date and time");
}

/* AC2 - the email has one @ with text on both sides and no spaces */
void test_orders_givenInvalidEmail_whenLoaded_thenFileIsRejected(void)
{
    assert_rejected(HEADER "O0012;31;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana;ana.mail.com\n",
                    "line 2: invalid customer email");
    assert_rejected(HEADER "O0012;31;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana;@mail.com\n",
                    "line 2: invalid customer email");
    assert_rejected(HEADER "O0012;31;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana;ana@\n",
                    "line 2: invalid customer email");
    assert_rejected(HEADER "O0012;31;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana;ana@a@b.pt\n",
                    "line 2: invalid customer email");
    assert_rejected(HEADER "O0012;31;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana;ana silva@b.pt\n",
                    "line 2: invalid customer email");
}

/* AC2 - the same sub-order of the same order twice is a wrong file */
void test_orders_givenRepeatedSubOrder_whenLoaded_thenFileIsRejected(void)
{
    assert_rejected(SAMPLE SUB_32, "line 5: repeated sub-order 32 of order O0012");
}

/* AC2 - a line or a text longer than the limits */
void test_orders_givenTooLongLineOrText_whenLoaded_thenFileIsRejected(void)
{
    char content[600];
    char name[300];

    memset(name, 'a', 260);
    name[260] = '\0';
    snprintf(content, sizeof(content), HEADER "O0012;31;2026-12-05 13:41;2026-12-05 15:00;R0002;%s;a@b.pt\n", name);
    assert_rejected(content, "line 2: the line is too long");

    name[64] = '\0';
    snprintf(content, sizeof(content), HEADER "O0012;31;2026-12-05 13:41;2026-12-05 15:00;R0002;%s;a@b.pt\n", name);
    assert_rejected(content, "line 2: customer name too long (63 characters at most)");

    snprintf(content, sizeof(content), HEADER "O0012;31;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana;%s@b.pt\n", name);
    assert_rejected(content, "line 2: customer email too long (63 characters at most)");
}

/* AC2 - reject the file: the right lines before a wrong line are not kept */
void test_orders_givenValidLinesBeforeAWrongLine_whenLoaded_thenNothingIsKept(void)
{
    assert_rejected(SAMPLE "O0016;34;2026-12-05 16:20;2026-12-05 17:30;R0002;Rui Costa\n",
                    "line 5: wrong number of fields");
}

/* AC3 - Given a sub-order whose robot is not registered, when imported, then it is refused */
void test_orders_givenUnregisteredRobot_whenLoaded_thenFileIsRejected(void)
{
    assert_rejected(SAMPLE "O0016;34;2026-12-05 16:20;2026-12-05 17:30;R0009;Rui Costa;rui@mail.com\n",
                    "line 5: robot R0009 is not registered");
    assert_rejected(HEADER "O0012;31;2026-12-05 13:41;2026-12-05 15:00;R00020;Ana;a@b.pt\n",
                    "line 2: robot R00020 is not registered");
}

/* AC3 - without a fleet no robot is registered */
void test_orders_givenNoRobotsLoaded_whenLoaded_thenFileIsRejected(void)
{
    SubOrder *orders = NULL;
    int count = -1;
    char error[160] = "";

    write_file(TEST_FILE, SAMPLE);
    TEST_ASSERT_EQUAL_INT(0, load_orders(TEST_FILE, NULL, 0, &orders, &count, error, sizeof(error)));
    TEST_ASSERT_NULL(orders);
    TEST_ASSERT_EQUAL_INT(0, count);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(error, "load the robots first (USAC04)"), error);
    remove(TEST_FILE);
}

/* Robustness - NULL arguments return 0; free_orders and count_orders accept NULL */
void test_orders_givenNullArguments_whenLoaded_thenReturns0AndFreeAcceptsNull(void)
{
    SubOrder *orders = NULL;
    int count = 0;

    TEST_ASSERT_EQUAL_INT(0, load_orders(NULL, ROBOTS, 3, &orders, &count, NULL, 0));
    TEST_ASSERT_EQUAL_INT(0, load_orders(TEST_FILE, ROBOTS, 3, NULL, &count, NULL, 0));
    TEST_ASSERT_EQUAL_INT(0, load_orders(TEST_FILE, ROBOTS, 3, &orders, NULL, NULL, 0));
    TEST_ASSERT_EQUAL_INT(0, count_orders(NULL, 3));
    free_orders(NULL);
}

/* Console - the path is typed and the orders are listed */
void test_orders_givenAPath_whenImportedFromConsole_thenTheOrdersAreListed(void)
{
    SubOrder *orders = NULL;
    int count = 0;
    char text[2048];

    write_file(TEST_FILE, SAMPLE);
    TEST_ASSERT_EQUAL_INT(1, run_console(TEST_FILE "\n", &orders, &count, text, sizeof(text)));
    TEST_ASSERT_EQUAL_INT(3, count);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "2 orders, 3 sub-orders"), text);
    free_orders(orders);
    remove(TEST_FILE);
}

/* Console - forum d=8467: Enter uses the default path export-orders-robot.csv */
void test_orders_givenEmptyPath_whenImportedFromConsole_thenTheDefaultFileIsUsed(void)
{
    SubOrder *orders = NULL;
    int count = 0;
    char text[2048];

    write_file(ORDERS_DEFAULT_PATH, SAMPLE);
    TEST_ASSERT_EQUAL_INT(1, run_console("   \n", &orders, &count, text, sizeof(text)));
    TEST_ASSERT_EQUAL_INT(3, count);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "[" ORDERS_DEFAULT_PATH "]"), text);
    free_orders(orders);
    remove(ORDERS_DEFAULT_PATH);
}

/* Console - forum d=8321: each file is a scenario, a new file replaces the orders loaded before */
void test_orders_givenOrdersLoaded_whenNewValidFileImported_thenOldOrdersAreReplaced(void)
{
    SubOrder *orders = NULL;
    int count = 0;
    char text[2048];

    write_file(TEST_FILE, SAMPLE);
    TEST_ASSERT_EQUAL_INT(1, run_console(TEST_FILE "\n", &orders, &count, text, sizeof(text)));
    write_file(TEST_FILE, HEADER SUB_33);
    TEST_ASSERT_EQUAL_INT(1, run_console(TEST_FILE "\n", &orders, &count, text, sizeof(text)));

    TEST_ASSERT_EQUAL_INT(1, count);
    TEST_ASSERT_EQUAL_STRING("O0015", orders[0].order_id);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "The 3 sub-order(s) loaded before are replaced."), text);
    free_orders(orders);
    remove(TEST_FILE);
}

/* Console - AC2 and AC3 on the screen: a rejected file shows the error and keeps the orders loaded */
void test_orders_givenRejectedFile_whenImportedFromConsole_thenOldOrdersAreKept(void)
{
    SubOrder *orders = NULL;
    int count = 0;
    char text[2048];

    write_file(TEST_FILE, SAMPLE);
    TEST_ASSERT_EQUAL_INT(1, run_console(TEST_FILE "\n", &orders, &count, text, sizeof(text)));
    write_file(TEST_FILE, HEADER "O0016;34;2026-12-05 16:20;2026-12-05 17:30;R0009;Rui;rui@mail.com\n");
    TEST_ASSERT_EQUAL_INT(0, run_console(TEST_FILE "\n", &orders, &count, text, sizeof(text)));

    TEST_ASSERT_EQUAL_INT(3, count);
    TEST_ASSERT_EQUAL_STRING("O0012", orders[0].order_id);
    TEST_ASSERT_NOT_NULL_MESSAGE(strstr(text, "The file was rejected: line 2: robot R0009 is not registered"), text);
    free_orders(orders);
    remove(TEST_FILE);
}

/* Console - the input ends before a path is typed */
void test_orders_givenEndOfInput_whenImportedFromConsole_thenReturns0(void)
{
    SubOrder *orders = NULL;
    int count = 0;
    char text[256];

    TEST_ASSERT_EQUAL_INT(0, run_console("", &orders, &count, text, sizeof(text)));
    TEST_ASSERT_NULL(orders);
    TEST_ASSERT_EQUAL_INT(0, count);
}

#endif
