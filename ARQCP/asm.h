#ifndef ASM_H
#define ASM_H


#define TABLE_SIZE 50

int example_sum(int a, int b);

int encrypt_data(char* in, unsigned int key, char *out);
int decrypt_data(char* in, unsigned int key, char *out);
int insert_event(char *table[TABLE_SIZE], int n, int *index, char *event);
char* get_event(char *table[TABLE_SIZE], int n, int index);
int insert_step_event(int *steps, int n, int *index, short int tindex, short int penalty);
int get_step_event(int *steps, int n, int index, short int *tindex, short int *penalty);
unsigned char get_rnd_value();
char format_command(char *op, int arg);
int extract_data(char *str, int *tvalue, int *hvalue);
int sort_array(int *vec, int length, char order);
int median(int *vec, int length, int *me);
int trim_string(char *str);

#endif
