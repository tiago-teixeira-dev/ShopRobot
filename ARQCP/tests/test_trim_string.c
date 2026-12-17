#include "asm.h"
#include "unity.h"

int callfunc(int (*f)(char *str), char *str);

void test_trim_string_removes_spaces_at_both_ends_and_between_words(void)
{
    char str[] = "  hello   world  ";

    TEST_ASSERT_EQUAL_INT(6, callfunc(trim_string, str));
    TEST_ASSERT_EQUAL_STRING("hello world", str);
}

void test_trim_string_removes_spaces_only_at_the_start(void)
{
    char str[] = "   abc";

    TEST_ASSERT_EQUAL_INT(3, callfunc(trim_string, str));
    TEST_ASSERT_EQUAL_STRING("abc", str);
}

void test_trim_string_removes_spaces_only_at_the_end(void)
{
    char str[] = "abc   ";

    TEST_ASSERT_EQUAL_INT(3, callfunc(trim_string, str));
    TEST_ASSERT_EQUAL_STRING("abc", str);
}

void test_trim_string_without_extra_spaces_removes_nothing(void)
{
    char str[] = "one two";

    TEST_ASSERT_EQUAL_INT(0, callfunc(trim_string, str));
    TEST_ASSERT_EQUAL_STRING("one two", str);
}

void test_trim_string_only_spaces_becomes_empty(void)
{
    char str[] = "   ";

    TEST_ASSERT_EQUAL_INT(3, callfunc(trim_string, str));
    TEST_ASSERT_EQUAL_STRING("", str);
}

void test_trim_string_empty_string_removes_nothing(void)
{
    char str[] = "";

    TEST_ASSERT_EQUAL_INT(0, callfunc(trim_string, str));
    TEST_ASSERT_EQUAL_STRING("", str);
}

void test_trim_string_null_returns_0(void)
{
    TEST_ASSERT_EQUAL_INT(0, callfunc(trim_string, NULL));
}

void test_trim_string_treats_tabs_like_spaces(void)
{
    char str[] = "\t hello \t\t world\t";

    TEST_ASSERT_EQUAL_INT(6, callfunc(trim_string, str));
    TEST_ASSERT_EQUAL_STRING("hello world", str);
}
