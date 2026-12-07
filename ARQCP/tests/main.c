#include "unity.h"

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
#ifdef FEATURE_USAC04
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
#ifdef FEATURE_USAC04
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
#endif

    return UNITY_END();
}
