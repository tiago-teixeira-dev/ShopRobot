#include "asm.h"
#include "unity.h"
#include "../src/trip_sim.h"

/* USAC08 AC7 - unit tests of the assembly function update_battery (struct BatteryUse) - João Teixeira */

/* callfunc checks that the function keeps the callee-saved registers (RISC-V calling convention) */
int callfunc(int (*f)(BatteryUse *use), BatteryUse *use);

static BatteryUse use_of(int charge, int moving, int stopped, int factor)
{
    BatteryUse use = { charge, moving, stopped, factor };
    return use;
}

/* Given a regular robot moving 60 s, when the battery is updated, then it uses 60 * 1000 units */
void test_battery_moving_60_seconds_uses_60000_units(void)
{
    BatteryUse use = use_of(BATTERY_FULL, 60, 0, 100);
    TEST_ASSERT_EQUAL_INT(1, callfunc(update_battery, &use));
    TEST_ASSERT_EQUAL_INT(BATTERY_FULL - 60000, use.charge);
}

/* Given 8 hours moving at 100%, when updated, then the battery is empty (8 h = 100%) */
void test_battery_eight_hours_moving_empties_a_full_battery(void)
{
    BatteryUse use = use_of(BATTERY_FULL, 8 * 3600, 0, 100);
    TEST_ASSERT_EQUAL_INT(0, callfunc(update_battery, &use));
    TEST_ASSERT_EQUAL_INT(0, use.charge);
}

/* Given a stopped robot, when updated, then it uses 40% less than moving */
void test_battery_stopped_uses_40_percent_less(void)
{
    BatteryUse use = use_of(BATTERY_FULL, 0, 60, 100);
    TEST_ASSERT_EQUAL_INT(1, callfunc(update_battery, &use));
    TEST_ASSERT_EQUAL_INT(BATTERY_FULL - 36000, use.charge);
}

/* Given moving and stopped time in the same update, then both are added */
void test_battery_moving_and_stopped_are_added(void)
{
    BatteryUse use = use_of(BATTERY_FULL, 60, 60, 100);
    TEST_ASSERT_EQUAL_INT(1, callfunc(update_battery, &use));
    TEST_ASSERT_EQUAL_INT(BATTERY_FULL - 96000, use.charge);
}

/* Given a refrigerated robot, then it uses 110% */
void test_battery_refrigerated_uses_110_percent(void)
{
    BatteryUse use = use_of(BATTERY_FULL, 60, 0, 110);
    TEST_ASSERT_EQUAL_INT(1, callfunc(update_battery, &use));
    TEST_ASSERT_EQUAL_INT(BATTERY_FULL - 66000, use.charge);
}

/* Given a refrigerated robot with both medians out of range, then it uses 120% */
void test_battery_refrigerated_out_of_range_uses_120_percent(void)
{
    BatteryUse use = use_of(BATTERY_FULL, 60, 0, 120);
    TEST_ASSERT_EQUAL_INT(1, callfunc(update_battery, &use));
    TEST_ASSERT_EQUAL_INT(BATTERY_FULL - 72000, use.charge);
}

/* Given less charge than the use, then the charge stops at 0 and the function returns 0 */
void test_battery_never_goes_below_zero_and_returns_0(void)
{
    BatteryUse use = use_of(1000, 60, 0, 100);
    TEST_ASSERT_EQUAL_INT(0, callfunc(update_battery, &use));
    TEST_ASSERT_EQUAL_INT(0, use.charge);
}

/* Given NULL, then it returns 0 */
void test_battery_null_pointer_returns_0(void)
{
    TEST_ASSERT_EQUAL_INT(0, callfunc(update_battery, NULL));
}

/* Given a negative time or factor, then it returns 0 and the charge does not change */
void test_battery_negative_value_returns_0_and_keeps_the_charge(void)
{
    BatteryUse use = use_of(5000, -1, 0, 100);
    TEST_ASSERT_EQUAL_INT(0, callfunc(update_battery, &use));
    TEST_ASSERT_EQUAL_INT(5000, use.charge);

    use = use_of(5000, 0, -1, 100);
    TEST_ASSERT_EQUAL_INT(0, callfunc(update_battery, &use));
    TEST_ASSERT_EQUAL_INT(5000, use.charge);

    use = use_of(5000, 1, 0, -100);
    TEST_ASSERT_EQUAL_INT(0, callfunc(update_battery, &use));
    TEST_ASSERT_EQUAL_INT(5000, use.charge);
}

/* battery_cost (C) uses the same formula as update_battery (assembly) */
void test_battery_cost_matches_update_battery(void)
{
    BatteryUse use = use_of(BATTERY_FULL, 125, 47, 110);
    int cost = battery_cost(125, 47, 110);
    callfunc(update_battery, &use);
    TEST_ASSERT_EQUAL_INT(BATTERY_FULL - cost, use.charge);
}
