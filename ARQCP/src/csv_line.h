#ifndef CSV_LINE_H
#define CSV_LINE_H

/* CSV line reader of the robot control application (first used by USAC03) - João Teixeira */

/* Cuts `line` in place at every `sep`: the fields point inside `line`.
 * Returns the number of fields (an empty line is one empty field), or -1 if there are more than
 * `max_fields`. */
int csv_split(char *line, char sep, char *fields[], int max_fields);

/* Removes the line break at the end of the line ("\n" or "\r\n") */
void csv_strip_eol(char *line);

#endif
