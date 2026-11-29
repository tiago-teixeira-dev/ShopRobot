#ifndef STEP_EVENTS_H
#define STEP_EVENTS_H

/* USAC02 - Step Event tables (§5.2.6.3) - Carlos Pires */

#define STEP_EVENTS_SIZE 16     /* entries of every step event table */
#define STEP_TABLES_COUNT 4     /* one table per step type */

/* Indexes in the global event table of USAC01 (agreed with USAC01) */
#define EVENT_NOTHING           0
#define EVENT_CRASH             1
#define EVENT_DELAY             2
#define EVENT_FLAT_TIRE         3
#define EVENT_HARDWARE_FAILURE  4
#define EVENT_ELEVATOR_OUT      5   /* Out-of-service elevator */
#define EVENT_OBSTACLE          6
#define EVENT_ORDER_NOT_READY   7
#define EVENT_CUSTOMER_ABSENT   8   /* Customer not at the spot */
#define EVENT_ELEVATOR_FULL     9

/* Penalty (minutes): 0 no penalty, < 0 immobilised, > 0 extra minutes of battery use */
#define PENALTY_IMMOBILISED (-1)

typedef enum {
    STEP_TABLE_MOVING = 0,      /* moving to a place */
    STEP_TABLE_PAUSING,         /* pausing at a shop to collect order items */
    STEP_TABLE_STOPPING,        /* stopping at the delivery spot to deliver order items */
    STEP_TABLE_CHANGING         /* changing level by elevator */
} StepTableType;

typedef struct {
    int id;                     /* identifier of the table */
    StepTableType type;         /* step type the table is used for */
    const char *description;    /* description of the table */
    int *events;                /* 16 entries in dynamic memory: event index << 16 | penalty */
    int count;                  /* number of filled entries (next free entry) */
} StepEventTable;

/* Creates the four step event tables (one per step type), all 16 entries filled; NULL on failure */
StepEventTable *create_step_event_tables(int *n);

/* Frees the entries of every table and the array of tables */
void free_step_event_tables(StepEventTable *tables, int n);

/* Inserts the same event and penalty `times` times with insert_step_event; 1 if all fit, 0 otherwise */
int add_step_events(StepEventTable *table, short tindex, short penalty, int times);

/* Returns the table of a step type, or NULL if there is none */
StepEventTable *find_step_event_table(StepEventTable *tables, int n, StepTableType type);

/* Number of entries of the table that hold the event (read with get_step_event) */
int count_step_event(StepEventTable *table, short tindex);

/* Writes one entry as text using get_step_event and get_event; 1 on success, 0 otherwise */
int format_step_event(StepEventTable *table, int index, char *event_table[], int n_events,
                      char *out, int size);

/* Prints every table with all its entries (console option of the robot control application) */
void print_step_event_tables(StepEventTable *tables, int n, char *event_table[], int n_events);

/* Creates the tables, prints them and frees them (to be called from the robot control app menu) */
int show_step_event_tables(char *event_table[], int n_events);

#endif
