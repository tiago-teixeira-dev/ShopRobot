#include "asm.h"
#include "unity.h"

int callfunc(int (*f)(char *str, int *tvalue, int *hvalue), char *str, int *tvalue, int *hvalue);

void test_extract_data_reads_humidity_and_temperature(void)
{
    char str[] = "{\"hum\":55, \"temp\":23}";
    int temperature = 0;
    int humidity = 0;

    TEST_ASSERT_EQUAL_INT(1, callfunc(extract_data, str, &temperature, &humidity));
    TEST_ASSERT_EQUAL_INT(23, temperature);
    TEST_ASSERT_EQUAL_INT(55, humidity);
}

void test_extract_data_reads_one_and_three_digit_values(void)
{
    char str[] = "{\"hum\":7, \"temp\":123}";
    int temperature = 0;
    int humidity = 0;

    TEST_ASSERT_EQUAL_INT(1, callfunc(extract_data, str, &temperature, &humidity));
    TEST_ASSERT_EQUAL_INT(123, temperature);
    TEST_ASSERT_EQUAL_INT(7, humidity);
}

void test_extract_data_reads_a_negative_temperature(void)
{
    char str[] = "{\"hum\":55, \"temp\":-7}";
    int temperature = 0;
    int humidity = 0;

    TEST_ASSERT_EQUAL_INT(1, callfunc(extract_data, str, &temperature, &humidity));
    TEST_ASSERT_EQUAL_INT(-7, temperature);
    TEST_ASSERT_EQUAL_INT(55, humidity);
}

void test_extract_data_missing_temp_returns_0_and_sets_both_to_0(void)
{
    char str[] = "{\"hum\":55}";
    int temperature = 9;
    int humidity = 9;

    TEST_ASSERT_EQUAL_INT(0, callfunc(extract_data, str, &temperature, &humidity));
    TEST_ASSERT_EQUAL_INT(0, temperature);
    TEST_ASSERT_EQUAL_INT(0, humidity);
}

void test_extract_data_missing_hum_returns_0_and_sets_both_to_0(void)
{
    char str[] = "{\"temp\":23}";
    int temperature = 9;
    int humidity = 9;

    TEST_ASSERT_EQUAL_INT(0, callfunc(extract_data, str, &temperature, &humidity));
    TEST_ASSERT_EQUAL_INT(0, temperature);
    TEST_ASSERT_EQUAL_INT(0, humidity);
}

void test_extract_data_non_numeric_value_returns_0_and_sets_both_to_0(void)
{
    char str[] = "{\"hum\":x, \"temp\":23}";
    int temperature = 9;
    int humidity = 9;

    TEST_ASSERT_EQUAL_INT(0, callfunc(extract_data, str, &temperature, &humidity));
    TEST_ASSERT_EQUAL_INT(0, temperature);
    TEST_ASSERT_EQUAL_INT(0, humidity);
}

void test_extract_data_empty_string_returns_0_and_sets_both_to_0(void)
{
    char str[] = "";
    int temperature = 9;
    int humidity = 9;

    TEST_ASSERT_EQUAL_INT(0, callfunc(extract_data, str, &temperature, &humidity));
    TEST_ASSERT_EQUAL_INT(0, temperature);
    TEST_ASSERT_EQUAL_INT(0, humidity);
}

void test_extract_data_null_string_returns_0(void)
{
    int temperature = 9;
    int humidity = 9;

    TEST_ASSERT_EQUAL_INT(0, callfunc(extract_data, NULL, &temperature, &humidity));
    TEST_ASSERT_EQUAL_INT(0, temperature);
    TEST_ASSERT_EQUAL_INT(0, humidity);
}
