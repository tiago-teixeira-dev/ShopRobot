#include "asm.h"
#include "unity.h"

int callfunc(int (*f)(char *in, unsigned int key, char *out), char *in, unsigned int key, char *out);

void test_decrypt_data_shifts_each_character_back(void)
{
    char out[16];

    TEST_ASSERT_EQUAL_INT(1, callfunc(decrypt_data, "def", 3, out));
    TEST_ASSERT_EQUAL_STRING("abc", out);
}

void test_decrypt_data_wraps_before_exclamation_mark(void)
{
    char out[16];

    TEST_ASSERT_EQUAL_INT(1, callfunc(decrypt_data, "!", 1, out));
    TEST_ASSERT_EQUAL_STRING("z", out);
    TEST_ASSERT_EQUAL_INT(1, callfunc(decrypt_data, "#$%", 5, out));
    TEST_ASSERT_EQUAL_STRING("xyz", out);
}

void test_decrypt_data_uses_the_key_mod_90(void)
{
    char out[16];

    TEST_ASSERT_EQUAL_INT(1, callfunc(decrypt_data, "def", 93, out));
    TEST_ASSERT_EQUAL_STRING("abc", out);
}

void test_decrypt_data_reverses_encrypt_data(void)
{
    char encrypted[32];
    char decrypted[32];

    TEST_ASSERT_EQUAL_INT(1, callfunc(encrypt_data, "HelloWorld!z09", 1000, encrypted));
    TEST_ASSERT_EQUAL_INT(1, callfunc(decrypt_data, encrypted, 1000, decrypted));
    TEST_ASSERT_EQUAL_STRING("HelloWorld!z09", decrypted);
}

void test_decrypt_data_character_out_of_range_returns_0(void)
{
    char out[16] = "x";

    TEST_ASSERT_EQUAL_INT(0, callfunc(decrypt_data, "ab~", 3, out));
    TEST_ASSERT_EQUAL_STRING("", out);
}

void test_decrypt_data_character_below_33_returns_0(void)
{
    char out[16] = "x";

    TEST_ASSERT_EQUAL_INT(0, callfunc(decrypt_data, "ab c", 3, out));
    TEST_ASSERT_EQUAL_STRING("", out);
}

void test_decrypt_data_null_string_returns_0(void)
{
    char out[16] = "x";

    TEST_ASSERT_EQUAL_INT(0, callfunc(decrypt_data, NULL, 3, out));
    TEST_ASSERT_EQUAL_STRING("", out);
    TEST_ASSERT_EQUAL_INT(0, callfunc(decrypt_data, "abc", 3, NULL));
}