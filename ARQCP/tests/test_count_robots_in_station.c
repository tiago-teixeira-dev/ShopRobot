#include <stddef.h>
#include "asm.h"
#include "unity.h"
#include "../src/robots.h"

/* USAC04 - tests of count_robots_in_station - Carlos Pires */

#ifdef FEATURE_USAC04

static const Robot FLEET[4] = {
    {"R0001", "S001", "READY", 0, 80, 0, -8.65, 41.18, 20, 60},
    {"R0002", "S002", "BUSY", 1, 70, 1, -8.65, 41.18, 25, 80},
    {"R0003", "S001", "CHARGING", 0, 30, 0, -8.65, 41.18, 20, 60},
    {"R0004", "S001", "MAINTENANCE", 0, 45, 0, -8.65, 41.18, 20, 60}
};

/* Offsets used by the assembly */
void test_count_robots_in_station_struct_has_the_offsets_of_the_assembly(void)
{
    TEST_ASSERT_EQUAL_INT(8, (int) offsetof(Robot, station_id));
    TEST_ASSERT_EQUAL_INT(80, (int) sizeof(Robot));
}

/* Counts the robots of the station */
void test_count_robots_in_station_counts_the_robots_of_the_station(void)
{
    TEST_ASSERT_EQUAL_INT(3, count_robots_in_station(FLEET, 4, "S001"));
    TEST_ASSERT_EQUAL_INT(1, count_robots_in_station(FLEET, 4, "S002"));
}

/* Counts only the first robots */
void test_count_robots_in_station_counts_only_the_first_robots(void)
{
    TEST_ASSERT_EQUAL_INT(1, count_robots_in_station(FLEET, 2, "S001"));
    TEST_ASSERT_EQUAL_INT(2, count_robots_in_station(FLEET, 3, "S001"));
}

/* Compares the whole id */
void test_count_robots_in_station_compares_the_whole_id(void)
{
    TEST_ASSERT_EQUAL_INT(0, count_robots_in_station(FLEET, 4, "S009"));
    TEST_ASSERT_EQUAL_INT(0, count_robots_in_station(FLEET, 4, "S00"));
    TEST_ASSERT_EQUAL_INT(0, count_robots_in_station(FLEET, 4, "S0011"));
    TEST_ASSERT_EQUAL_INT(0, count_robots_in_station(FLEET, 4, ""));
}

/* Empty or invalid arguments */
void test_count_robots_in_station_empty_or_invalid_arguments_return_0(void)
{
    TEST_ASSERT_EQUAL_INT(0, count_robots_in_station(FLEET, 0, "S001"));
    TEST_ASSERT_EQUAL_INT(0, count_robots_in_station(FLEET, -1, "S001"));
    TEST_ASSERT_EQUAL_INT(0, count_robots_in_station(NULL, 4, "S001"));
    TEST_ASSERT_EQUAL_INT(0, count_robots_in_station(FLEET, 4, NULL));
}

#endif
