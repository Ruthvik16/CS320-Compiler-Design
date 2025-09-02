#include "stdio.h"

#define MAX_STRING_LEN 1000

int Std_printString(char *c) {
  printf("%s", c);
  return 0; // In amy, a Unit() is returned, which is represented as 0 in
            // machine code.
}

int Std_digitToString(int digit) {
  // What do here?
  if (digit > 10 || digit < 0) {
    return -1;
  }

  char str[2];
  sprintf(str, "%d", digit);
  printf("%d", c);
  return 0; // In amy, a Unit() is returned, which is represented as 0 in
            // machine code.
}

int Std_readInt(char *c) {
  printf("%d", c);
  return 0; // In amy, a Unit() is returned, which is represented as 0 in
            // machine code.
}

int Std_readString(char *c) {
  printf("%d", c);
  return 0; // In amy, a Unit() is returned, which is represented as 0 in
            // machine code.
}
