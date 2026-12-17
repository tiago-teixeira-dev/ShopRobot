#include "unity.h"
#include "../src/config.h"

// Unity calls these before and after each test;
void setUp(void) {}
void tearDown(void) {}

// test_example_sum.c
void test_example_sum_positive(void);
void test_example_sum_overflow_wraps(void);

// test_get_step_event.c
void test_get_step_event_unpacks_both_values(void);
void test_get_step_event_invalid_index_sets_both_to_0(void);

// test_insert_step_event.c
void test_insert_step_event_packs_tindex_and_penalty(void);
void test_insert_step_event_keeps_a_negative_penalty_in_16_bits(void);
void test_insert_step_event_returns_0_when_full(void);

// test_format_command.c
void test_format_command_gth(void);
void test_format_command_sli_with_arguments(void);
void test_format_command_invalid_op_or_arg_returns_0(void);

// test_encrypt_data.c
void test_encrypt_data_shifts_each_character(void);
void test_encrypt_data_wraps_after_z(void);
void test_encrypt_data_uses_the_key_mod_90(void);
void test_encrypt_data_empty_string_succeeds(void);
void test_encrypt_data_character_out_of_range_returns_0(void);
void test_encrypt_data_null_string_returns_0(void);

// test_decrypt_data.c
void test_decrypt_data_shifts_each_character_back(void);
void test_decrypt_data_wraps_before_exclamation_mark(void);
void test_decrypt_data_uses_the_key_mod_90(void);
void test_decrypt_data_reverses_encrypt_data(void);
void test_decrypt_data_character_out_of_range_returns_0(void);
void test_decrypt_data_character_below_33_returns_0(void);
void test_decrypt_data_null_string_returns_0(void);

// test_trim_string.c
void test_trim_string_removes_spaces_at_both_ends_and_between_words(void);
void test_trim_string_removes_spaces_only_at_the_start(void);
void test_trim_string_removes_spaces_only_at_the_end(void);
void test_trim_string_without_extra_spaces_removes_nothing(void);
void test_trim_string_only_spaces_becomes_empty(void);
void test_trim_string_empty_string_removes_nothing(void);
void test_trim_string_null_returns_0(void);
void test_trim_string_treats_tabs_like_spaces(void);

// test_sort_array.c
void test_sort_array_ascending(void);
void test_sort_array_descending(void);
void test_sort_array_keeps_sorted_and_duplicate_values(void);
void test_sort_array_orders_negative_values(void);
void test_sort_array_single_element_returns_1(void);
void test_sort_array_length_0_returns_0(void);
void test_sort_array_negative_length_returns_0(void);
void test_sort_array_null_vector_returns_0(void);
void test_sort_array_invalid_order_returns_0_and_keeps_the_array(void);

// test_median.c
void test_median_odd_length(void);
void test_median_even_length_averages_the_two_middle_values(void);
void test_median_sorts_the_array_in_place(void);
void test_median_single_element(void);
void test_median_length_0_returns_0_and_keeps_me(void);
void test_median_negative_length_returns_0(void);
void test_median_null_pointer_returns_0(void);

// test_extract_data.c
void test_extract_data_reads_humidity_and_temperature(void);
void test_extract_data_reads_one_and_three_digit_values(void);
void test_extract_data_reads_a_negative_temperature(void);
void test_extract_data_missing_temp_returns_0_and_sets_both_to_0(void);
void test_extract_data_missing_hum_returns_0_and_sets_both_to_0(void);
void test_extract_data_non_numeric_value_returns_0_and_sets_both_to_0(void);
void test_extract_data_empty_string_returns_0_and_sets_both_to_0(void);
void test_extract_data_null_string_returns_0(void);
void test_extract_data_accepts_the_keys_in_any_order(void);
void test_extract_data_accepts_extra_spaces_and_no_spaces(void);
void test_extract_data_reads_a_negative_humidity(void);
void test_extract_data_decimal_value_returns_0_and_sets_both_to_0(void);
void test_extract_data_repeated_key_or_text_after_the_brace_returns_0(void);

// test_insert_event.c
void test_insert_event_stores_the_event_and_moves_the_index(void);
void test_insert_event_fills_the_entries_in_order(void);
void test_insert_event_last_free_entry(void);
void test_insert_event_returns_0_when_full(void);
void test_insert_event_uses_n_as_the_capacity(void);
void test_insert_event_negative_index_returns_0(void);
void test_insert_event_n_out_of_range_returns_0(void);
void test_insert_event_null_pointer_returns_0(void);

// test_get_event.c
void test_get_event_returns_the_pointer_of_the_entry(void);
void test_get_event_first_and_last_entry(void);
void test_get_event_reads_what_insert_event_saved(void);
void test_get_event_free_entry_returns_null(void);
void test_get_event_index_n_or_more_returns_null(void);
void test_get_event_uses_n_as_the_length(void);
void test_get_event_negative_index_returns_null(void);
void test_get_event_n_out_of_range_returns_null(void);
void test_get_event_null_table_returns_null(void);

// test_get_rnd_value.c
void test_get_rnd_value_is_between_0_and_15(void);
void test_get_rnd_value_changes_between_calls(void);

// test_step_events.c (USAC02)
void test_step_events_each_table_has_id_description_and_16_entries(void);
void test_step_events_every_entry_is_an_event_of_the_event_table(void);
void test_step_events_penalties_match_the_kind_of_event(void);
void test_step_events_one_table_per_step_type(void);
void test_step_events_moving_table_has_all_its_events(void);
void test_step_events_pausing_table_has_all_its_events(void);
void test_step_events_stopping_table_has_all_its_events(void);
void test_step_events_changing_table_has_all_its_events(void);
void test_step_events_stationary_tables_have_no_crash_or_flat_tire(void);
void test_step_events_all_16_entries_are_filled(void);
void test_add_step_events_packs_event_and_penalty(void);
void test_add_step_events_returns_0_when_the_table_is_full(void);
void test_find_step_event_table_without_tables_returns_null(void);
void test_format_step_event_shows_name_and_penalty(void);
void test_format_step_event_unknown_event(void);
void test_format_step_event_invalid_index_returns_0(void);
void test_free_step_event_tables_accepts_null(void);

// test_stations.c (USAC03)
void test_stations_valid_file_loads_every_station(void);
void test_stations_level_may_be_negative_or_a_decimal(void);
void test_stations_name_is_cleaned_with_trim_string(void);
void test_stations_crlf_lines_and_last_line_without_line_break_are_accepted(void);
void test_stations_many_stations_grow_the_array(void);
void test_stations_print_lists_every_station(void);
void test_stations_wrong_header_rejects_the_file(void);
void test_stations_missing_empty_or_header_only_file_is_rejected(void);
void test_stations_wrong_number_of_fields_rejects_the_file(void);
void test_stations_value_that_is_not_a_number_rejects_the_file(void);
void test_stations_value_out_of_range_rejects_the_file(void);
void test_stations_capacity_outside_the_rule_of_uslp14_rejects_the_file(void);
void test_stations_id_outside_the_rule_of_uslp14_rejects_the_file(void);
void test_stations_repeated_name_rejects_the_file(void);
void test_stations_empty_id_or_name_rejects_the_file(void);
void test_stations_id_or_name_too_long_rejects_the_file(void);
void test_stations_repeated_id_rejects_the_file(void);
void test_stations_line_too_long_rejects_the_file(void);
void test_stations_valid_lines_before_a_wrong_line_are_not_kept(void);
void test_stations_null_arguments_return_0_and_free_stations_accepts_null(void);
void test_stations_console_imports_and_lists_the_stations(void);
void test_stations_console_refuses_an_empty_path_and_asks_again(void);
void test_stations_console_new_file_replaces_the_loaded_stations(void);
void test_stations_console_rejected_file_keeps_the_loaded_stations(void);
void test_stations_console_shows_the_error_of_a_wrong_file(void);
void test_stations_console_end_of_input_returns_0(void);
void test_csv_split_cuts_the_line_at_each_separator(void);
void test_csv_split_more_fields_than_the_maximum_returns_minus_1(void);
void test_csv_split_empty_line_is_one_empty_field(void);
void test_csv_strip_eol_removes_the_line_break(void);

// test_robots.c and test_count_robots_in_station.c (USAC04)
void test_robots_valid_file_loads_every_robot(void);
void test_robots_every_status_and_the_limits_are_accepted(void);
void test_robots_text_fields_are_cleaned_with_trim_string(void);
void test_robots_crlf_lines_and_last_line_without_line_break_are_accepted(void);
void test_robots_many_robots_grow_the_array(void);
void test_robots_print_lists_the_fleet(void);
void test_robots_wrong_header_rejects_the_file(void);
void test_robots_missing_empty_or_header_only_file_is_rejected(void);
void test_robots_wrong_number_of_fields_rejects_the_file(void);
void test_robots_empty_field_rejects_the_file(void);
void test_robots_value_that_is_not_a_number_rejects_the_file(void);
void test_robots_value_out_of_range_rejects_the_file(void);
void test_robots_unknown_status_or_cooling_rejects_the_file(void);
void test_robots_wrong_or_repeated_id_rejects_the_file(void);
void test_robots_station_not_loaded_rejects_the_file(void);
void test_robots_full_station_rejects_the_file(void);
void test_robots_station_exactly_full_is_accepted(void);
void test_robots_no_stations_loaded_rejects_the_file(void);
void test_robots_line_too_long_rejects_the_file(void);
void test_robots_valid_lines_before_a_wrong_line_are_not_kept(void);
void test_robots_null_arguments_return_0_and_free_robots_accepts_null(void);
void test_robots_console_imports_and_lists_the_fleet(void);
void test_robots_console_refuses_an_empty_path_and_asks_again(void);
void test_robots_console_new_file_replaces_the_loaded_fleet(void);
void test_robots_console_rejected_file_keeps_the_loaded_fleet(void);
void test_robots_console_end_of_input_returns_0(void);
void test_count_robots_in_station_struct_has_the_offsets_of_the_assembly(void);
void test_count_robots_in_station_counts_the_robots_of_the_station(void);
void test_count_robots_in_station_counts_only_the_first_robots(void);
void test_count_robots_in_station_compares_the_whole_id(void);
void test_count_robots_in_station_empty_or_invalid_arguments_return_0(void);

// test_update_battery.c (USAC08 AC7)
void test_battery_moving_60_seconds_uses_60000_units(void);
void test_battery_eight_hours_moving_empties_a_full_battery(void);
void test_battery_stopped_uses_40_percent_less(void);
void test_battery_moving_and_stopped_are_added(void);
void test_battery_refrigerated_uses_110_percent(void);
void test_battery_refrigerated_out_of_range_uses_120_percent(void);
void test_battery_never_goes_below_zero_and_returns_0(void);
void test_battery_null_pointer_returns_0(void);
void test_battery_negative_value_returns_0_and_keeps_the_charge(void);
void test_battery_cost_matches_update_battery(void);

// test_trip_sim.c (USAC08)
void test_trip_order_without_table_does_not_start_and_names_the_step(void);
void test_trip_order_without_steps_does_not_start(void);
void test_trip_each_step_uses_the_table_assigned_to_its_type(void);
void test_trip_random_value_picks_the_entry_of_the_step_table(void);
void test_trip_positive_penalty_adds_minutes_to_the_real_time(void);
void test_trip_positive_penalty_uses_battery_at_the_rate_of_the_step(void);
void test_action_immobilised_calls_antonio_even_with_battery(void);
void test_action_battery_below_needed_returns_to_station(void);
void test_action_battery_equal_to_needed_continues(void);
void test_trip_stops_at_the_first_abort_and_logs_it(void);
void test_trip_low_battery_after_an_event_returns_to_the_station(void);
void test_trip_without_problems_continues_to_the_end(void);
void test_trip_regular_robot_has_factor_100(void);
void test_trip_refrigerated_robot_uses_110_percent(void);
void test_trip_refrigerated_out_of_range_uses_120_percent(void);
void test_trip_refrigerated_reads_the_sensors_also_when_immobilised(void);
void test_sensors_five_readings_median_in_range_gives_110(void);
void test_sensors_both_medians_out_of_range_gives_120(void);
void test_sensors_only_one_median_out_of_range_gives_110(void);
void test_sensors_bad_reading_is_retried(void);
void test_sensors_bad_reading_is_retried_then_aborts(void);
void test_log_has_one_line_per_step_with_the_usac09_format(void);
void test_result_shows_success_real_expected_and_difference(void);
void test_result_of_an_aborted_trip_says_why(void);
void test_trip_same_random_sequence_gives_same_trip(void);
void test_trip_with_many_steps_grows_the_log_without_leaks(void);
void test_trip_console_asks_the_order_and_refuses_wrong_input(void);
void test_trip_console_end_of_input_returns_minus_1(void);
void test_trip_console_simulates_and_writes_the_log_file(void);

// test_pico_sensors.c (USAC08 AC8, Pico)
void test_pico_source_sends_gth_and_reads_the_json_line(void);
void test_pico_source_without_reply_returns_0(void);
void test_pico_source_error_reply_fails_extract_data(void);
void test_pico_source_gives_five_readings_to_read_step_factor(void);
void test_pico_open_missing_device_returns_0(void);
void test_pico_source_endless_bytes_without_line_break_returns_0(void);
void test_pico_open_refuses_a_device_that_is_not_a_terminal(void);
void test_pico_close_puts_the_port_settings_back(void);

// test_trip_replay.c (USAC09)
void test_trip_replay_light_command_each_light(void);
void test_trip_replay_is_moving_step(void);
void test_trip_replay_format_step_moving(void);
void test_trip_replay_format_step_stationary(void);
void test_trip_replay_format_event_name_penalty_action(void);
void test_trip_replay_format_event_each_action(void);
void test_trip_replay_format_event_unknown_index(void);
void test_trip_replay_light_for_step_rules(void);
void test_trip_replay_light_at_end_rules(void);
void test_trip_replay_load_valid_log(void);
void test_trip_replay_reads_what_usac08_writes(void);
void test_trip_replay_load_many_steps_grow_the_array(void);
void test_trip_replay_load_invalid_line_is_rejected(void);
void test_trip_replay_load_refuses_numbers_out_of_range(void);
void test_trip_replay_long_key_line_counts_as_one_key(void);
void test_trip_replay_load_missing_or_empty_log(void);
void test_trip_replay_replay_shows_steps_events_and_lights(void);
void test_trip_replay_aborted_trip_lights(void);
void test_trip_replay_q_stops_the_replay(void);
void test_trip_replay_console_refuses_wrong_input_and_asks_again(void);
void test_trip_replay_end_of_input_and_null_arguments(void);
void test_trip_replay_sends_the_light_bytes_to_the_pico(void);

// test_orders.c (USAC05)
void test_orders_givenValidFile_whenLoaded_thenEverySubOrderIsLoaded(void);
void test_orders_givenValidFile_whenLoaded_thenFieldsKeepTheirValues(void);
void test_orders_givenCrlfAndNoFinalLineBreak_whenLoaded_thenEveryLineIsLoaded(void);
void test_orders_givenManySubOrders_whenLoaded_thenTheArrayGrows(void);
void test_orders_givenSpacesAroundFields_whenLoaded_thenTheyAreCleanedWithTrimString(void);
void test_orders_givenLoadedOrders_whenPrinted_thenEachOrderShowsItsSubOrders(void);
void test_orders_givenStartAfterDeliveryTime_whenLoaded_thenSubOrderIsAccepted(void);
void test_orders_givenFebruary29OfALeapYear_whenLoaded_thenItIsAccepted(void);
void test_orders_givenWrongHeader_whenLoaded_thenFileIsRejected(void);
void test_orders_givenMissingEmptyOrHeaderOnlyFile_whenLoaded_thenFileIsRejected(void);
void test_orders_givenWrongNumberOfFields_whenLoaded_thenFileIsRejected(void);
void test_orders_givenEmptyField_whenLoaded_thenFileIsRejected(void);
void test_orders_givenOrderIdWithSymbolsOrTooLong_whenLoaded_thenFileIsRejected(void);
void test_orders_givenSubOrderIdNotAPositiveNumber_whenLoaded_thenFileIsRejected(void);
void test_orders_givenInvalidTime_whenLoaded_thenFileIsRejected(void);
void test_orders_givenInvalidEmail_whenLoaded_thenFileIsRejected(void);
void test_orders_givenRepeatedSubOrder_whenLoaded_thenFileIsRejected(void);
void test_orders_givenTooLongLineOrText_whenLoaded_thenFileIsRejected(void);
void test_orders_givenValidLinesBeforeAWrongLine_whenLoaded_thenNothingIsKept(void);
void test_orders_givenUnregisteredRobot_whenLoaded_thenFileIsRejected(void);
void test_orders_givenNoRobotsLoaded_whenLoaded_thenFileIsRejected(void);
void test_orders_givenNullArguments_whenLoaded_thenReturns0AndFreeAcceptsNull(void);
void test_orders_givenAPath_whenImportedFromConsole_thenTheOrdersAreListed(void);
void test_orders_givenEmptyPath_whenImportedFromConsole_thenTheDefaultFileIsUsed(void);
void test_orders_givenOrdersLoaded_whenNewValidFileImported_thenOldOrdersAreReplaced(void);
void test_orders_givenRejectedFile_whenImportedFromConsole_thenOldOrdersAreKept(void);
void test_orders_givenEndOfInput_whenImportedFromConsole_thenReturns0(void);
// test_menu.c (#480)
void test_menu_reads_a_valid_option(void);
void test_menu_refuses_text_and_asks_again(void);
void test_menu_refuses_out_of_range_and_empty_lines(void);
void test_menu_trims_the_spaces(void);
void test_menu_end_of_input_returns_minus_1(void);
void test_menu_shows_the_options_and_0_exits(void);
void test_menu_end_of_input_leaves_the_menu(void);
void test_menu_app_state_starts_empty_and_is_freed(void);
void test_menu_null_arguments(void);
void test_menu_option_2_without_stations_asks_for_them_first(void);  // USAC04
void test_menu_option_2_loads_the_robots(void);                       // USAC04
void test_menu_option_1_rejects_a_missing_file(void);
void test_menu_option_1_loads_the_stations(void);
void test_menu_option_3_without_robots_asks_for_them_first(void);
void test_menu_option_3_loads_the_orders(void);
#if FEATURE_ROUTES
void test_menu_option_4_without_orders_asks_for_them_first(void);
void test_menu_option_4_loads_the_routes(void);
#endif
#if FEATURE_STEP_TABLES
void test_menu_option_5_without_routes_asks_for_them_first(void);
void test_menu_option_5_assigns_the_step_tables(void);
#endif
#if FEATURE_TRIP_SIMULATION
void test_menu_option_6_without_routes_asks_for_them_first(void);
void test_menu_option_6_without_tables_asks_for_option_5(void);
void test_menu_option_6_simulates_a_trip(void);
#endif
#if FEATURE_BATCH_SIMULATION
void test_menu_option_8_without_routes_asks_for_them_first(void);   // USAC10
void test_menu_option_8_without_tables_asks_for_option_5(void);     // USAC10
void test_menu_option_8_runs_the_batch_with_statistics(void);       // USAC10
#endif
#if FEATURE_EVENT_TABLE
void test_menu_option_9_lists_the_events(void);
#endif

// test_events.c (USAC01)
#if FEATURE_EVENT_TABLE
void test_events_load_puts_every_event_at_its_index(void);
void test_events_load_twice_keeps_one_copy(void);
void test_events_table_has_room_for_50_events(void);
void test_events_name_is_trimmed(void);
void test_events_clean_name_is_kept(void);
void test_events_name_is_a_copy(void);
void test_events_invalid_names_are_refused(void);
void test_events_free_empties_the_table(void);
void test_events_print_lists_every_event(void);
void test_events_print_empty_table_or_null_output(void);
void test_events_console_loads_and_lists_the_table(void);
#endif

// test_routes.c (USAC06), run when FEATURE_ROUTES is 1
#if FEATURE_ROUTES
void test_routes_sample_file_loads_every_route(void);
void test_routes_steps_of_a_route_with_two_shops_and_two_level_changes(void);
void test_routes_steps_of_a_route_with_one_shop(void);
void test_routes_every_move_is_followed_by_its_stop(void);
void test_routes_crlf_and_last_line_without_line_break_are_accepted(void);
void test_routes_spaces_around_fields_are_cleaned_with_trim_string(void);
void test_routes_wrong_header_or_empty_file_is_rejected(void);
void test_routes_wrong_number_of_fields_or_empty_field_is_rejected(void);
void test_routes_invalid_values_are_rejected(void);
void test_routes_stop_order_out_of_sequence_is_rejected(void);
void test_routes_elevator_lines_not_in_pairs_are_rejected(void);
void test_routes_time_going_back_is_rejected(void);
void test_routes_unknown_order_or_sub_order_is_rejected(void);
void test_routes_robot_not_loaded_is_rejected(void);
void test_routes_no_orders_or_robots_loaded_is_rejected(void);
void test_routes_route_not_ending_at_the_delivery_spot_is_rejected(void);
void test_routes_null_arguments_and_free_accept_null(void);
void test_routes_print_lists_every_route_and_step(void);
void test_routes_console_imports_and_replaces_the_routes(void);
void test_routes_console_empty_path_uses_the_default_file(void);
void test_routes_console_rejected_file_keeps_the_routes(void);
#endif

// test_step_assign.c (USAC07), run when FEATURE_STEP_TABLES is 1
#if FEATURE_STEP_TABLES
void test_step_assign_each_step_type_uses_the_table_of_its_type(void);
void test_step_assign_every_step_gets_the_table_of_its_type(void);
void test_step_assign_step_without_a_table_of_its_type_is_reported(void);
void test_step_assign_without_tables_every_step_is_reported(void);
void test_step_assign_again_replaces_the_tables(void);
void test_step_assign_loaded_steps_start_without_a_table(void);
void test_step_assign_null_arguments(void);
void test_step_assign_print_lists_every_step_with_its_table(void);
void test_step_assign_console_assigns_every_step(void);
void test_step_assign_console_reports_steps_without_a_table(void);
#endif

// test_batch_sim.c (USAC10)
#if FEATURE_BATCH_SIMULATION
void test_batch_givenAllOrIdList_whenSelectionParsed_thenChosenOrdersAreKept(void);
void test_batch_givenUnknownRepeatedOrTextId_whenSelectionParsed_thenItIsRefused(void);
void test_batch_givenWrongSelectionThenValid_whenRunFromConsole_thenItAsksAgainAndRuns(void);
void test_batch_givenThreeOrders_whenBatchRuns_thenEachTripIsSimulatedInTurn(void);
void test_batch_givenConsoleRun_whenBatchRuns_thenNothingIsAskedBetweenTrips(void);
void test_batch_givenTwoCompletedTwoAborted_whenBatchEnds_thenTripsAndSuccessRateAreShown(void);
void test_batch_givenCompletedTripsWithPenalties_whenBatchEnds_thenAverageAndMaxDifferenceAreShown(void);
void test_batch_givenNoCompletedTrip_whenBatchEnds_thenDifferencesSayNoCompletedTrips(void);
void test_batch_givenImmobilisedAndLowBatteryAborts_whenBatchEnds_thenCountAndPercentByActionAreShown(void);
void test_batch_givenOrderWithoutSteps_whenBatchRuns_thenItIsReportedAndNotCounted(void);
void test_batch_givenNullArguments_whenCalled_thenReturns0(void);
#endif

int main(void)
{
    UNITY_BEGIN();

    // test_example_sum.c
    RUN_TEST(test_example_sum_positive);
    RUN_TEST(test_example_sum_overflow_wraps);

    // test_get_step_event.c
    RUN_TEST(test_get_step_event_unpacks_both_values);
    RUN_TEST(test_get_step_event_invalid_index_sets_both_to_0);

    // test_insert_step_event.c
    RUN_TEST(test_insert_step_event_packs_tindex_and_penalty);
    RUN_TEST(test_insert_step_event_keeps_a_negative_penalty_in_16_bits);
    RUN_TEST(test_insert_step_event_returns_0_when_full);

    // test_format_command.c
    RUN_TEST(test_format_command_gth);
    RUN_TEST(test_format_command_sli_with_arguments);
    RUN_TEST(test_format_command_invalid_op_or_arg_returns_0);

    // test_encrypt_data.c
    RUN_TEST(test_encrypt_data_shifts_each_character);
    RUN_TEST(test_encrypt_data_wraps_after_z);
    RUN_TEST(test_encrypt_data_uses_the_key_mod_90);
    RUN_TEST(test_encrypt_data_empty_string_succeeds);
    RUN_TEST(test_encrypt_data_character_out_of_range_returns_0);
    RUN_TEST(test_encrypt_data_null_string_returns_0);

    // test_decrypt_data.c
    RUN_TEST(test_decrypt_data_shifts_each_character_back);
    RUN_TEST(test_decrypt_data_wraps_before_exclamation_mark);
    RUN_TEST(test_decrypt_data_uses_the_key_mod_90);
    RUN_TEST(test_decrypt_data_reverses_encrypt_data);
    RUN_TEST(test_decrypt_data_character_out_of_range_returns_0);
    RUN_TEST(test_decrypt_data_character_below_33_returns_0);
    RUN_TEST(test_decrypt_data_null_string_returns_0);

    // test_trim_string.c
    RUN_TEST(test_trim_string_removes_spaces_at_both_ends_and_between_words);
    RUN_TEST(test_trim_string_removes_spaces_only_at_the_start);
    RUN_TEST(test_trim_string_removes_spaces_only_at_the_end);
    RUN_TEST(test_trim_string_without_extra_spaces_removes_nothing);
    RUN_TEST(test_trim_string_only_spaces_becomes_empty);
    RUN_TEST(test_trim_string_empty_string_removes_nothing);
    RUN_TEST(test_trim_string_null_returns_0);
    RUN_TEST(test_trim_string_treats_tabs_like_spaces);

    // test_sort_array.c
    RUN_TEST(test_sort_array_ascending);
    RUN_TEST(test_sort_array_descending);
    RUN_TEST(test_sort_array_keeps_sorted_and_duplicate_values);
    RUN_TEST(test_sort_array_orders_negative_values);
    RUN_TEST(test_sort_array_single_element_returns_1);
    RUN_TEST(test_sort_array_length_0_returns_0);
    RUN_TEST(test_sort_array_negative_length_returns_0);
    RUN_TEST(test_sort_array_null_vector_returns_0);
    RUN_TEST(test_sort_array_invalid_order_returns_0_and_keeps_the_array);

    // test_median.c
    RUN_TEST(test_median_odd_length);
    RUN_TEST(test_median_even_length_averages_the_two_middle_values);
    RUN_TEST(test_median_sorts_the_array_in_place);
    RUN_TEST(test_median_single_element);
    RUN_TEST(test_median_length_0_returns_0_and_keeps_me);
    RUN_TEST(test_median_negative_length_returns_0);
    RUN_TEST(test_median_null_pointer_returns_0);

    // test_extract_data.c
    RUN_TEST(test_extract_data_reads_humidity_and_temperature);
    RUN_TEST(test_extract_data_reads_one_and_three_digit_values);
    RUN_TEST(test_extract_data_reads_a_negative_temperature);
    RUN_TEST(test_extract_data_missing_temp_returns_0_and_sets_both_to_0);
    RUN_TEST(test_extract_data_missing_hum_returns_0_and_sets_both_to_0);
    RUN_TEST(test_extract_data_non_numeric_value_returns_0_and_sets_both_to_0);
    RUN_TEST(test_extract_data_empty_string_returns_0_and_sets_both_to_0);
    RUN_TEST(test_extract_data_null_string_returns_0);
    RUN_TEST(test_extract_data_accepts_the_keys_in_any_order);
    RUN_TEST(test_extract_data_accepts_extra_spaces_and_no_spaces);
    RUN_TEST(test_extract_data_reads_a_negative_humidity);
    RUN_TEST(test_extract_data_decimal_value_returns_0_and_sets_both_to_0);
    RUN_TEST(test_extract_data_repeated_key_or_text_after_the_brace_returns_0);

    // test_insert_event.c
    RUN_TEST(test_insert_event_stores_the_event_and_moves_the_index);
    RUN_TEST(test_insert_event_fills_the_entries_in_order);
    RUN_TEST(test_insert_event_last_free_entry);
    RUN_TEST(test_insert_event_returns_0_when_full);
    RUN_TEST(test_insert_event_uses_n_as_the_capacity);
    RUN_TEST(test_insert_event_negative_index_returns_0);
    RUN_TEST(test_insert_event_n_out_of_range_returns_0);
    RUN_TEST(test_insert_event_null_pointer_returns_0);

    // test_get_event.c
    RUN_TEST(test_get_event_returns_the_pointer_of_the_entry);
    RUN_TEST(test_get_event_first_and_last_entry);
    RUN_TEST(test_get_event_reads_what_insert_event_saved);
    RUN_TEST(test_get_event_free_entry_returns_null);
    RUN_TEST(test_get_event_index_n_or_more_returns_null);
    RUN_TEST(test_get_event_uses_n_as_the_length);
    RUN_TEST(test_get_event_negative_index_returns_null);
    RUN_TEST(test_get_event_n_out_of_range_returns_null);
    RUN_TEST(test_get_event_null_table_returns_null);

    // test_get_rnd_value.c
    RUN_TEST(test_get_rnd_value_is_between_0_and_15);
    RUN_TEST(test_get_rnd_value_changes_between_calls);

    // test_step_events.c (USAC02)
    RUN_TEST(test_step_events_each_table_has_id_description_and_16_entries);
    RUN_TEST(test_step_events_every_entry_is_an_event_of_the_event_table);
    RUN_TEST(test_step_events_penalties_match_the_kind_of_event);
    RUN_TEST(test_step_events_one_table_per_step_type);
    RUN_TEST(test_step_events_moving_table_has_all_its_events);
    RUN_TEST(test_step_events_pausing_table_has_all_its_events);
    RUN_TEST(test_step_events_stopping_table_has_all_its_events);
    RUN_TEST(test_step_events_changing_table_has_all_its_events);
    RUN_TEST(test_step_events_stationary_tables_have_no_crash_or_flat_tire);
    RUN_TEST(test_step_events_all_16_entries_are_filled);
    RUN_TEST(test_add_step_events_packs_event_and_penalty);
    RUN_TEST(test_add_step_events_returns_0_when_the_table_is_full);
    RUN_TEST(test_find_step_event_table_without_tables_returns_null);
    RUN_TEST(test_format_step_event_shows_name_and_penalty);
    RUN_TEST(test_format_step_event_unknown_event);
    RUN_TEST(test_format_step_event_invalid_index_returns_0);
    RUN_TEST(test_free_step_event_tables_accepts_null);

    // test_stations.c (USAC03)
    RUN_TEST(test_stations_valid_file_loads_every_station);
    RUN_TEST(test_stations_level_may_be_negative_or_a_decimal);
    RUN_TEST(test_stations_name_is_cleaned_with_trim_string);
    RUN_TEST(test_stations_crlf_lines_and_last_line_without_line_break_are_accepted);
    RUN_TEST(test_stations_many_stations_grow_the_array);
    RUN_TEST(test_stations_print_lists_every_station);
    RUN_TEST(test_stations_wrong_header_rejects_the_file);
    RUN_TEST(test_stations_missing_empty_or_header_only_file_is_rejected);
    RUN_TEST(test_stations_wrong_number_of_fields_rejects_the_file);
    RUN_TEST(test_stations_value_that_is_not_a_number_rejects_the_file);
    RUN_TEST(test_stations_value_out_of_range_rejects_the_file);
    RUN_TEST(test_stations_capacity_outside_the_rule_of_uslp14_rejects_the_file);
    RUN_TEST(test_stations_id_outside_the_rule_of_uslp14_rejects_the_file);
    RUN_TEST(test_stations_repeated_name_rejects_the_file);
    RUN_TEST(test_stations_empty_id_or_name_rejects_the_file);
    RUN_TEST(test_stations_id_or_name_too_long_rejects_the_file);
    RUN_TEST(test_stations_repeated_id_rejects_the_file);
    RUN_TEST(test_stations_line_too_long_rejects_the_file);
    RUN_TEST(test_stations_valid_lines_before_a_wrong_line_are_not_kept);
    RUN_TEST(test_stations_null_arguments_return_0_and_free_stations_accepts_null);
    RUN_TEST(test_stations_console_imports_and_lists_the_stations);
    RUN_TEST(test_stations_console_refuses_an_empty_path_and_asks_again);
    RUN_TEST(test_stations_console_new_file_replaces_the_loaded_stations);
    RUN_TEST(test_stations_console_rejected_file_keeps_the_loaded_stations);
    RUN_TEST(test_stations_console_shows_the_error_of_a_wrong_file);
    RUN_TEST(test_stations_console_end_of_input_returns_0);
    RUN_TEST(test_csv_split_cuts_the_line_at_each_separator);
    RUN_TEST(test_csv_split_more_fields_than_the_maximum_returns_minus_1);
    RUN_TEST(test_csv_split_empty_line_is_one_empty_field);
    RUN_TEST(test_csv_strip_eol_removes_the_line_break);
    RUN_TEST(test_robots_valid_file_loads_every_robot);
    RUN_TEST(test_robots_every_status_and_the_limits_are_accepted);
    RUN_TEST(test_robots_text_fields_are_cleaned_with_trim_string);
    RUN_TEST(test_robots_crlf_lines_and_last_line_without_line_break_are_accepted);
    RUN_TEST(test_robots_many_robots_grow_the_array);
    RUN_TEST(test_robots_print_lists_the_fleet);
    RUN_TEST(test_robots_wrong_header_rejects_the_file);
    RUN_TEST(test_robots_missing_empty_or_header_only_file_is_rejected);
    RUN_TEST(test_robots_wrong_number_of_fields_rejects_the_file);
    RUN_TEST(test_robots_empty_field_rejects_the_file);
    RUN_TEST(test_robots_value_that_is_not_a_number_rejects_the_file);
    RUN_TEST(test_robots_value_out_of_range_rejects_the_file);
    RUN_TEST(test_robots_unknown_status_or_cooling_rejects_the_file);
    RUN_TEST(test_robots_wrong_or_repeated_id_rejects_the_file);
    RUN_TEST(test_robots_station_not_loaded_rejects_the_file);
    RUN_TEST(test_robots_full_station_rejects_the_file);
    RUN_TEST(test_robots_station_exactly_full_is_accepted);
    RUN_TEST(test_robots_no_stations_loaded_rejects_the_file);
    RUN_TEST(test_robots_line_too_long_rejects_the_file);
    RUN_TEST(test_robots_valid_lines_before_a_wrong_line_are_not_kept);
    RUN_TEST(test_robots_null_arguments_return_0_and_free_robots_accepts_null);
    RUN_TEST(test_robots_console_imports_and_lists_the_fleet);
    RUN_TEST(test_robots_console_refuses_an_empty_path_and_asks_again);
    RUN_TEST(test_robots_console_new_file_replaces_the_loaded_fleet);
    RUN_TEST(test_robots_console_rejected_file_keeps_the_loaded_fleet);
    RUN_TEST(test_robots_console_end_of_input_returns_0);
    RUN_TEST(test_count_robots_in_station_struct_has_the_offsets_of_the_assembly);
    RUN_TEST(test_count_robots_in_station_counts_the_robots_of_the_station);
    RUN_TEST(test_count_robots_in_station_counts_only_the_first_robots);
    RUN_TEST(test_count_robots_in_station_compares_the_whole_id);
    RUN_TEST(test_count_robots_in_station_empty_or_invalid_arguments_return_0);

    // test_update_battery.c (USAC08 AC7)
    RUN_TEST(test_battery_moving_60_seconds_uses_60000_units);
    RUN_TEST(test_battery_eight_hours_moving_empties_a_full_battery);
    RUN_TEST(test_battery_stopped_uses_40_percent_less);
    RUN_TEST(test_battery_moving_and_stopped_are_added);
    RUN_TEST(test_battery_refrigerated_uses_110_percent);
    RUN_TEST(test_battery_refrigerated_out_of_range_uses_120_percent);
    RUN_TEST(test_battery_never_goes_below_zero_and_returns_0);
    RUN_TEST(test_battery_null_pointer_returns_0);
    RUN_TEST(test_battery_negative_value_returns_0_and_keeps_the_charge);
    RUN_TEST(test_battery_cost_matches_update_battery);

    // test_trip_sim.c (USAC08)
    RUN_TEST(test_trip_order_without_table_does_not_start_and_names_the_step);
    RUN_TEST(test_trip_order_without_steps_does_not_start);
    RUN_TEST(test_trip_each_step_uses_the_table_assigned_to_its_type);
    RUN_TEST(test_trip_random_value_picks_the_entry_of_the_step_table);
    RUN_TEST(test_trip_positive_penalty_adds_minutes_to_the_real_time);
    RUN_TEST(test_trip_positive_penalty_uses_battery_at_the_rate_of_the_step);
    RUN_TEST(test_action_immobilised_calls_antonio_even_with_battery);
    RUN_TEST(test_action_battery_below_needed_returns_to_station);
    RUN_TEST(test_action_battery_equal_to_needed_continues);
    RUN_TEST(test_trip_stops_at_the_first_abort_and_logs_it);
    RUN_TEST(test_trip_low_battery_after_an_event_returns_to_the_station);
    RUN_TEST(test_trip_without_problems_continues_to_the_end);
    RUN_TEST(test_trip_regular_robot_has_factor_100);
    RUN_TEST(test_trip_refrigerated_robot_uses_110_percent);
    RUN_TEST(test_trip_refrigerated_out_of_range_uses_120_percent);
    RUN_TEST(test_trip_refrigerated_reads_the_sensors_also_when_immobilised);
    RUN_TEST(test_sensors_five_readings_median_in_range_gives_110);
    RUN_TEST(test_sensors_both_medians_out_of_range_gives_120);
    RUN_TEST(test_sensors_only_one_median_out_of_range_gives_110);
    RUN_TEST(test_sensors_bad_reading_is_retried);
    RUN_TEST(test_sensors_bad_reading_is_retried_then_aborts);
    RUN_TEST(test_log_has_one_line_per_step_with_the_usac09_format);
    RUN_TEST(test_result_shows_success_real_expected_and_difference);
    RUN_TEST(test_result_of_an_aborted_trip_says_why);
    RUN_TEST(test_trip_same_random_sequence_gives_same_trip);
    RUN_TEST(test_trip_with_many_steps_grows_the_log_without_leaks);
    RUN_TEST(test_trip_console_asks_the_order_and_refuses_wrong_input);
    RUN_TEST(test_trip_console_end_of_input_returns_minus_1);
    RUN_TEST(test_trip_console_simulates_and_writes_the_log_file);

    // test_pico_sensors.c (USAC08 AC8, Pico)
    RUN_TEST(test_pico_source_sends_gth_and_reads_the_json_line);
    RUN_TEST(test_pico_source_without_reply_returns_0);
    RUN_TEST(test_pico_source_error_reply_fails_extract_data);
    RUN_TEST(test_pico_source_gives_five_readings_to_read_step_factor);
    RUN_TEST(test_pico_open_missing_device_returns_0);
    RUN_TEST(test_pico_source_endless_bytes_without_line_break_returns_0);
    RUN_TEST(test_pico_open_refuses_a_device_that_is_not_a_terminal);
    RUN_TEST(test_pico_close_puts_the_port_settings_back);

    // USAC09 - trip replay
    RUN_TEST(test_trip_replay_light_command_each_light);
    RUN_TEST(test_trip_replay_is_moving_step);
    RUN_TEST(test_trip_replay_format_step_moving);
    RUN_TEST(test_trip_replay_format_step_stationary);
    RUN_TEST(test_trip_replay_format_event_name_penalty_action);
    RUN_TEST(test_trip_replay_format_event_each_action);
    RUN_TEST(test_trip_replay_format_event_unknown_index);
    RUN_TEST(test_trip_replay_light_for_step_rules);
    RUN_TEST(test_trip_replay_light_at_end_rules);
    RUN_TEST(test_trip_replay_load_valid_log);
    RUN_TEST(test_trip_replay_reads_what_usac08_writes);
    RUN_TEST(test_trip_replay_load_many_steps_grow_the_array);
    RUN_TEST(test_trip_replay_load_invalid_line_is_rejected);
    RUN_TEST(test_trip_replay_load_refuses_numbers_out_of_range);
    RUN_TEST(test_trip_replay_long_key_line_counts_as_one_key);
    RUN_TEST(test_trip_replay_load_missing_or_empty_log);
    RUN_TEST(test_trip_replay_replay_shows_steps_events_and_lights);
    RUN_TEST(test_trip_replay_aborted_trip_lights);
    RUN_TEST(test_trip_replay_q_stops_the_replay);
    RUN_TEST(test_trip_replay_console_refuses_wrong_input_and_asks_again);
    RUN_TEST(test_trip_replay_end_of_input_and_null_arguments);
    RUN_TEST(test_trip_replay_sends_the_light_bytes_to_the_pico);
    RUN_TEST(test_orders_givenValidFile_whenLoaded_thenEverySubOrderIsLoaded);
    RUN_TEST(test_orders_givenValidFile_whenLoaded_thenFieldsKeepTheirValues);
    RUN_TEST(test_orders_givenCrlfAndNoFinalLineBreak_whenLoaded_thenEveryLineIsLoaded);
    RUN_TEST(test_orders_givenManySubOrders_whenLoaded_thenTheArrayGrows);
    RUN_TEST(test_orders_givenSpacesAroundFields_whenLoaded_thenTheyAreCleanedWithTrimString);
    RUN_TEST(test_orders_givenLoadedOrders_whenPrinted_thenEachOrderShowsItsSubOrders);
    RUN_TEST(test_orders_givenStartAfterDeliveryTime_whenLoaded_thenSubOrderIsAccepted);
    RUN_TEST(test_orders_givenFebruary29OfALeapYear_whenLoaded_thenItIsAccepted);
    RUN_TEST(test_orders_givenWrongHeader_whenLoaded_thenFileIsRejected);
    RUN_TEST(test_orders_givenMissingEmptyOrHeaderOnlyFile_whenLoaded_thenFileIsRejected);
    RUN_TEST(test_orders_givenWrongNumberOfFields_whenLoaded_thenFileIsRejected);
    RUN_TEST(test_orders_givenEmptyField_whenLoaded_thenFileIsRejected);
    RUN_TEST(test_orders_givenOrderIdWithSymbolsOrTooLong_whenLoaded_thenFileIsRejected);
    RUN_TEST(test_orders_givenSubOrderIdNotAPositiveNumber_whenLoaded_thenFileIsRejected);
    RUN_TEST(test_orders_givenInvalidTime_whenLoaded_thenFileIsRejected);
    RUN_TEST(test_orders_givenInvalidEmail_whenLoaded_thenFileIsRejected);
    RUN_TEST(test_orders_givenRepeatedSubOrder_whenLoaded_thenFileIsRejected);
    RUN_TEST(test_orders_givenTooLongLineOrText_whenLoaded_thenFileIsRejected);
    RUN_TEST(test_orders_givenValidLinesBeforeAWrongLine_whenLoaded_thenNothingIsKept);
    RUN_TEST(test_orders_givenUnregisteredRobot_whenLoaded_thenFileIsRejected);
    RUN_TEST(test_orders_givenNoRobotsLoaded_whenLoaded_thenFileIsRejected);
    RUN_TEST(test_orders_givenNullArguments_whenLoaded_thenReturns0AndFreeAcceptsNull);
    RUN_TEST(test_orders_givenAPath_whenImportedFromConsole_thenTheOrdersAreListed);
    RUN_TEST(test_orders_givenEmptyPath_whenImportedFromConsole_thenTheDefaultFileIsUsed);
    RUN_TEST(test_orders_givenOrdersLoaded_whenNewValidFileImported_thenOldOrdersAreReplaced);
    RUN_TEST(test_orders_givenRejectedFile_whenImportedFromConsole_thenOldOrdersAreKept);
    RUN_TEST(test_orders_givenEndOfInput_whenImportedFromConsole_thenReturns0);

    // #480 - robot control app menu
    RUN_TEST(test_menu_reads_a_valid_option);
    RUN_TEST(test_menu_refuses_text_and_asks_again);
    RUN_TEST(test_menu_refuses_out_of_range_and_empty_lines);
    RUN_TEST(test_menu_trims_the_spaces);
    RUN_TEST(test_menu_end_of_input_returns_minus_1);
    RUN_TEST(test_menu_shows_the_options_and_0_exits);
    RUN_TEST(test_menu_end_of_input_leaves_the_menu);
    RUN_TEST(test_menu_app_state_starts_empty_and_is_freed);
    RUN_TEST(test_menu_null_arguments);
    RUN_TEST(test_menu_option_2_without_stations_asks_for_them_first);   // USAC04
    RUN_TEST(test_menu_option_2_loads_the_robots);                       // USAC04
    RUN_TEST(test_menu_option_1_rejects_a_missing_file);
    RUN_TEST(test_menu_option_1_loads_the_stations);
    RUN_TEST(test_menu_option_3_without_robots_asks_for_them_first);
    RUN_TEST(test_menu_option_3_loads_the_orders);
#if FEATURE_ROUTES
    RUN_TEST(test_menu_option_4_without_orders_asks_for_them_first);
    RUN_TEST(test_menu_option_4_loads_the_routes);
#endif
#if FEATURE_STEP_TABLES
    RUN_TEST(test_menu_option_5_without_routes_asks_for_them_first);
    RUN_TEST(test_menu_option_5_assigns_the_step_tables);
#endif
#if FEATURE_TRIP_SIMULATION
    RUN_TEST(test_menu_option_6_without_routes_asks_for_them_first);
    RUN_TEST(test_menu_option_6_without_tables_asks_for_option_5);
    RUN_TEST(test_menu_option_6_simulates_a_trip);
#endif
#if FEATURE_BATCH_SIMULATION
    RUN_TEST(test_menu_option_8_without_routes_asks_for_them_first);   // USAC10
    RUN_TEST(test_menu_option_8_without_tables_asks_for_option_5);     // USAC10
    RUN_TEST(test_menu_option_8_runs_the_batch_with_statistics);       // USAC10
#endif
#if FEATURE_EVENT_TABLE
    RUN_TEST(test_menu_option_9_lists_the_events);   // USAC01
#endif

    // test_events.c (USAC01)
#if FEATURE_EVENT_TABLE
    RUN_TEST(test_events_load_puts_every_event_at_its_index);
    RUN_TEST(test_events_load_twice_keeps_one_copy);
    RUN_TEST(test_events_table_has_room_for_50_events);
    RUN_TEST(test_events_name_is_trimmed);
    RUN_TEST(test_events_clean_name_is_kept);
    RUN_TEST(test_events_name_is_a_copy);
    RUN_TEST(test_events_invalid_names_are_refused);
    RUN_TEST(test_events_free_empties_the_table);
    RUN_TEST(test_events_print_lists_every_event);
    RUN_TEST(test_events_print_empty_table_or_null_output);
    RUN_TEST(test_events_console_loads_and_lists_the_table);
#endif

    // test_routes.c (USAC06)
#if FEATURE_ROUTES
    RUN_TEST(test_routes_sample_file_loads_every_route);
    RUN_TEST(test_routes_steps_of_a_route_with_two_shops_and_two_level_changes);
    RUN_TEST(test_routes_steps_of_a_route_with_one_shop);
    RUN_TEST(test_routes_every_move_is_followed_by_its_stop);
    RUN_TEST(test_routes_crlf_and_last_line_without_line_break_are_accepted);
    RUN_TEST(test_routes_spaces_around_fields_are_cleaned_with_trim_string);
    RUN_TEST(test_routes_wrong_header_or_empty_file_is_rejected);
    RUN_TEST(test_routes_wrong_number_of_fields_or_empty_field_is_rejected);
    RUN_TEST(test_routes_invalid_values_are_rejected);
    RUN_TEST(test_routes_stop_order_out_of_sequence_is_rejected);
    RUN_TEST(test_routes_elevator_lines_not_in_pairs_are_rejected);
    RUN_TEST(test_routes_time_going_back_is_rejected);
    RUN_TEST(test_routes_unknown_order_or_sub_order_is_rejected);
    RUN_TEST(test_routes_robot_not_loaded_is_rejected);
    RUN_TEST(test_routes_no_orders_or_robots_loaded_is_rejected);
    RUN_TEST(test_routes_route_not_ending_at_the_delivery_spot_is_rejected);
    RUN_TEST(test_routes_null_arguments_and_free_accept_null);
    RUN_TEST(test_routes_print_lists_every_route_and_step);
    RUN_TEST(test_routes_console_imports_and_replaces_the_routes);
    RUN_TEST(test_routes_console_empty_path_uses_the_default_file);
    RUN_TEST(test_routes_console_rejected_file_keeps_the_routes);
#endif

    // test_step_assign.c (USAC07)
#if FEATURE_STEP_TABLES
    RUN_TEST(test_step_assign_each_step_type_uses_the_table_of_its_type);
    RUN_TEST(test_step_assign_every_step_gets_the_table_of_its_type);
    RUN_TEST(test_step_assign_step_without_a_table_of_its_type_is_reported);
    RUN_TEST(test_step_assign_without_tables_every_step_is_reported);
    RUN_TEST(test_step_assign_again_replaces_the_tables);
    RUN_TEST(test_step_assign_loaded_steps_start_without_a_table);
    RUN_TEST(test_step_assign_null_arguments);
    RUN_TEST(test_step_assign_print_lists_every_step_with_its_table);
    RUN_TEST(test_step_assign_console_assigns_every_step);
    RUN_TEST(test_step_assign_console_reports_steps_without_a_table);
#endif

    // test_batch_sim.c (USAC10)
#if FEATURE_BATCH_SIMULATION
    RUN_TEST(test_batch_givenAllOrIdList_whenSelectionParsed_thenChosenOrdersAreKept);
    RUN_TEST(test_batch_givenUnknownRepeatedOrTextId_whenSelectionParsed_thenItIsRefused);
    RUN_TEST(test_batch_givenWrongSelectionThenValid_whenRunFromConsole_thenItAsksAgainAndRuns);
    RUN_TEST(test_batch_givenThreeOrders_whenBatchRuns_thenEachTripIsSimulatedInTurn);
    RUN_TEST(test_batch_givenConsoleRun_whenBatchRuns_thenNothingIsAskedBetweenTrips);
    RUN_TEST(test_batch_givenTwoCompletedTwoAborted_whenBatchEnds_thenTripsAndSuccessRateAreShown);
    RUN_TEST(test_batch_givenCompletedTripsWithPenalties_whenBatchEnds_thenAverageAndMaxDifferenceAreShown);
    RUN_TEST(test_batch_givenNoCompletedTrip_whenBatchEnds_thenDifferencesSayNoCompletedTrips);
    RUN_TEST(test_batch_givenImmobilisedAndLowBatteryAborts_whenBatchEnds_thenCountAndPercentByActionAreShown);
    RUN_TEST(test_batch_givenOrderWithoutSteps_whenBatchRuns_thenItIsReportedAndNotCounted);
    RUN_TEST(test_batch_givenNullArguments_whenCalled_thenReturns0);
#endif

    return UNITY_END();
}