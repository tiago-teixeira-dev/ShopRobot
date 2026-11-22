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

void test_extract_data_accepts_the_keys_in_any_order(void)
{
    char str[] = "{\"temp\":23, \"hum\":55}";
    int temperature = 0;
    int humidity = 0;

    TEST_ASSERT_EQUAL_INT(1, callfunc(extract_data, str, &temperature, &humidity));
    TEST_ASSERT_EQUAL_INT(23, temperature);
    TEST_ASSERT_EQUAL_INT(55, humidity);
}

void test_extract_data_accepts_extra_spaces_and_no_spaces(void)
{
    char spaced[] = "{ \"hum\" : 55 ,   \"temp\" :  -7  }";
    char compact[] = "{\"hum\":55,\"temp\":23}";
    int temperature = 0;
    int humidity = 0;

    TEST_ASSERT_EQUAL_INT(1, callfunc(extract_data, spaced, &temperature, &humidity));
    TEST_ASSERT_EQUAL_INT(-7, temperature);
    TEST_ASSERT_EQUAL_INT(55, humidity);

    TEST_ASSERT_EQUAL_INT(1, callfunc(extract_data, compact, &temperature, &humidity));
    TEST_ASSERT_EQUAL_INT(23, temperature);
    TEST_ASSERT_EQUAL_INT(55, humidity);
}

void test_extract_data_reads_a_negative_humidity(void)
{
    char str[] = "{\"hum\":-5, \"temp\":3}";
    int temperature = 0;
    int humidity = 0;

    TEST_ASSERT_EQUAL_INT(1, callfunc(extract_data, str, &temperature, &humidity));
    TEST_ASSERT_EQUAL_INT(3, temperature);
    TEST_ASSERT_EQUAL_INT(-5, humidity);
}

void test_extract_data_decimal_value_returns_0_and_sets_both_to_0(void)
{
    char decimal_humidity[] = "{\"hum\":55.5, \"temp\":23}";
    char decimal_temperature[] = "{\"hum\":55, \"temp\":2.3}";
    int temperature = 9;
    int humidity = 9;

    TEST_ASSERT_EQUAL_INT(0, callfunc(extract_data, decimal_humidity, &temperature, &humidity));
    TEST_ASSERT_EQUAL_INT(0, temperature);
    TEST_ASSERT_EQUAL_INT(0, humidity);

    temperature = 9;
    humidity = 9;
    TEST_ASSERT_EQUAL_INT(0, callfunc(extract_data, decimal_temperature, &temperature, &humidity));
    TEST_ASSERT_EQUAL_INT(0, temperature);
    TEST_ASSERT_EQUAL_INT(0, humidity);
}

void test_extract_data_repeated_key_or_text_after_the_brace_returns_0(void)
{
    char repeated[] = "{\"hum\":1, \"hum\":2}";
    char trailing[] = "{\"hum\":55, \"temp\":23}x";
    int temperature = 9;
    int humidity = 9;

    TEST_ASSERT_EQUAL_INT(0, callfunc(extract_data, repeated, &temperature, &humidity));
    TEST_ASSERT_EQUAL_INT(0, temperature);
    TEST_ASSERT_EQUAL_INT(0, humidity);

    temperature = 9;
    humidity = 9;
    TEST_ASSERT_EQUAL_INT(0, callfunc(extract_data, trailing, &temperature, &humidity));
    TEST_ASSERT_EQUAL_INT(0, temperature);
    TEST_ASSERT_EQUAL_INT(0, humidity);
}
