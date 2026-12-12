#ifndef CONFIG_H
#define CONFIG_H

/* Feature flags of the robot control application (DoD: unfinished code behind a feature flag).
 * 1 = the option is available, 0 = the option says "This feature is not available yet." */

/* USAC08 - Simulate an order delivery trip - João Teixeira */
#define FEATURE_TRIP_SIMULATION 1
/* USAC09 - Replay a completed delivery trip with the robot's lights - Tiago Teixeira */
#define FEATURE_TRIP_REPLAY 1
/* USAC01 - Populate the Event Table - Gonçalo Leite */
#define FEATURE_EVENT_TABLE 1
/* USAC06 - Get the order delivery routes from export-route.csv - Gonçalo Leite */
#define FEATURE_ROUTES 1
/* USAC07 - Assign a Step Event table to each route step - Gonçalo Leite */
#define FEATURE_STEP_TABLES 1
/* USAC10 - Run a batch simulation of a set of trips with statistics - João Teixeira */
#define FEATURE_BATCH_SIMULATION 0

#endif
