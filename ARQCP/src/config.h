#ifndef CONFIG_H
#define CONFIG_H

/* Feature flags of the robot control application (DoD: unfinished code behind a feature flag).
 * 1 = the option is available, 0 = the option says "This feature is not available yet." */

/* USAC08 - Simulate an order delivery trip - João Teixeira */
#define FEATURE_TRIP_SIMULATION 1
/* USAC09 - Replay a completed delivery trip with the robot's lights - Tiago Teixeira */
#define FEATURE_TRIP_REPLAY 1
/* USAC01 - Populate the Event Table - Gonçalo Leite (0 until the code of #406 and #407 is done) */
#define FEATURE_EVENT_TABLE 0

#endif
