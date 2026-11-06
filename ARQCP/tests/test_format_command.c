#include "asm.h"
#include "unity.h"

char callfunc(char (*f)(char *op, int arg), char *op, int arg);

void test_format_command_gth(void)
{
    TEST_ASSERT_EQUAL_HEX8(0x40, (unsigned char) callfunc(format_command, "gth", 0));
}

void test_format_command_sli_with_arguments(void)
{
    TEST_ASSERT_EQUAL_HEX8(0x85, (unsigned char) callfunc(format_command, "sli", 5));
}

void test_format_command_invalid_op_or_arg_returns_0(void)
{
    TEST_ASSERT_EQUAL_HEX8(0, (unsigned char) callfunc(format_command, "abc", 1));
    TEST_ASSERT_EQUAL_HEX8(0, (unsigned char) callfunc(format_command, "gt", 0));
    TEST_ASSERT_EQUAL_HEX8(0, (unsigned char) callfunc(format_command, "gthx", 0));
    TEST_ASSERT_EQUAL_HEX8(0, (unsigned char) callfunc(format_command, "sli", 64));
    TEST_ASSERT_EQUAL_HEX8(0, (unsigned char) callfunc(format_command, "sli", -1));
}
