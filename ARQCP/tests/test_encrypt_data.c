#include "asm.h"
#include "unity.h"

int callfunc(int (*f)(char *in, unsigned int key, char *out), char *in, unsigned int key, char *out);

void test_encrypt_data_shifts_each_character(void)
{
    char out[16];

    TEST_ASSERT_EQUAL_INT(1, callfunc(encrypt_data, "abc", 3, out));
    TEST_ASSERT_EQUAL_STRING("def", out);
}

void test_encrypt_data_wraps_after_z(void)
{
    char out[16];

    TEST_ASSERT_EQUAL_INT(1, callfunc(encrypt_data, "z", 1, out));
    TEST_ASSERT_EQUAL_STRING("!", out);
    TEST_ASSERT_EQUAL_INT(1, callfunc(encrypt_data, "xyz", 5, out));
    TEST_ASSERT_EQUAL_STRING("#$%", out);
}

void test_encrypt_data_uses_the_key_mod_90(void)
{
    char out[16];

    TEST_ASSERT_EQUAL_INT(1, callfunc(encrypt_data, "a", 93, out));
    TEST_ASSERT_EQUAL_STRING("d", out);
    TEST_ASSERT_EQUAL_INT(1, callfunc(encrypt_data, "!z", 4294967295u, out));
    TEST_ASSERT_EQUAL_STRING("lk", out);
}

void test_encrypt_data_empty_string_succeeds(void)
{
    char out[16] = "x";

    TEST_ASSERT_EQUAL_INT(1, callfunc(encrypt_data, "", 7, out));
    TEST_ASSERT_EQUAL_STRING("", out);
}

void test_encrypt_data_character_out_of_range_returns_0(void)
{
    char out[16] = "x";

    TEST_ASSERT_EQUAL_INT(0, callfunc(encrypt_data, "ab c", 3, out));
    TEST_ASSERT_EQUAL_STRING("", out);

    out[0] = 'x';
    TEST_ASSERT_EQUAL_INT(0, callfunc(encrypt_data, "ab~", 3, out));
    TEST_ASSERT_EQUAL_STRING("", out);
}

void test_encrypt_data_null_string_returns_0(void)
{
    char out[16] = "x";

    TEST_ASSERT_EQUAL_INT(0, callfunc(encrypt_data, NULL, 3, out));
    TEST_ASSERT_EQUAL_STRING("", out);
    TEST_ASSERT_EQUAL_INT(0, callfunc(encrypt_data, "abc", 3, NULL));
}