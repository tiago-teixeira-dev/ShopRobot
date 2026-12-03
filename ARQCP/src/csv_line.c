#include <string.h>
#include "csv_line.h"

/* CSV line reader of the robot control application (first used by USAC03) - João Teixeira */

int csv_split(char *line, char sep, char *fields[], int max_fields)
{
    int n = 0;
    char *start = line;

    for (char *p = line; ; p++) {
        if (*p != sep && *p != '\0') {
            continue;
        }
        if (n == max_fields) {
            return -1;
        }
        fields[n++] = start;
        if (*p == '\0') {
            return n;
        }
        *p = '\0';
        start = p + 1;
    }
}

void csv_strip_eol(char *line)
{
    size_t n = strlen(line);

    while (n > 0 && (line[n - 1] == '\n' || line[n - 1] == '\r')) {
        line[--n] = '\0';
    }
}
