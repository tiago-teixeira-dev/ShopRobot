#ifndef STEP_ASSIGN_H
#define STEP_ASSIGN_H

#include <stdio.h>
#include "routes.h"
#include "step_events.h"

/* USAC07 - Assign a Step Event table to each route step - Gonçalo Leite
 *
 * Every step of the routes loaded by USAC06 gets the id of the step event table (USAC02) of its type:
 *   Move -> moving to a place, Shop -> pausing at a shop, Delivery -> stopping at the delivery spot,
 *   Elevator -> changing level.
 * The step keeps the id (not a pointer), so it stays valid if the tables are created again. */

/* Type of step event table used by a type of route step */
StepTableType route_step_table_type(RouteStepType type);

/* Sets the table_id of every step of every route to the id of the table of its type, or 0 when there is
 * no table of that type; each such step is written to `report` (may be NULL).
 * Returns the number of steps without a table (0 = every step has its table), or -1 on bad arguments. */
int assign_step_tables(Route *routes, int n_routes, StepEventTable *tables, int n_tables, FILE *report);

/* Table assigned to a step (found by its id), or NULL if it has none */
StepEventTable *step_table_of(const RouteStep *step, StepEventTable *tables, int n_tables);

/* Writes every step of every route with its table: "  1. Move S001 -> Continente: table 1 (Moving to a place)" */
void print_route_step_tables(FILE *out, const Route *routes, int n_routes, StepEventTable *tables, int n_tables);

/* Console option: assigns the tables and shows the result. Returns 1 if every step has its table, 0 otherwise
 * (no routes loaded, steps without a table or bad arguments). */
int assign_step_tables_from_console(FILE *out, Route *routes, int n_routes, StepEventTable *tables, int n_tables);

#endif
