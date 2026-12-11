#include <stdio.h>
#include "step_assign.h"

/* USAC07 - Assign a Step Event table to each route step - Gonçalo Leite */

/* What each type of table is for, in the report of a step without a table */
static const char *table_purpose(StepTableType type)
{
    switch (type) {
    case STEP_TABLE_MOVING:   return "moving to a place";
    case STEP_TABLE_PAUSING:  return "pausing at a shop";
    case STEP_TABLE_STOPPING: return "stopping at the delivery spot";
    case STEP_TABLE_CHANGING: return "changing level";
    }
    return "an unknown step type";
}

StepTableType route_step_table_type(RouteStepType type)
{
    switch (type) {
    case ROUTE_STEP_SHOP:     return STEP_TABLE_PAUSING;    /* collecting the items at a shop */
    case ROUTE_STEP_DELIVERY: return STEP_TABLE_STOPPING;   /* delivering at the spot */
    case ROUTE_STEP_ELEVATOR: return STEP_TABLE_CHANGING;   /* changing level */
    case ROUTE_STEP_MOVE:     break;
    }
    return STEP_TABLE_MOVING;                               /* moving to a place */
}

int assign_step_tables(Route *routes, int n_routes, StepEventTable *tables, int n_tables, FILE *report)
{
    int missing = 0;

    if (n_routes < 0 || (routes == NULL && n_routes > 0)) {
        return -1;
    }
    for (int r = 0; r < n_routes; r++) {
        Route *route = &routes[r];
        for (int s = 0; s < route->n_steps; s++) {
            RouteStep *step = &route->steps[s];
            StepTableType type = route_step_table_type(step->type);
            /* USAC02: the table of that type (NULL if there is none or no tables at all) */
            StepEventTable *table = find_step_event_table(tables, n_tables, type);

            if (table != NULL) {
                step->table_id = table->id;
            } else {
                step->table_id = 0;                         /* no old id is kept */
                missing++;
                if (report != NULL) {
                    fprintf(report, "Order %s, sub-order %d, step %d (%s): no step event table for %s\n",
                            route->order_id, route->sub_order_id, s + 1, route_step_name(step->type),
                            table_purpose(type));
                }
            }
        }
    }
    return missing;
}

StepEventTable *step_table_of(const RouteStep *step, StepEventTable *tables, int n_tables)
{
    if (step == NULL || tables == NULL || step->table_id == 0) {
        return NULL;
    }
    for (int i = 0; i < n_tables; i++) {
        if (tables[i].id == step->table_id) {
            return &tables[i];
        }
    }
    return NULL;
}

void print_route_step_tables(FILE *out, const Route *routes, int n_routes, StepEventTable *tables, int n_tables)
{
    if (out == NULL || routes == NULL) {
        return;
    }
    for (int r = 0; r < n_routes; r++) {
        const Route *route = &routes[r];
        fprintf(out, "Order %s, sub-order %d, robot %s (%d steps)\n", route->order_id, route->sub_order_id,
                route->robot_id, route->n_steps);
        for (int s = 0; s < route->n_steps; s++) {
            const RouteStep *step = &route->steps[s];
            const StepEventTable *table = step_table_of(step, tables, n_tables);

            fprintf(out, "  %2d. %s ", s + 1, route_step_name(step->type));
            if (step->type == ROUTE_STEP_MOVE) {
                fprintf(out, "%s -> %s", step->from, step->to);
            } else {
                fprintf(out, "%s", step->to);
            }
            if (table != NULL) {
                fprintf(out, ": table %d (%s)\n", table->id, table->description);
            } else {
                fprintf(out, ": no step event table\n");
            }
        }
    }
}

int assign_step_tables_from_console(FILE *out, Route *routes, int n_routes, StepEventTable *tables, int n_tables)
{
    int steps = 0;

    if (out == NULL) {
        return 0;
    }
    if (routes == NULL || n_routes <= 0) {
        fprintf(out, "Load the routes first (USAC06).\n");
        return 0;
    }
    int missing = assign_step_tables(routes, n_routes, tables, n_tables, out);   /* AC1: reports each one */
    if (missing < 0) {
        return 0;
    }
    for (int r = 0; r < n_routes; r++) {
        steps += routes[r].n_steps;
    }
    print_route_step_tables(out, routes, n_routes, tables, n_tables);
    if (missing > 0) {
        fprintf(out, "%d steps have no step event table.\n", missing);
        return 0;
    }
    fprintf(out, "Every step has its step event table: %d routes, %d steps.\n", n_routes, steps);
    return 1;
}
